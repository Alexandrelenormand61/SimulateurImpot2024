package com.kerware.simulateurreusine;

/**
 * Paramètres légaux pour le calcul de l'impôt 2024.
 */
public class ConfigurationFiscale {
    public static final int[] LIMITES = {0, 11294, 28797, 82341, 177106, Integer.MAX_VALUE};
    public static final double[] TAUX = {0.0, 0.11, 0.3, 0.41, 0.45};

    public static final int PLAFOND_ABATTEMENT = 14171;
    public static final int PLANCHER_ABATTEMENT = 495;
    public static final double TAUX_ABATTEMENT = 0.1;

    public static final double PLAFOND_QUOTIENT_FAMILIAL = 1759;

    public static final double SEUIL_DECOTE_SEUL = 1929;
    public static final double SEUIL_DECOTE_COUPLE = 3191;
    public static final double MONTANT_MAX_DECOTE_SEUL = 873;
    public static final double MONTANT_MAX_DECOTE_COUPLE = 1444;
    public static final double TAUX_DECOTE = 0.4525;
}