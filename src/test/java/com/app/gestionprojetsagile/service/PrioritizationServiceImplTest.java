package com.app.gestionprojetsagile.service;

import com.app.gestionprojetsagile.dto.response.PrioritizationResult;
import com.app.gestionprojetsagile.dto.response.UserStoryResponse;
import com.app.gestionprojetsagile.entity.ProductBacklog;
import com.app.gestionprojetsagile.entity.UserStory;
import com.app.gestionprojetsagile.enums.MoscowPriority;
import com.app.gestionprojetsagile.enums.PrioritizationTechnique;
import com.app.gestionprojetsagile.mapper.UserStoryMapper;
import com.app.gestionprojetsagile.repository.ProductBacklogRepository;
import com.app.gestionprojetsagile.repository.UserStoryRepository;
import com.app.gestionprojetsagile.service.impl.PrioritizationServiceImpl;
import com.app.gestionprojetsagile.service.prioritization.MoscowPrioritizationStrategy;
import com.app.gestionprojetsagile.service.prioritization.PrioritizationStrategyFactory;
import com.app.gestionprojetsagile.service.prioritization.ValueEffortPrioritizationStrategy;
import com.app.gestionprojetsagile.service.prioritization.WsjfPrioritizationStrategy;
import com.app.gestionprojetsagile.support.TestData;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PrioritizationServiceImplTest {

    @Mock
    private UserStoryRepository userStoryRepository;
    @Mock
    private ProductBacklogRepository productBacklogRepository;

    private PrioritizationServiceImpl service;
    private ProductBacklog backlog;

    @BeforeEach
    void setUp() {
        var factory = new PrioritizationStrategyFactory(List.of(new MoscowPrioritizationStrategy(),
                new ValueEffortPrioritizationStrategy(), new WsjfPrioritizationStrategy()));
        service = new PrioritizationServiceImpl(userStoryRepository, productBacklogRepository, factory,
                new UserStoryMapper());
        backlog = TestData.backlog();
    }

    @Test
    void wsjfRanksTheBacklogAndPersistsThePriority() {
        UserStory low = TestData.story(backlog, "low", 2, 1, 1, 8, MoscowPriority.SHOULD_HAVE);   // 0.5
        UserStory high = TestData.story(backlog, "high", 8, 8, 4, 2, MoscowPriority.SHOULD_HAVE); // 10
        UserStory mid = TestData.story(backlog, "mid", 5, 3, 2, 5, MoscowPriority.SHOULD_HAVE);   // 2
        when(productBacklogRepository.getOrThrow(backlog.getId())).thenReturn(backlog);
        when(userStoryRepository.findByProductBacklogId(backlog.getId())).thenReturn(List.of(low, high, mid));
        when(userStoryRepository.countDependentsByBacklog(backlog.getId())).thenReturn(Collections.emptyList());

        PrioritizationResult result = service.prioritize(backlog.getId(), PrioritizationTechnique.WSJF);

        assertThat(result.orderedUserStories()).extracting(UserStoryResponse::title)
                .containsExactly("high", "mid", "low");
        assertThat(high.getPriority()).isEqualTo(1);
        assertThat(low.getPriority()).isEqualTo(3);
        assertThat(high.getPriorityScore()).isEqualTo(10.0);
    }

    @Test
    void manualMoveRenumbersTheBacklog() {
        UserStory a = TestData.story(backlog, "a");
        UserStory b = TestData.story(backlog, "b");
        UserStory c = TestData.story(backlog, "c");
        a.setPriority(1);
        b.setPriority(2);
        c.setPriority(3);
        when(userStoryRepository.getOrThrow(c.getId())).thenReturn(c);
        when(userStoryRepository.findByProductBacklogId(backlog.getId())).thenReturn(List.of(a, b, c));

        service.moveToRank(c.getId(), 1);

        assertThat(c.getPriority()).isEqualTo(1);
        assertThat(a.getPriority()).isEqualTo(2);
        assertThat(b.getPriority()).isEqualTo(3);
    }
}
