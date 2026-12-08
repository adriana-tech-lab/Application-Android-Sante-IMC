package com.example.santeimc.core.validation;

import com.example.santeimc.core.constants.AppConstants;

public final class ImcInputValidator {

    private ImcInputValidator() {
    }

    public static String validateWeight(String input) {

        // Verification du champ obligatoire
        if (input == null || input.trim().isEmpty()) {
            return "Ce champ est obligatoire. Veuillez saisir votre poids en kg.";
        }

        // Conversion de la saisie en nombre decimal
        Double weight = parseDecimal(input);

        // Verification du format numerique
        if (weight == null) {
            return "Veuillez saisir un nombre valide pour votre poids (ex. : 70,5).";
        }

        // Verification du poids minimum
        if (weight < AppConstants.MIN_WEIGHT_KG) {
            return "Veuillez saisir un poids compris entre 0,1 et 1 000 kg.";
        }

        // Verification du poids maximum
        if (weight > AppConstants.MAX_WEIGHT_KG) {
            return "La valeur saisie dépasse la limite autorisée de 1 000 kg.";
        }

        return null;
    }

    public static String validateHeight(String input) {

        // Verification du champ obligatoire
        if (input == null || input.trim().isEmpty()) {
            return "Ce champ est obligatoire. Veuillez renseigner votre taille en cm.";
        }

        // Conversion de la saisie en nombre decimal
        Double height = parseDecimal(input);

        // Verification du format numerique
        if (height == null) {
            return "Veuillez saisir une taille numérique valide (ex. : 175,5).";
        }

        // Verification de la taille minimum
        if (height < AppConstants.MIN_HEIGHT_CM) {
            return "Veuillez saisir une taille comprise entre 30 et 300 cm.";
        }

        // Verification de la taille maximum
        if (height > AppConstants.MAX_HEIGHT_CM) {
            return "La valeur saisie dépasse la limite autorisée de 300 cm.";
        }

        return null;
    }

    public static Double parseDecimal(String input) {

        // Verification de la saisie
        if (input == null || input.trim().isEmpty()) {
            return null;
        }

        try {
            // Normalisation du separateur decimal
            String normalized = input.trim().replace(',', '.');

            // Conversion en nombre decimal
            double value = Double.parseDouble(normalized);

            // Verification de la validite numerique
            if (!Double.isFinite(value)) {
                return null;
            }

            return value;

        } catch (NumberFormatException exception) {
            return null;
        }
    }
}