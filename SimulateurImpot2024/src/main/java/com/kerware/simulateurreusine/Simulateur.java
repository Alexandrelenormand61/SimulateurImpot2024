package com.kerware.simulateurreusine;

import com.kerware.simulateur.SituationFamiliale;

/**
 * Moteur de calcul de l'impôt.
 */
public class Simulateur {

    private final ConfigurationFiscale config = new ConfigurationFiscale();
    private final CalculateurNombreParts calculateurParts = new CalculateurNombreParts();

    private double revenuFiscalReference = 0;
    private double abattement = 0;
    private double nombreParts = 0;
    private double montantDecote = 0;
    private double impotDeclarantSeul = 0;
    private double impotFinal = 0;

    public long calculImpot(int revenuNet, SituationFamiliale situation, int nbEnfants, int nbHandicapes, boolean isole) {
        this.abattement = calculerAbattement(revenuNet);
        this.revenuFiscalReference = revenuNet - abattement;

        double partsBase = (situation == SituationFamiliale.MARIE || situation == SituationFamiliale.PACSE) ? 2 : 1;
        this.nombreParts = calculateurParts.calculer(situation, nbEnfants, nbHandicapes, isole);

        this.impotDeclarantSeul = appliquerBareme(revenuFiscalReference, partsBase);
        this.impotFinal = appliquerBareme(revenuFiscalReference, nombreParts);

        double gainQuotient = impotDeclarantSeul - impotFinal;
        double plafond = ((nombreParts - partsBase) / 0.5) * ConfigurationFiscale.PLAFOND_QUOTIENT_FAMILIAL;

        if (gainQuotient >= plafond) {
            this.impotFinal = impotDeclarantSeul - plafond;
        }

        this.montantDecote = calculerDecote(impotFinal, partsBase);
        this.impotFinal = impotFinal - montantDecote;

        return Math.round(impotFinal);
    }

    private double calculerAbattement(int revenuNet) {
        double calcul = revenuNet * ConfigurationFiscale.TAUX_ABATTEMENT;
        if (calcul > ConfigurationFiscale.PLAFOND_ABATTEMENT) calcul = ConfigurationFiscale.PLAFOND_ABATTEMENT;
        if (calcul < ConfigurationFiscale.PLANCHER_ABATTEMENT) calcul = ConfigurationFiscale.PLANCHER_ABATTEMENT;
        return calcul;
    }

    private double appliquerBareme(double rfr, double parts) {
        double base = rfr / parts;
        double resultat = 0;
        for (int i = 0; i < 5; i++) {
            if (base >= ConfigurationFiscale.LIMITES[i] && base < ConfigurationFiscale.LIMITES[i + 1]) {
                resultat += (base - ConfigurationFiscale.LIMITES[i]) * ConfigurationFiscale.TAUX[i];
                break;
            } else {
                resultat += (ConfigurationFiscale.LIMITES[i + 1] - ConfigurationFiscale.LIMITES[i]) * ConfigurationFiscale.TAUX[i];
            }
        }
        // Retour à ton calcul d'origine
        return Math.round(resultat * parts);
    }

    private double calculerDecote(double impot, double partsBase) {
        double calcul = 0;
        if (partsBase == 1) {
            if (impot < ConfigurationFiscale.SEUIL_DECOTE_SEUL) {
                calcul = ConfigurationFiscale.MONTANT_MAX_DECOTE_SEUL - (impot * ConfigurationFiscale.TAUX_DECOTE);
            }
        } else if (partsBase == 2) {
            if (impot < ConfigurationFiscale.SEUIL_DECOTE_COUPLE) {
                calcul = ConfigurationFiscale.MONTANT_MAX_DECOTE_COUPLE - (impot * ConfigurationFiscale.TAUX_DECOTE);
            }
        }
        // Retour à ton calcul d'origine
        calcul = Math.round(calcul);
        if (impot <= calcul) {
            calcul = impot;
        }
        return calcul;
    }

    public double getRevenuFiscalReference() { return revenuFiscalReference; }
    public double getAbattement() { return abattement; }
    public double getNombreParts() { return nombreParts; }
    public double getMontantDecote() { return montantDecote; }
    public double getImpotFinal() { return impotFinal; }
    public double getImpotDeclarantSeul() { return impotDeclarantSeul; }
}