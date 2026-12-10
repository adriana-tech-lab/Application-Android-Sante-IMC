package com.example.santeimc.domain.model;

public final class PersonAge {

    private static final int MONTHS_PER_YEAR = 12;
    private static final int MAX_AGE_YEARS = 200;

    private final int totalMonths;

    public PersonAge(int totalMonths) {

        // Verification de l'age
        if (totalMonths < 0 || totalMonths > MAX_AGE_YEARS * MONTHS_PER_YEAR) {
            throw new IllegalArgumentException(
                    "L'âge doit être compris entre 0 et 200 ans."
            );
        }

        this.totalMonths = totalMonths;
    }

    // Creation d'un age en annees
    public static PersonAge fromYears(int years) {

        if (years < 0 || years > MAX_AGE_YEARS) {
            throw new IllegalArgumentException(
                    "L'âge doit être compris entre 0 et 200 ans."
            );
        }

        return new PersonAge(years * MONTHS_PER_YEAR);
    }

    // Creation d'un age en mois
    public static PersonAge fromMonths(int months) {
        return new PersonAge(months);
    }

    // Recuperation de l'age total en mois
    public int getTotalMonths() {
        return totalMonths;
    }

    // Recuperation des annees completes
    public int getCompletedYears() {
        return totalMonths / MONTHS_PER_YEAR;
    }
}