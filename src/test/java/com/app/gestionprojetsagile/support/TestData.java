package com.app.gestionprojetsagile.support;

import com.app.gestionprojetsagile.entity.ProductBacklog;
import com.app.gestionprojetsagile.entity.SprintBacklog;
import com.app.gestionprojetsagile.entity.Task;
import com.app.gestionprojetsagile.entity.User;
import com.app.gestionprojetsagile.entity.UserStory;
import com.app.gestionprojetsagile.enums.MoscowPriority;
import com.app.gestionprojetsagile.enums.Role;

import java.time.LocalDate;
import java.util.concurrent.atomic.AtomicLong;

/** Small factory for test entities (with ids, as if they were persisted). */
public final class TestData {

    private static final AtomicLong IDS = new AtomicLong(1);

    private TestData() {
    }

    public static ProductBacklog backlog() {
        ProductBacklog backlog = new ProductBacklog("Projet test", "desc", null);
        backlog.setId(IDS.getAndIncrement());
        return backlog;
    }

    public static UserStory story(ProductBacklog backlog, String title, int value, int urgency, int risk,
                                  int points, MoscowPriority moscow) {
        UserStory us = new UserStory();
        us.setId(IDS.getAndIncrement());
        us.setTitle(title);
        us.setProductBacklog(backlog);
        us.setBusinessValue(value);
        us.setUrgency(urgency);
        us.setRiskReduction(risk);
        us.setStoryPoints(points);
        us.setMoscow(moscow);
        us.setPriority(Integer.MAX_VALUE);
        backlog.getUserStories().add(us);
        return us;
    }

    public static UserStory story(ProductBacklog backlog, String title) {
        return story(backlog, title, 1, 1, 1, 1, MoscowPriority.SHOULD_HAVE);
    }

    public static SprintBacklog sprint(ProductBacklog backlog, LocalDate start, LocalDate end) {
        SprintBacklog sprint = new SprintBacklog("Sprint", "goal", start, end, backlog);
        sprint.setId(IDS.getAndIncrement());
        backlog.getSprints().add(sprint);
        return sprint;
    }

    public static Task task(UserStory story, String skill) {
        Task task = new Task("task", null, skill, 2);
        task.setId(IDS.getAndIncrement());
        story.addTask(task);
        return task;
    }

    public static User developer(String username, String... skills) {
        User user = new User(username, username + "@test.ma", "pwd", username, Role.DEVELOPER);
        user.setId(IDS.getAndIncrement());
        for (String s : skills) {
            user.getSkills().add(s);
        }
        return user;
    }
}
