package com.kerware.simulateurreusine;

import com.kerware.simulateur.SituationFamiliale;

/**
 * Gère uniquement la logique du quotient familial.
 */
public class CalculateurNombreParts {

    public double calculer(SituationFamiliale sitFam, int nbEnfants, int nbEnfantsHandicapes, boolean parentIsol) {
        double partsDeclarant = switch (sitFam) {
            case MARIE, PACSE -> 2.0;
            default -> 1.0;
        };

        // Cas particulier Veuf avec enfants
        if (sitFam == SituationFamiliale.VEUF && nbEnfants > 0) {
            partsDeclarant = 2.0;
        }

        double partsEnfants = (nbEnfants <= 2) ? nbEnfants * 0.5 : 1.0 + (nbEnfants - 2);
        double partsBonus = (parentIsol && nbEnfants > 0 ? 0.5 : 0) + (nbEnfantsHandicapes * 0.5);

        return partsDeclarant + partsEnfants + partsBonus;
    }
}