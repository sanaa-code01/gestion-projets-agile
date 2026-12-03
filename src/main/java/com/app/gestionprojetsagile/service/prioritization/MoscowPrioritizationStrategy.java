package com.app.gestionprojetsagile.service.prioritization;

import com.app.gestionprojetsagile.entity.UserStory;
import com.app.gestionprojetsagile.enums.MoscowPriority;
import com.app.gestionprojetsagile.enums.PrioritizationTechnique;
import org.springframework.stereotype.Component;

/**
 * MoSCoW: the category decides first (Must > Should > Could > Won't);
 * inside a category, business value, urgency, risk and dependencies break ties.
 */
@Component
public class MoscowPrioritizationStrategy implements PrioritizationStrategy {

    private static final int CATEGORY_WEIGHT = 1000;

    @Override
    public PrioritizationTechnique technique() {
        return PrioritizationTechnique.MOSCOW;
    }

    @Override
    public double score(UserStory story, long dependentsCount) {
        MoscowPriority moscow = story.getMoscow() != null ? story.getMoscow() : MoscowPriority.COULD_HAVE;
        return moscow.getWeight() * CATEGORY_WEIGHT
                + story.getBusinessValue() + story.getUrgency() + story.getRiskReduction() + dependentsCount;
    }
}
