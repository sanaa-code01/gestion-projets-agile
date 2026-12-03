package com.app.gestionprojetsagile.service.prioritization;

import com.app.gestionprojetsagile.entity.UserStory;
import com.app.gestionprojetsagile.enums.PrioritizationTechnique;

/**
 * <b>Strategy pattern</b>: one implementation per prioritisation technique
 * (MoSCoW, Valeur vs Effort, WSJF).
 * <p>
 * Open/Closed principle: adding a technique = adding a new {@code @Component}
 * implementing this interface; no existing class has to change.
 */
public interface PrioritizationStrategy {

    PrioritizationTechnique technique();

    /**
     * @param story           the story to evaluate
     * @param dependentsCount number of stories that depend on this one (factor "Dépendances")
     * @return a score: the higher, the more important
     */
    double score(UserStory story, long dependentsCount);
}
