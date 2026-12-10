package com.example.santeimc.core.validation;

import com.example.santeimc.core.constants.AppConstants;

public final class ImcInputValidator {

    private ImcInputValidator() {
    }

    public static String validateWeight(String input) {
        if (input == null || !input.trim().matches("[0-9]{3},[0-9]{2}")) {
            return "Saisissez le poids au format 000,00 (ex. : 65,50 kg).";
        }

        Double weight = parseDecimal(input);
        if (weight == null || weight < AppConstants.MIN_WEIGHT_KG) {
            return "Le poids minimum autorisé est de 0,10 kg.";
        }
        if (weight > 999.99) {
            return "Le poids maximum autorisé est de 999,99 kg.";
        }
        return null;
    }

    public static String validateHeight(String input) {
        if (input == null || !input.trim().matches("[0-9],[0-9]{2}")) {
            return "Saisissez la taille au format 0,00 (ex. : 1,73 m).";
        }

        Double height = parseDecimal(input);
        if (height == null || height < 0.30) {
            return "La taille minimale autorisée est de 0,30 m.";
        }
        if (height > 3.00) {
            return "La taille maximale autorisée est de 3,00 m.";
        }
        return null;
    }

    public static Double parseDecimal(String input) {
        if (input == null || input.trim().isEmpty()) {
            return null;
        }

        try {
            double value = Double.parseDouble(input.trim().replace(',', '.'));
            return Double.isFinite(value) ? value : null;
        } catch (NumberFormatException exception) {
            return null;
        }
    }
}
