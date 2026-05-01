package com.kerware.simulateurreusine;

import com.kerware.simulateur.SituationFamiliale;

/**
 * Gère la logique du nombre de parts du foyer.
 */
public class CalculateurNombreParts {

    public double calculer(SituationFamiliale situation, int nbEnfants, int nbHandicapes, boolean parentIsole) {
        double partsDeclarant = (situation == SituationFamiliale.MARIE
                || situation == SituationFamiliale.PACSE) ? 2.0 : 1.0;

        if (situation == SituationFamiliale.VEUF && nbEnfants > 0) {
            partsDeclarant = 2.0;
        }

        double partsEnfants = (nbEnfants <= 2) ? nbEnfants * 0.5 : 1.0 + (nbEnfants - 2);
        double partsBonus = (parentIsole && nbEnfants > 0 ? 0.5 : 0) + (nbHandicapes * 0.5);

        return partsDeclarant + partsEnfants + partsBonus;
    }
}