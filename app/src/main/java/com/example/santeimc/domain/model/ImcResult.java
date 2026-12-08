package com.example.santeimc.domain.model;

public class ImcResult {

    private final double weightKg;
    private final double heightCm;
    private final PersonProfile profile;
    private final double imc;
    private final double displayedImc;
    private final String interpretation;

    public ImcResult(
            double weightKg,
            double heightCm,
            PersonProfile profile,
            double imc,
            double displayedImc,
            String interpretation) {

        this.weightKg = weightKg;
        this.heightCm = heightCm;
        this.profile = profile;
        this.imc = imc;
        this.displayedImc = displayedImc;
        this.interpretation = interpretation;
    }

    // Recuperation du poids
    public double getWeightKg() {
        return weightKg;
    }

    // Recuperation de la taille
    public double getHeightCm() {
        return heightCm;
    }

    // Recuperation du profil
    public PersonProfile getProfile() {
        return profile;
    }

    // Recuperation de l'age
    public PersonAge getAge() {
        return profile.getAge();
    }

    // Recuperation de l'IMC exact
    public double getImc() {
        return imc;
    }

    // Recuperation de l'IMC arrondi
    public double getDisplayedImc() {
        return displayedImc;
    }

    // Recuperation de l'interpretation
    public String getInterpretation() {
        return interpretation;
    }
}