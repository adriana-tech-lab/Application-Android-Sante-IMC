package com.example.santeimc.domain.model;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class PersonAgeTest {

    @Test
    public void fromYearsShouldConvertYearsToMonths() {

        // Conversion de 18 ans en mois
        PersonAge age = PersonAge.fromYears(18);

        assertEquals(216, age.getTotalMonths());
    }

    @Test
    public void fromMonthsShouldKeepTotalMonths() {

        // Creation d'un age de 18 mois
        PersonAge age = PersonAge.fromMonths(18);

        assertEquals(18, age.getTotalMonths());
    }

    @Test
    public void getCompletedYearsShouldReturnFullYears() {

        // Recuperation des annees completes
        PersonAge age = PersonAge.fromMonths(29);

        assertEquals(2, age.getCompletedYears());
    }

    @Test(expected = IllegalArgumentException.class)
    public void fromYearsShouldRejectNegativeAge() {

        // Verification d'un age negatif
        PersonAge.fromYears(-1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void fromYearsShouldRejectAgeAboveLimit() {

        // Verification de la limite d'age
        PersonAge.fromYears(131);
    }
}
