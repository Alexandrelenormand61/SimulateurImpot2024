package com.kerware.simulateurreusine;

import com.kerware.simulateur.SituationFamiliale;

/**
 *  Cette classe permet de simuler le calcul de l'impôt sur le revenu
 *  en France pour l'année 2024 sur les revenus de l'année 2023 pour
 *  des cas simples de contribuables célibataires, mariés, divorcés, veufs
 *  ou pacsés avec ou sans enfants à charge ou enfants en situation de handicap
 *  et parent isolé.
 */
public class Simulateur {

    private int l00 = 0 ;
    private int l01 = 11294;
    private int l02 = 28797;
    private int l03 = 82341;
    private int l04 = 177106;
    private int l05 = Integer.MAX_VALUE;

    private int[] limites = new int[6];

    private double t00 = 0.0;
    private double t01 = 0.11;
    private double t02 = 0.3;
    private double t03 = 0.41;
    private double t04 = 0.45;

    private double[] taux = new double[5];

    private int PLAFOND_ABATTEMENT = 14171;
    private int PLANCHER_ABATTEMENT = 495;
    private double TAUX_ABATTEMENT = 0.1;

    private double PLAFOND_QUOTIENT_FAMILIAL = 1759;

    private double SEUIL_DECOTE_SEUL = 1929;
    private double SEUIL_DECOTE_COUPLE = 3191;

    private double MONTANT_MAX_DECOTE_SEUL = 873;
    private double MONTANT_MAX_DECOTE_COUPLE = 1444;

    private double tauxDecote = 0.4525;

    private int rNet = 0;
    private int nbEnf = 0;
    private int nbEnfH = 0;

    private double rFRef = 0;
    private double rImposable = 0;

    private double abt = 0;

    private double nbPtsDecl = 0;
    private double nbPts = 0;
    private double decote = 0;

    private double mImpDecl = 0;
    private double mImp = 0;

    private boolean parIso = false;


    public long calculImpot(int revNet, SituationFamiliale sitFam, int nbEnfants, int nbEnfantsHandicapes, boolean parentIsol) {

        rNet = revNet;
        nbEnf = nbEnfants;
        nbEnfH = nbEnfantsHandicapes;
        parIso = parentIsol;

        limites[0] = l00;
        limites[1] = l01;
        limites[2] = l02;
        limites[3] = l03;
        limites[4] = l04;
        limites[5] = l05;

        taux[0] = t00;
        taux[1] = t01;
        taux[2] = t02;
        taux[3] = t03;
        taux[4] = t04;

        abt = calculerAbattement(rNet);
        rFRef = rNet - abt;

        if (sitFam == SituationFamiliale.MARIE || sitFam == SituationFamiliale.PACSE) {
            nbPtsDecl = 2;
        } else {
            nbPtsDecl = 1;
        }

        nbPts = calculerNombreParts(sitFam, nbEnf, nbEnfH, parIso);

        // impôt des declarants
        mImpDecl = appliquerBareme(rFRef, nbPtsDecl);

        // impôt foyer fiscal complet
        mImp = appliquerBareme(rFRef, nbPts);

        // baisse impot
        double baisseImpot = mImpDecl - mImp;

        // dépassement plafond
        double ecartPts = nbPts - nbPtsDecl;
        double plafond = (ecartPts / 0.5) * PLAFOND_QUOTIENT_FAMILIAL;

        if ( baisseImpot >= plafond ) {
            mImp = mImpDecl - plafond;
        }

        // Calcul de la décote
        decote = calculerDecote(mImp, nbPtsDecl);
        mImp = mImp - decote;

        return Math.round( mImp );
    }

    private double calculerAbattement(int revenuNet) {
        double abattementCalcule = revenuNet * TAUX_ABATTEMENT;

        if (abattementCalcule > PLAFOND_ABATTEMENT) {
            abattementCalcule = PLAFOND_ABATTEMENT;
        }

        if (abattementCalcule < PLANCHER_ABATTEMENT) {
            abattementCalcule = PLANCHER_ABATTEMENT;
        }

        return abattementCalcule;
    }

