package com.app.gestionprojetsagile.service.prioritization;

import com.app.gestionprojetsagile.entity.UserStory;
import com.app.gestionprojetsagile.enums.PrioritizationTechnique;
import org.springframework.stereotype.Component;

/**
 * Valeur vs Effort: impact (business value + unblocked stories) divided by the effort (story points).
 * "Quick wins" (high value, low effort) come first.
 */
@Component
public class ValueEffortPrioritizationStrategy implements PrioritizationStrategy {

    @Override
    public PrioritizationTechnique technique() {
        return PrioritizationTechnique.VALUE_EFFORT;
    }

    @Override
    public double score(UserStory story, long dependentsCount) {
        double value = story.getBusinessValue() + dependentsCount;
        return value / Math.max(1, story.getStoryPoints());
    }
}
