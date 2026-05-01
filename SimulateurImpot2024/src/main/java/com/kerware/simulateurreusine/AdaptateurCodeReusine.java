package com.kerware.simulateurreusine;

import com.kerware.simulateur.ICalculateurImpot;
import com.kerware.simulateur.SituationFamiliale;

public class AdaptateurCodeReusine implements ICalculateurImpot {

    // On instancie bien le NOUVEAU simulateur (celui qu'on va nettoyer)
    private Simulateur simulateurReusine;

    private int rNet;
    private SituationFamiliale sitFam;
    private int nbEnf;
    private int nbEnfH;
    private boolean parIso;

    public AdaptateurCodeReusine() {
        this.simulateurReusine = new Simulateur();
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
        this.simulateurReusine.calculImpot(this.rNet, this.sitFam, this.nbEnf, this.nbEnfH, this.parIso);
    }

    @Override
    public int getRevenuFiscalReference() { return (int) this.simulateurReusine.getrFRef(); }

    @Override
    public int getAbattement() { return (int) this.simulateurReusine.getAbt(); }

    @Override
    public int getNbPartsFoyerFiscal() { return (int) this.simulateurReusine.getNbPts(); }

    @Override
    public int getImpotAvantDecote() { return (int) this.simulateurReusine.getmImpDecl(); }

    @Override
    public int getDecote() { return (int) this.simulateurReusine.getDecote(); }

    @Override
    public int getImpotSurRevenuNet() { return (int) this.simulateurReusine.getmImp(); }
}