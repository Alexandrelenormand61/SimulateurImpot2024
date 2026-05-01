package com.kerware.simulateurreusine;

import com.kerware.simulateur.SituationFamiliale;

public class Simulateur {

    // On instancie nos deux nouvelles classes
    private final ConfigurationFiscale config = new ConfigurationFiscale();
    private final CalculateurNombreParts calculateurParts = new CalculateurNombreParts();

    // On garde uniquement les variables nécessaires aux Getters (pour l'adaptateur)
    private double rFRef = 0;
    private double abt = 0;
    private double nbPts = 0;
    private double decote = 0;
    private double mImpDecl = 0;
    private double mImp = 0;

    public long calculImpot(int revNet, SituationFamiliale sitFam, int nbEnfants, int nbEnfantsHandicapes, boolean parentIsol) {

        this.abt = calculerAbattement(revNet);
        this.rFRef = revNet - abt;

        double nbPtsDecl = (sitFam == SituationFamiliale.MARIE || sitFam == SituationFamiliale.PACSE) ? 2 : 1;

        // Appel au nouveau calculateur de parts
        this.nbPts = calculateurParts.calculer(sitFam, nbEnfants, nbEnfantsHandicapes, parentIsol);

        // impôt des declarants
        this.mImpDecl = appliquerBareme(rFRef, nbPtsDecl);

        // impôt foyer fiscal complet
        this.mImp = appliquerBareme(rFRef, nbPts);

        // baisse impot
        double baisseImpot = mImpDecl - mImp;

        // dépassement plafond
        double ecartPts = nbPts - nbPtsDecl;
        double plafond = (ecartPts / 0.5) * config.PLAFOND_QUOTIENT_FAMILIAL;

        if ( baisseImpot >= plafond ) {
            this.mImp = mImpDecl - plafond;
        }

        // Calcul de la décote
        this.decote = calculerDecote(this.mImp, nbPtsDecl);
        this.mImp = this.mImp - this.decote;

        return Math.round( this.mImp );
    }

    private double calculerAbattement(int revenuNet) {
        double abattementCalcule = revenuNet * config.TAUX_ABATTEMENT;

        if (abattementCalcule > config.PLAFOND_ABATTEMENT) {
            abattementCalcule = config.PLAFOND_ABATTEMENT;
        }

        if (abattementCalcule < config.PLANCHER_ABATTEMENT) {
            abattementCalcule = config.PLANCHER_ABATTEMENT;
        }

        return abattementCalcule;
    }

    private double appliquerBareme(double revenuFiscalReference, double nombreParts) {
        double revenuImposable = revenuFiscalReference / nombreParts;
        double impot = 0;
        int i = 0;

        do {
            if ( revenuImposable >= config.LIMITES[i] && revenuImposable < config.LIMITES[i+1] ) {
                impot += ( revenuImposable - config.LIMITES[i] ) * config.TAUX[i];
                break;
            } else {
                impot += ( config.LIMITES[i+1] - config.LIMITES[i] ) * config.TAUX[i];
            }
            i++;
        } while( i < 5);

        impot = impot * nombreParts;
        return Math.round(impot);
    }

    private double calculerDecote(double impotInitial, double nombrePartsDeclarant) {
        double decoteCalculee = 0;

        if (nombrePartsDeclarant == 1) {
            if (impotInitial < config.SEUIL_DECOTE_SEUL) {
                decoteCalculee = config.MONTANT_MAX_DECOTE_SEUL - (impotInitial * config.TAUX_DECOTE);
            }
        } else if (nombrePartsDeclarant == 2) {
            if (impotInitial < config.SEUIL_DECOTE_COUPLE) {
                decoteCalculee = config.MONTANT_MAX_DECOTE_COUPLE - (impotInitial * config.TAUX_DECOTE);
            }
        }

        decoteCalculee = Math.round(decoteCalculee);

        if (impotInitial <= decoteCalculee) {
            decoteCalculee = impotInitial;
        }

        return decoteCalculee;
    }

    public static void main(String[] args) {
        Simulateur simulateur = new Simulateur();
        System.out.println("Impot sur le revenu net : " + simulateur.calculImpot(65000, SituationFamiliale.MARIE, 3, 0, false));
        System.out.println("Impot sur le revenu net : " + simulateur.calculImpot(65000, SituationFamiliale.MARIE, 3, 1, false));
        System.out.println("Impot sur le revenu net : " + simulateur.calculImpot(35000, SituationFamiliale.DIVORCE, 1, 0, true));
        System.out.println("Impot sur le revenu net : " + simulateur.calculImpot(35000, SituationFamiliale.DIVORCE, 2, 0, true));
        System.out.println("Impot sur le revenu net : " + simulateur.calculImpot(50000, SituationFamiliale.DIVORCE, 3, 0, true));
        System.out.println("Impot sur le revenu net : " + simulateur.calculImpot(50000, SituationFamiliale.DIVORCE, 3, 1, true));
        System.out.println("Impot sur le revenu net : " + simulateur.calculImpot(200000, SituationFamiliale.CELIBATAIRE, 0, 0, true));
    }

    public double getrFRef() { return rFRef; }
    public double getAbt() { return abt; }
    public double getNbPts() { return nbPts; }
    public double getDecote() { return decote; }
    public double getmImp() { return mImp; }
    public double getmImpDecl() { return mImpDecl; }
}