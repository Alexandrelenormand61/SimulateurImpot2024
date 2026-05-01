package com.kerware.simulateur;

public class AdaptateurCodeHerite implements ICalculateurImpot {

    private Simulateur simulateurLegacy;

    // Variables pour stocker temporairement les données avant de lancer le calcul
    private int rNet;
    private SituationFamiliale sitFam;
    private int nbEnf;
    private int nbEnfH;
    private boolean parIso;

    public AdaptateurCodeHerite() {
        this.simulateurLegacy = new Simulateur();
    }

    @Override
    public void setRevenusNet(int rn) { this.rNet = rn; }

    @Override
    public void setSituationFamiliale(SituationFamiliale sf) { this.sitFam = sf; }

    @Override
    public void setNbEnfantsACharge(int nbe) { this.nbEnf = nbe; }

    @Override
    public void setNbEnfantsSituationHandicap(int nbesh) { this.nbEnfH = nbesh; }

    @Override
    public void setParentIsole(boolean pi) { this.parIso = pi; }

    @Override
    public void calculImpotSurRevenuNet() {
        // C'est ici qu'on fait le pont ! On appelle la vieille méthode avec nos variables stockées.
        this.simulateurLegacy.calculImpot(this.rNet, this.sitFam, this.nbEnf, this.nbEnfH, this.parIso);
    }

    @Override
    public int getRevenuFiscalReference() { return (int) this.simulateurLegacy.getrFRef(); }

    @Override
    public int getAbattement() { return (int) this.simulateurLegacy.getAbt(); }

    @Override
    public int getNbPartsFoyerFiscal() { return (int) this.simulateurLegacy.getNbPts(); }

    @Override
    public int getImpotAvantDecote() { return (int) this.simulateurLegacy.getmImpDecl(); }

    @Override
    public int getDecote() { return (int) this.simulateurLegacy.getDecote(); }

    @Override
    public int getImpotSurRevenuNet() { return (int) this.simulateurLegacy.getmImp(); }
}