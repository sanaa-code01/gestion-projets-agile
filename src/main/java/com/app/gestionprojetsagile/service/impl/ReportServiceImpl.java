package com.app.gestionprojetsagile.service.impl;

import com.app.gestionprojetsagile.dto.response.BurndownResponse;
import com.app.gestionprojetsagile.dto.response.DashboardResponse;
import com.app.gestionprojetsagile.dto.response.SprintHistoryResponse;
import com.app.gestionprojetsagile.dto.response.SprintProgressResponse;
import com.app.gestionprojetsagile.dto.response.StorySummary;
import com.app.gestionprojetsagile.dto.response.TaskResponse;
import com.app.gestionprojetsagile.entity.ProductBacklog;
import com.app.gestionprojetsagile.entity.SprintBacklog;
import com.app.gestionprojetsagile.entity.Task;
import com.app.gestionprojetsagile.entity.User;
import com.app.gestionprojetsagile.entity.UserStory;
import com.app.gestionprojetsagile.enums.Role;
import com.app.gestionprojetsagile.enums.SprintStatus;
import com.app.gestionprojetsagile.enums.Status;
import com.app.gestionprojetsagile.mapper.TaskMapper;
import com.app.gestionprojetsagile.mapper.UserMapper;
import com.app.gestionprojetsagile.mapper.UserStoryMapper;
import com.app.gestionprojetsagile.repository.ProductBacklogRepository;
import com.app.gestionprojetsagile.repository.SprintBacklogRepository;
import com.app.gestionprojetsagile.repository.TaskRepository;
import com.app.gestionprojetsagile.repository.UserStoryRepository;
import com.app.gestionprojetsagile.security.CurrentUserProvider;
import com.app.gestionprojetsagile.service.facade.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Suivi et reporting: burndown chart, sprint progress, sprint history, personal dashboard.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReportServiceImpl implements ReportService {

    private final SprintBacklogRepository sprintRepository;
    private final ProductBacklogRepository productBacklogRepository;
    private final UserStoryRepository userStoryRepository;
    private final TaskRepository taskRepository;
    private final CurrentUserProvider currentUserProvider;
    private final UserStoryMapper userStoryMapper;
    private final TaskMapper taskMapper;
    private final UserMapper userMapper;
    private final Clock clock;

    @Override
    public BurndownResponse burndown(Long sprintId) {
        SprintBacklog sprint = sprintRepository.getOrThrow(sprintId);
        LocalDate today = LocalDate.now(clock);
        int total = sprint.getStatus() == SprintStatus.CLOSED && sprint.getCommittedPoints() != null
                ? sprint.getCommittedPoints()
                : sprint.totalPoints();

        long sprintDays = Math.max(1, ChronoUnit.DAYS.between(sprint.getStartDate(), sprint.getEndDate()));
        List<BurndownResponse.Point> points = new ArrayList<>();
        for (LocalDate day = sprint.getStartDate(); !day.isAfter(sprint.getEndDate()); day = day.plusDays(1)) {
            long elapsed = ChronoUnit.DAYS.between(sprint.getStartDate(), day);
            double ideal = round(total - (double) total * elapsed / sprintDays);
            Integer actual = day.isAfter(today) ? null : total - pointsCompletedBy(sprint.getUserStories(), day);
            points.add(new BurndownResponse.Point(day, ideal, actual));
        }
        return new BurndownResponse(sprint.getId(), sprint.getName(), total, points);
    }

    @Override
    public SprintProgressResponse sprintProgress(Long sprintId) {
        return progressOf(sprintRepository.getOrThrow(sprintId));
    }

    @Override
    public SprintHistoryResponse sprintHistory(Long productBacklogId) {
        productBacklogRepository.getOrThrow(productBacklogId);
        List<SprintBacklog> sprints = sprintRepository.findByProductBacklogIdOrderByStartDateAsc(productBacklogId);

        List<SprintHistoryResponse.SprintEntry> entries = sprints.stream()
                .map(s -> new SprintHistoryResponse.SprintEntry(
                        s.getId(), s.getName(), s.getStatus(), s.getStartDate(), s.getEndDate(),
                        s.getCommittedPoints(), s.getCompletedPoints(),
                        summaries(s.getUserStories(), Status.DONE),
                        summaries(s.getUserStories(), Status.IN_PROGRESS),
                        summaries(s.getUserStories(), Status.TODO)))
                .toList();

        List<StorySummary> upcoming = userStoryRepository
                .findByProductBacklogIdAndSprintBacklogIsNullAndStatusNot(productBacklogId, Status.DONE).stream()
                .sorted(Comparator.comparing(UserStory::getPriority))
                .map(userStoryMapper::toSummary)
                .toList();

        double averageVelocity = sprints.stream()
                .filter(s -> s.getStatus() == SprintStatus.CLOSED && s.getCompletedPoints() != null)
                .mapToInt(SprintBacklog::getCompletedPoints)
                .average().orElse(0);

        return new SprintHistoryResponse(productBacklogId, round(averageVelocity), entries, upcoming);
    }

    @Override
    public DashboardResponse myDashboard() {
        User me = currentUserProvider.getCurrentUser();
        List<Task> myTasks = taskRepository.findByAssigneeId(me.getId());

        Map<Status, Long> byStatus = new EnumMap<>(Status.class);
        for (Status s : Status.values()) {
            byStatus.put(s, myTasks.stream().filter(t -> t.getStatus() == s).count());
        }
        List<TaskResponse> openTasks = myTasks.stream()
                .filter(t -> t.getStatus() != Status.DONE)
                .map(taskMapper::toResponse).toList();

        List<SprintProgressResponse> activeSprints = sprintRepository.findByStatus(SprintStatus.ACTIVE).stream()
                .map(this::progressOf).toList();

        List<DashboardResponse.BacklogStats> backlogs = me.getRole() == Role.PRODUCT_OWNER
                ? productBacklogRepository.findByOwnerId(me.getId()).stream().map(this::statsOf).toList()
                : List.of();

        return new DashboardResponse(userMapper.toResponse(me), byStatus, openTasks, activeSprints, backlogs);
    }

    // ------------------------------------------------------------------ helpers

    private SprintProgressResponse progressOf(SprintBacklog sprint) {
        List<UserStory> stories = sprint.getUserStories();
        List<Task> tasks = sprint.getTasks();
        int totalPoints = sprint.getStatus() == SprintStatus.CLOSED && sprint.getCommittedPoints() != null
                ? sprint.getCommittedPoints() : sprint.totalPoints();
        int completedPoints = stories.stream().filter(us -> us.getStatus() == Status.DONE)
                .mapToInt(UserStory::getStoryPoints).sum();
        double percent = totalPoints == 0 ? 0 : round(completedPoints * 100.0 / totalPoints);
        long daysRemaining = sprint.getStatus() == SprintStatus.CLOSED ? 0
                : Math.max(0, ChronoUnit.DAYS.between(LocalDate.now(clock), sprint.getEndDate()));

        return new SprintProgressResponse(
                sprint.getId(), sprint.getName(), sprint.getStatus(),
                stories.size(),
                countStories(stories, Status.TODO),
                countStories(stories, Status.IN_PROGRESS),
                countStories(stories, Status.DONE),
                totalPoints, completedPoints, percent,
                tasks.stream().filter(t -> t.getStatus() == Status.TODO).count(),
                tasks.stream().filter(t -> t.getStatus() == Status.IN_PROGRESS).count(),
                tasks.stream().filter(t -> t.getStatus() == Status.DONE).count(),
                daysRemaining);
    }

    private DashboardResponse.BacklogStats statsOf(ProductBacklog backlog) {
        Long id = backlog.getId();
        return new DashboardResponse.BacklogStats(id, backlog.getName(),
                userStoryRepository.countByProductBacklogId(id),
                userStoryRepository.countByProductBacklogIdAndStatus(id, Status.TODO),
                userStoryRepository.countByProductBacklogIdAndStatus(id, Status.IN_PROGRESS),
                userStoryRepository.countByProductBacklogIdAndStatus(id, Status.DONE));
    }

    private int pointsCompletedBy(Collection<UserStory> stories, LocalDate day) {
        return stories.stream()
                .filter(us -> us.getStatus() == Status.DONE && us.getCompletedAt() != null
                        && !us.getCompletedAt().toLocalDate().isAfter(day))
                .mapToInt(UserStory::getStoryPoints).sum();
    }

    private long countStories(List<UserStory> stories, Status status) {
        return stories.stream().filter(us -> us.getStatus() == status).count();
    }

    private List<StorySummary> summaries(List<UserStory> stories, Status status) {
        return stories.stream().filter(us -> us.getStatus() == status)
                .map(userStoryMapper::toSummary).toList();
    }

    private static double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
