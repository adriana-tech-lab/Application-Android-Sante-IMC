package com.example.santeimc.core.validation;

import org.junit.Test;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

public class ImcInputValidatorTest {

    @Test
    public void validateWeightShouldAcceptValidWeight() {

        // Verification des poids valides
        assertNull(ImcInputValidator.validateWeight("70.5"));
        assertNull(ImcInputValidator.validateWeight("70,5"));
        assertNull(ImcInputValidator.validateWeight("0.1"));
        assertNull(ImcInputValidator.validateWeight("1000"));
    }

    @Test
    public void validateWeightShouldRejectInvalidWeight() {

        // Verification des poids invalides
        assertNotNull(ImcInputValidator.validateWeight(""));
        assertNotNull(ImcInputValidator.validateWeight("0"));
        assertNotNull(ImcInputValidator.validateWeight("-5"));
        assertNotNull(ImcInputValidator.validateWeight("1001"));
        assertNotNull(ImcInputValidator.validateWeight("abc"));
    }

    @Test
    public void validateHeightShouldAcceptValidHeight() {

        // Verification des tailles valides
        assertNull(ImcInputValidator.validateHeight("175.5"));
        assertNull(ImcInputValidator.validateHeight("175,5"));
        assertNull(ImcInputValidator.validateHeight("30"));
        assertNull(ImcInputValidator.validateHeight("300"));
    }

    @Test
    public void validateHeightShouldRejectInvalidHeight() {

        // Verification des tailles invalides
        assertNotNull(ImcInputValidator.validateHeight(""));
        assertNotNull(ImcInputValidator.validateHeight("0"));
        assertNotNull(ImcInputValidator.validateHeight("-10"));
        assertNotNull(ImcInputValidator.validateHeight("301"));
        assertNotNull(ImcInputValidator.validateHeight("abc"));
    }

    @Test
    public void parseDecimalShouldAcceptCommaAndDot() {

        // Verification des separateurs decimaux
        assertNull(ImcInputValidator.validateWeight("70,5"));
        assertNull(ImcInputValidator.validateWeight("70.5"));
    }

    @Test
    public void parseDecimalShouldRejectInvalidValues() {

        // Verification des valeurs non numeriques
        assertNull(ImcInputValidator.parseDecimal(""));
        assertNull(ImcInputValidator.parseDecimal("abc"));
        assertNull(ImcInputValidator.parseDecimal("NaN"));
        assertNull(ImcInputValidator.parseDecimal("Infinity"));
    }
}
