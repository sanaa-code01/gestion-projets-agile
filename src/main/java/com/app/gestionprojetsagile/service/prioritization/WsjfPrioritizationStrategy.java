package com.app.gestionprojetsagile.service.prioritization;

import com.app.gestionprojetsagile.entity.UserStory;
import com.app.gestionprojetsagile.enums.PrioritizationTechnique;
import org.springframework.stereotype.Component;

/**
 * WSJF (SAFe): Cost of Delay / Job Size.
 * <pre>
 * Cost of Delay = Business Value + Time Criticality (urgence) + Risk Reduction | Opportunity Enablement
 * Job Size      = story points
 * </pre>
 * The number of stories unblocked by this one counts as "opportunity enablement".
 */
@Component
public class WsjfPrioritizationStrategy implements PrioritizationStrategy {

    @Override
    public PrioritizationTechnique technique() {
        return PrioritizationTechnique.WSJF;
    }

    @Override
    public double score(UserStory story, long dependentsCount) {
        double costOfDelay = story.getBusinessValue() + story.getUrgency()
                + story.getRiskReduction() + dependentsCount;
        return costOfDelay / Math.max(1, story.getStoryPoints());
    }
}
