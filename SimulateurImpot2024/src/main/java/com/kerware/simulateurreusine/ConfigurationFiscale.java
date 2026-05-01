package com.kerware.simulateurreusine;

/**
 * Contient les paramètres légaux pour le calcul 2024.
 * Centraliser ces données permet de rendre le code modulaire.
 */
public class ConfigurationFiscale {
    // Barème progressif
    public final int[] LIMITES = {0, 11294, 28797, 82341, 177106, Integer.MAX_VALUE};
    public final double[] TAUX = {0.0, 0.11, 0.3, 0.41, 0.45};

    // Abattement 10%
    public final int PLAFOND_ABATTEMENT = 14171;
    public final int PLANCHER_ABATTEMENT = 495;
    public final double TAUX_ABATTEMENT = 0.1;

    // Quotient familial
    public final double PLAFOND_QUOTIENT_FAMILIAL = 1759;

    // Décote
    public final double SEUIL_DECOTE_SEUL = 1929;
    public final double SEUIL_DECOTE_COUPLE = 3191;
    public final double MONTANT_MAX_DECOTE_SEUL = 873;
    public final double MONTANT_MAX_DECOTE_COUPLE = 1444;
    public final double TAUX_DECOTE = 0.4525;
}