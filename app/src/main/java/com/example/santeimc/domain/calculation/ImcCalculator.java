package com.example.santeimc.domain.calculation;

import com.example.santeimc.core.constants.AppConstants;

public final class ImcCalculator {

    private ImcCalculator() {
    }

    public static double calculate(double weightKg, double heightCm) {

        // Verification du poids
        if (!Double.isFinite(weightKg) || weightKg <= 0) {
            throw new IllegalArgumentException(
                    "Le poids doit être un nombre positif valide."
            );
        }

        // Verification de la taille
        if (!Double.isFinite(heightCm) || heightCm <= 0) {
            throw new IllegalArgumentException(
                    "La taille doit être un nombre positif valide."
            );
        }

        // Conversion de la taille en metres
        double heightMeters = heightCm / 100.0;

        // Calcul de l'IMC
        return weightKg / (heightMeters * heightMeters);
    }

    public static double roundForDisplay(double imc) {

        // Verification de la valeur de l'IMC
        if (!Double.isFinite(imc)) {
            throw new IllegalArgumentException(
                    "La valeur de l'IMC est invalide."
            );
        }

        // Calcul du facteur d'arrondi
        double factor = Math.pow(
                10,
                AppConstants.IMC_DECIMAL_PLACES
        );

        // Arrondi de l'IMC pour son affichage
        return Math.round(imc * factor) / factor;
    }
}