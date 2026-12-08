package com.example.santeimc.domain.model;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

public class PersonProfileTest {

    @Test
    public void constructorShouldStoreAgeAndSex() {

        // Creation du profil
        PersonAge age = PersonAge.fromYears(18);
        PersonProfile profile = new PersonProfile(
                age,
                GrowthReferenceSex.FEMALE
        );

        // Verification des informations du profil
        assertEquals(216, profile.getAge().getTotalMonths());
        assertEquals(
                GrowthReferenceSex.FEMALE,
                profile.getGrowthReferenceSex()
        );
    }

    @Test
    public void constructorShouldAcceptUnspecifiedSex() {

        // Creation d'un profil sans reference de sexe
        PersonProfile profile = new PersonProfile(
                PersonAge.fromYears(25),
                GrowthReferenceSex.NOT_SPECIFIED
        );

        assertNotNull(profile);
        assertEquals(
                GrowthReferenceSex.NOT_SPECIFIED,
                profile.getGrowthReferenceSex()
        );
    }

    @Test(expected = IllegalArgumentException.class)
    public void constructorShouldRejectNullAge() {

        // Verification de l'age obligatoire
        new PersonProfile(null, GrowthReferenceSex.FEMALE);
    }

    @Test(expected = IllegalArgumentException.class)
    public void constructorShouldRejectNullSex() {

        // Verification de la reference de croissance
        new PersonProfile(
                PersonAge.fromYears(18),
                null
        );
    }
}