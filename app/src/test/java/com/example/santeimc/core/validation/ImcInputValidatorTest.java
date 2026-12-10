package com.example.santeimc.core.validation;

import org.junit.Test;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

public class ImcInputValidatorTest {

    @Test
    public void validateWeightShouldAcceptValidWeight() {
        assertNull(ImcInputValidator.validateWeight("070,50"));
        assertNull(ImcInputValidator.validateWeight("000,10"));
        assertNull(ImcInputValidator.validateWeight("999,99"));
    }

    @Test
    public void validateWeightShouldRejectInvalidWeight() {
        assertNotNull(ImcInputValidator.validateWeight(""));
        assertNotNull(ImcInputValidator.validateWeight("70.50"));
        assertNotNull(ImcInputValidator.validateWeight("70,5"));
        assertNotNull(ImcInputValidator.validateWeight("0,00"));
        assertNotNull(ImcInputValidator.validateWeight("-5,00"));
        assertNotNull(ImcInputValidator.validateWeight("1000,00"));
        assertNotNull(ImcInputValidator.validateWeight("abc"));
    }

    @Test
    public void validateHeightShouldAcceptValidHeight() {
        assertNull(ImcInputValidator.validateHeight("1,73"));
        assertNull(ImcInputValidator.validateHeight("0,30"));
        assertNull(ImcInputValidator.validateHeight("0,40"));
        assertNull(ImcInputValidator.validateHeight("3,00"));
    }

    @Test
    public void validateHeightShouldRejectInvalidHeight() {
        assertNotNull(ImcInputValidator.validateHeight(""));
        assertNotNull(ImcInputValidator.validateHeight("1.73"));
        assertNotNull(ImcInputValidator.validateHeight("1,7"));
        assertNotNull(ImcInputValidator.validateHeight("0,29"));
        assertNotNull(ImcInputValidator.validateHeight("3,01"));
        assertNotNull(ImcInputValidator.validateHeight("4,00"));
        assertNotNull(ImcInputValidator.validateHeight("abc"));
    }

    @Test
    public void parseDecimalShouldAcceptCommaAndDot() {
        assertNull(ImcInputValidator.validateWeight("070,50"));
        assertNotNull(ImcInputValidator.parseDecimal("70,50"));
        assertNotNull(ImcInputValidator.parseDecimal("70.50"));
    }

    @Test
    public void parseDecimalShouldRejectInvalidValues() {
        assertNull(ImcInputValidator.parseDecimal(""));
        assertNull(ImcInputValidator.parseDecimal("abc"));
        assertNull(ImcInputValidator.parseDecimal("NaN"));
        assertNull(ImcInputValidator.parseDecimal("Infinity"));
    }
}
