package com.example.santeimc.domain.interpretation;

import com.example.santeimc.domain.model.GrowthReferenceSex;
import com.example.santeimc.domain.model.PersonAge;
import com.example.santeimc.domain.model.PersonProfile;

import org.junit.Test;

import static org.junit.Assert.assertTrue;

public class ImcInterpreterTest {

    @Test
    public void interpretShouldAvoidCategoryForChildrenUnderTwo() {

        // Creation du profil d'un enfant de moins de deux ans
        PersonProfile profile = new PersonProfile(
                PersonAge.fromMonths(18),
                GrowthReferenceSex.FEMALE
        );

        // Verification de l'interpretation
        String result = ImcInterpreter.interpret(16.0, profile);

        assertTrue(result.contains("courbes de croissance"));
    }

    @Test
    public void interpretShouldNotUseAdultCategoriesForTeenagers() {

        // Creation du profil d'un adolescent
        PersonProfile profile = new PersonProfile(
                PersonAge.fromYears(15),
                GrowthReferenceSex.MALE
        );

        // Verification de l'interpretation pediatrique
        String result = ImcInterpreter.interpret(22.0, profile);

        assertTrue(result.contains("interprétation pédiatrique non disponible"));
    }

    @Test
    public void interpretShouldRequestSexWhenNotSpecified() {

        // Creation d'un profil sans sexe renseigne
        PersonProfile profile = new PersonProfile(
                PersonAge.fromYears(12),
                GrowthReferenceSex.NOT_SPECIFIED
        );

        // Verification de l'interpretation
        String result = ImcInterpreter.interpret(20.0, profile);

        assertTrue(result.contains("Le sexe doit être renseigné"));
    }

    @Test
    public void interpretShouldUseAdultReferenceFromEighteenYears() {

        // Creation du profil d'un adulte
        PersonProfile profile = new PersonProfile(
                PersonAge.fromYears(18),
                GrowthReferenceSex.FEMALE
        );

        // Verification de l'interpretation adulte
        String result = ImcInterpreter.interpret(22.0, profile);

        assertTrue(result.contains("plage de référence adulte"));
        assertTrue(result.contains("ne constitue pas un diagnostic médical"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void interpretShouldRejectInvalidImc() {

        // Verification d'un IMC invalide
        PersonProfile profile = new PersonProfile(
                PersonAge.fromYears(25),
                GrowthReferenceSex.MALE
        );

        ImcInterpreter.interpret(0, profile);
    }
}
