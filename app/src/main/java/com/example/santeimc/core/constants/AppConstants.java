package com.example.santeimc.core.constants;

public final class AppConstants {

    private AppConstants() {
    }

    // Limites autorisees pour le poids (kg)
    public static final double MIN_WEIGHT_KG = 0.1;
    public static final double MAX_WEIGHT_KG = 1000.0;

    // Limites autorisees pour la taille (cm)
    public static final double MIN_HEIGHT_CM = 30.0;
    public static final double MAX_HEIGHT_CM = 300.0;

    // Limites techniques pour l'age
    public static final int MIN_AGE_YEARS = 0;
    public static final int MAX_AGE_YEARS = 180;

    // Nombre de decimales pour l'affichage de l'IMC
    public static final int IMC_DECIMAL_PLACES = 1;

    // Unites de mesure
    public static final String UNIT_WEIGHT = "kg";
    public static final String UNIT_HEIGHT = "cm";
    public static final String UNIT_AGE_YEARS = "ans";
    public static final String UNIT_AGE_MONTHS = "mois";
}
