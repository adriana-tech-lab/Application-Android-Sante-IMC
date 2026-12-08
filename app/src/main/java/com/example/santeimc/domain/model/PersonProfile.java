package com.example.santeimc.domain.model;

public final class PersonProfile {

    private final PersonAge age;
    private final GrowthReferenceSex growthReferenceSex;

    public PersonProfile(
            PersonAge age,
            GrowthReferenceSex growthReferenceSex) {

        // Verification de l'age
        if (age == null) {
            throw new IllegalArgumentException(
                    "L'âge doit être renseigné."
            );
        }

        // Verification de la reference de croissance
        if (growthReferenceSex == null) {
            throw new IllegalArgumentException(
                    "La référence de croissance est invalide."
            );
        }

        this.age = age;
        this.growthReferenceSex = growthReferenceSex;
    }

    // Recuperation de l'age
    public PersonAge getAge() {
        return age;
    }

    // Recuperation de la reference de croissance
    public GrowthReferenceSex getGrowthReferenceSex() {
        return growthReferenceSex;
    }
}
