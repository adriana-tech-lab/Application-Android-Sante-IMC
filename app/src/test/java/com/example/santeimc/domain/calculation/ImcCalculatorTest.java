package com.example.santeimc.domain.calculation;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class ImcCalculatorTest {

    @Test
    public void calculateShouldReturnCorrectImc() {

        // Definition des donnees de test
        double weightKg = 70.0;
        double heightCm = 175.0;

        // Execution du calcul
        double result = ImcCalculator.calculate(weightKg, heightCm);

        // Verification du resultat
        assertEquals(22.857142857, result, 0.000001);
    }

    @Test
    public void roundForDisplayShouldReturnOneDecimal() {

        // Definition de la valeur a arrondir
        double imc = 22.857142857;

        // Execution de l'arrondi
        double result = ImcCalculator.roundForDisplay(imc);

        // Verification du resultat
        assertEquals(22.9, result, 0.000001);
    }
}
