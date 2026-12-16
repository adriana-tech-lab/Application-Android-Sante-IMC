package com.example.santeimc.core.validation;

import com.example.santeimc.core.constants.AppConstants;

public final class PersonAgeValidator {

    private PersonAgeValidator() {
    }

    public static String validateYears(String input) {

        // Verification du champ obligatoire
        if (input == null || input.trim().isEmpty()) {
            return "Veuillez renseigner votre âge.";
        }

        // Conversion de la saisie en nombre entier
        Integer years = parseInteger(input);

        // Verification du format numerique
        if (years == null) {
            return "Veuillez saisir un âge entier valide.";
        }

        // Verification de l'age minimum
        if (years < AppConstants.MIN_AGE_YEARS) {
            return "L'âge ne peut pas être négatif.";
        }

        // Verification de l'age maximum
        if (years > AppConstants.MAX_AGE_YEARS) {
            return "Âge maximal autorisé : "
                    + AppConstants.MAX_AGE_YEARS + " ans.";
        }

        return null;
    }

    public static String validateMonths(String input) {

        // Verification du champ obligatoire
        if (input == null || input.trim().isEmpty()) {
            return "Veuillez renseigner l'âge en mois.";
        }

        // Conversion de la saisie en nombre entier
        Integer months = parseInteger(input);

        // Verification du format numerique
        if (months == null) {
            return "Veuillez saisir un nombre entier de mois.";
        }

        // Verification de l'age minimum
        if (months < 0) {
            return "L'âge ne peut pas être négatif.";
        }

        // Verification de l'age maximum en mois
        if (months >= 24) {
            return "Pour un âge de 24 mois ou plus, utilisez les années.";
        }

        return null;
    }

    private static Integer parseInteger(String input) {

        // Verification de la saisie
        if (input == null || input.trim().isEmpty()) {
            return null;
        }

        try {
            // Conversion en nombre entier
            return Integer.parseInt(input.trim());

        } catch (NumberFormatException exception) {
            return null;
        }
    }
}
