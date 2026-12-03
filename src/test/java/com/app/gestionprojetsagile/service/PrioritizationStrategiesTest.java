package com.app.gestionprojetsagile.service;

import com.app.gestionprojetsagile.entity.ProductBacklog;
import com.app.gestionprojetsagile.entity.UserStory;
import com.app.gestionprojetsagile.enums.MoscowPriority;
import com.app.gestionprojetsagile.enums.PrioritizationTechnique;
import com.app.gestionprojetsagile.service.prioritization.MoscowPrioritizationStrategy;
import com.app.gestionprojetsagile.service.prioritization.PrioritizationStrategyFactory;
import com.app.gestionprojetsagile.service.prioritization.ValueEffortPrioritizationStrategy;
import com.app.gestionprojetsagile.service.prioritization.WsjfPrioritizationStrategy;
import com.app.gestionprojetsagile.support.TestData;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

class PrioritizationStrategiesTest {

    private final ProductBacklog backlog = TestData.backlog();

    @Test
    void wsjfIsCostOfDelayDividedByJobSize() {
        UserStory us = TestData.story(backlog, "US", 8, 5, 2, 5, MoscowPriority.MUST_HAVE);

        // (8 + 5 + 2 + 1 dependent) / 5
        assertThat(new WsjfPrioritizationStrategy().score(us, 1)).isCloseTo(3.2, within(0.001));
    }

    @Test
    void valueEffortFavoursQuickWins() {
        var strategy = new ValueEffortPrioritizationStrategy();
        UserStory quickWin = TestData.story(backlog, "quick", 5, 1, 1, 1, MoscowPriority.COULD_HAVE);
        UserStory bigProject = TestData.story(backlog, "big", 8, 1, 1, 13, MoscowPriority.MUST_HAVE);

        assertThat(strategy.score(quickWin, 0)).isGreaterThan(strategy.score(bigProject, 0));
    }

    @Test
    void moscowCategoryAlwaysWinsOverValue() {
        var strategy = new MoscowPrioritizationStrategy();
        UserStory must = TestData.story(backlog, "must", 1, 1, 1, 8, MoscowPriority.MUST_HAVE);
        UserStory could = TestData.story(backlog, "could", 10, 10, 10, 1, MoscowPriority.COULD_HAVE);

        assertThat(strategy.score(must, 0)).isGreaterThan(strategy.score(could, 5));
    }

    @Test
    void factoryReturnsTheStrategyOfEachTechnique() {
        var factory = new PrioritizationStrategyFactory(List.of(
                new MoscowPrioritizationStrategy(),
                new ValueEffortPrioritizationStrategy(),
                new WsjfPrioritizationStrategy()));

        for (PrioritizationTechnique technique : PrioritizationTechnique.values()) {
            assertThat(factory.get(technique).technique()).isEqualTo(technique);
        }
    }
}
