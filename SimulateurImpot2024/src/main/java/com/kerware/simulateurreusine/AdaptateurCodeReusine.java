package com.kerware.simulateurreusine;

import com.kerware.simulateur.ICalculateurImpot;
import com.kerware.simulateur.SituationFamiliale;

public class AdaptateurCodeReusine implements ICalculateurImpot {
    private final Simulateur simulateur = new Simulateur();
    private int revenu;
    private SituationFamiliale situation;
    private int enfants;
    private int handicap;
    private boolean isole;

    @Override public void setRevenusNet(int r) { this.revenu = r; }
    @Override public void setSituationFamiliale(SituationFamiliale s) { this.situation = s; }
    @Override public void setNbEnfantsACharge(int n) { this.enfants = n; }
    @Override public void setNbEnfantsSituationHandicap(int n) { this.handicap = n; }
    @Override public void setParentIsole(boolean b) { this.isole = b; }

    @Override public void calculImpotSurRevenuNet() {
        simulateur.calculImpot(revenu, situation, enfants, handicap, isole);
    }

    @Override public int getRevenuFiscalReference() { return (int) simulateur.getRevenuFiscalReference(); }
    @Override public int getAbattement() { return (int) simulateur.getAbattement(); }
    @Override public int getNbPartsFoyerFiscal() { return (int) simulateur.getNombreParts(); }
    @Override public int getImpotAvantDecote() { return (int) simulateur.getImpotDeclarantSeul(); }
    @Override public int getDecote() { return (int) simulateur.getMontantDecote(); }
    @Override public int getImpotSurRevenuNet() { return (int) simulateur.getImpotFinal(); }
}