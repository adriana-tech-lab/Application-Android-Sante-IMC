package com.example.santeimc.core.validation;

import org.junit.Test;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

public class PersonAgeValidatorTest {

    @Test
    public void validateYearsShouldAcceptValidAge() {

        // Verification des ages valides
        assertNull(PersonAgeValidator.validateYears("0"));
        assertNull(PersonAgeValidator.validateYears("18"));
        assertNull(PersonAgeValidator.validateYears("130"));
        assertNull(PersonAgeValidator.validateYears("200"));
    }

    @Test
    public void validateYearsShouldRejectInvalidAge() {

        // Verification des ages invalides
        assertNotNull(PersonAgeValidator.validateYears(""));
        assertNotNull(PersonAgeValidator.validateYears("-1"));
        assertNotNull(PersonAgeValidator.validateYears("201"));
        assertNotNull(PersonAgeValidator.validateYears("abc"));
        assertNotNull(PersonAgeValidator.validateYears("18.5"));
    }

    @Test
    public void validateMonthsShouldAcceptValidAge() {

        // Verification des ages valides en mois
        assertNull(PersonAgeValidator.validateMonths("0"));
        assertNull(PersonAgeValidator.validateMonths("6"));
        assertNull(PersonAgeValidator.validateMonths("12"));
        assertNull(PersonAgeValidator.validateMonths("23"));
    }

    @Test
    public void validateMonthsShouldRejectInvalidAge() {

        // Verification des ages invalides en mois
        assertNotNull(PersonAgeValidator.validateMonths(""));
        assertNotNull(PersonAgeValidator.validateMonths("-1"));
        assertNotNull(PersonAgeValidator.validateMonths("24"));
        assertNotNull(PersonAgeValidator.validateMonths("abc"));
        assertNotNull(PersonAgeValidator.validateMonths("6.5"));
    }
}