    private double appliquerBareme(double revenuFiscalReference, double nombreParts) {
        double revenuImposable = revenuFiscalReference / nombreParts;
        double impot = 0;
        int i = 0;

        do {
            if ( revenuImposable >= limites[i] && revenuImposable < limites[i+1] ) {
                impot += ( revenuImposable - limites[i] ) * taux[i];
                break;
            } else {
                impot += ( limites[i+1] - limites[i] ) * taux[i];
            }
            i++;
        } while( i < 5);

        impot = impot * nombreParts;
        return Math.round(impot);
    }

    private double calculerNombreParts(SituationFamiliale sitFam, int nbEnfants, int nbEnfantsHandicapes, boolean parentIsol) {
        double partsDeclarant = 0;

        // Logique des déclarants
        switch (sitFam) {
            case MARIE, PACSE -> partsDeclarant = 2;
            case CELIBATAIRE, DIVORCE, VEUF -> partsDeclarant = 1;
        }

        // Cas particulier Veuf avec enfants (Garde la part du conjoint décédé)
        if (sitFam == SituationFamiliale.VEUF && nbEnfants > 0) {
            partsDeclarant = 2;
        }

        double partsEnfants = 0;
        if (nbEnfants <= 2) {
            partsEnfants = nbEnfants * 0.5;
        } else {
            partsEnfants = 1.0 + (nbEnfants - 2); // 0.5 pour les 2 premiers, 1 pour les suivants
        }

        double partsBonus = 0;
        if (parentIsol && nbEnfants > 0) {
            partsBonus += 0.5;
        }
        partsBonus += nbEnfantsHandicapes * 0.5;

        return partsDeclarant + partsEnfants + partsBonus;
    }

    private double calculerDecote(double impotInitial, double nombrePartsDeclarant) {
        double decoteCalculee = 0;

        if (nombrePartsDeclarant == 1) {
            if (impotInitial < SEUIL_DECOTE_SEUL) {
                decoteCalculee = MONTANT_MAX_DECOTE_SEUL - (impotInitial * tauxDecote);
            }
        } else if (nombrePartsDeclarant == 2) {
            if (impotInitial < SEUIL_DECOTE_COUPLE) {
                decoteCalculee = MONTANT_MAX_DECOTE_COUPLE - (impotInitial * tauxDecote);
            }
        }

        decoteCalculee = Math.round(decoteCalculee);

        // La décote ne peut pas être supérieure à l'impôt lui-même
        if (impotInitial <= decoteCalculee) {
            decoteCalculee = impotInitial;
        }

        return decoteCalculee;
    }

    public static void main(String[] args) {
        Simulateur simulateur = new Simulateur();
        long impot = simulateur.calculImpot(65000, SituationFamiliale.MARIE, 3, 0, false);
        System.out.println("Impot sur le revenu net : " + impot);
        impot = simulateur.calculImpot(65000, SituationFamiliale.MARIE, 3, 1, false);
        System.out.println("Impot sur le revenu net : " + impot);
        impot = simulateur.calculImpot(35000, SituationFamiliale.DIVORCE, 1, 0, true);
        System.out.println("Impot sur le revenu net : " + impot);
        impot = simulateur.calculImpot(35000, SituationFamiliale.DIVORCE, 2, 0, true);
        System.out.println("Impot sur le revenu net : " + impot);
        impot = simulateur.calculImpot(50000, SituationFamiliale.DIVORCE, 3, 0, true);
        System.out.println("Impot sur le revenu net : " + impot);
        impot = simulateur.calculImpot(50000, SituationFamiliale.DIVORCE, 3, 1, true);
        System.out.println("Impot sur le revenu net : " + impot);
        impot = simulateur.calculImpot(200000, SituationFamiliale.CELIBATAIRE, 0, 0, true);
        System.out.println("Impot sur le revenu net : " + impot);
    }

    public double getrFRef() {
        return rFRef;
    }

    public int getL00() {
        return l00;
    }

    public double getAbt() {
        return abt;
    }

    public double getNbPts() {
        return nbPts;
    }

    public double getDecote() {
        return decote;
    }

    public double getmImp() {
        return mImp;
    }

    public double getmImpDecl() {
        return mImpDecl;
    }
}