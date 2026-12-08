package com.example.santeimc.domain.model;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

public class ImcResultFactoryTest {

    @Test
    public void createShouldReturnCompleteImcResult() {

        // Creation du profil
        PersonProfile profile = new PersonProfile(
                PersonAge.fromYears(25),
                GrowthReferenceSex.FEMALE
        );

        // Creation du resultat IMC
        ImcResult result = ImcResultFactory.create(
                70.0,
                175.0,
                profile
        );

        // Verification des donnees du resultat
        assertNotNull(result);
        assertEquals(70.0, result.getWeightKg(), 0.000001);
        assertEquals(175.0, result.getHeightCm(), 0.000001);
        assertEquals(22.857142857, result.getImc(), 0.000001);
        assertEquals(22.9, result.getDisplayedImc(), 0.000001);
        // Verification de l'age en mois
        assertEquals(300, result.getAge().getTotalMonths());

        // Verification de l'interpretation
        assertTrue(
                result.getInterpretation().contains("plage de référence adulte")
        );
    }

    @Test(expected = IllegalArgumentException.class)
    public void createShouldRejectNullProfile() {

        // Verification d'un profil absent
        ImcResultFactory.create(70.0, 175.0, null);
    }
}