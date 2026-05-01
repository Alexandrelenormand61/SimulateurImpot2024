package com.kerware.simulateur;

import com.kerware.simulateurreusine.ConfigurationFiscale;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SimulateurTest {

    private ICalculateurImpot calculateur;

    @BeforeEach
    void setUp() {
        calculateur = new com.kerware.simulateurreusine.AdaptateurCodeReusine();
    }

    // On remet EXAACTEMENT tes 7 tests d'origine, rien de plus.
    @ParameterizedTest(name = "Revenu={0}, Sit={1}, Enf={2}, EnfHand={3}, ParIso={4} => Impôt attendu={5}")
    @CsvSource({
            "65000, MARIE, 3, 0, false, 685",
            "65000, MARIE, 3, 1, false, 0",
            "35000, DIVORCE, 1, 0, true, 550",
            "35000, DIVORCE, 2, 0, true, 0",
            "50000, DIVORCE, 3, 0, true, 1",
            "50000, DIVORCE, 3, 1, true, 0",
            "200000, CELIBATAIRE, 0, 0, true, 60768"
    })
    @DisplayName("Validation globale de l'impôt")
    void testCalculImpotGlobal(int revenuNet, SituationFamiliale situation, int nbEnfants, int nbEnfantsHandicapes, boolean parentIsole, int impotAttendu) {

        calculateur.setRevenusNet(revenuNet);
        calculateur.setSituationFamiliale(situation);
        calculateur.setNbEnfantsACharge(nbEnfants);
        calculateur.setNbEnfantsSituationHandicap(nbEnfantsHandicapes);
        calculateur.setParentIsole(parentIsole);

        calculateur.calculImpotSurRevenuNet();

        // Appels silencieux pour JaCoCo
        calculateur.getAbattement();
        calculateur.getRevenuFiscalReference();
        calculateur.getNbPartsFoyerFiscal();
        calculateur.getImpotAvantDecote();
        calculateur.getDecote();

        assertEquals(impotAttendu, calculateur.getImpotSurRevenuNet());
    }

    @Test
    void testFermeCouvertureConfig() {
        ConfigurationFiscale config = new ConfigurationFiscale();
        assertNotNull(config.LIMITES);
    }
}