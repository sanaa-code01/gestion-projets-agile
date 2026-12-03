package com.app.gestionprojetsagile.repository;

import com.app.gestionprojetsagile.entity.UserStory;
import com.app.gestionprojetsagile.enums.Status;
import com.app.gestionprojetsagile.exception.ResourceNotFoundException;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface UserStoryRepository extends JpaRepository<UserStory, Long>, JpaSpecificationExecutor<UserStory> {

    List<UserStory> findByProductBacklogId(Long productBacklogId);

    List<UserStory> findByProductBacklogIdAndSprintBacklogIsNullAndStatusNot(Long productBacklogId, Status status);

    List<UserStory> findByEpicId(Long epicId);

    List<UserStory> findBySprintBacklogId(Long sprintBacklogId);

    long countByProductBacklogId(Long productBacklogId);

    long countByProductBacklogIdAndStatus(Long productBacklogId, Status status);

    /**
     * For each story of the backlog that others depend on: [storyId, number of stories it unblocks].
     */
    @Query("""
            select d.id, count(us)
            from UserStory us join us.dependsOn d
            where us.productBacklog.id = :backlogId
            group by d.id
            """)
    List<Object[]> countDependentsByBacklog(@Param("backlogId") Long backlogId);

    default UserStory getOrThrow(Long id) {
        return findById(id).orElseThrow(() -> new ResourceNotFoundException("User Story", id));
    }
}
