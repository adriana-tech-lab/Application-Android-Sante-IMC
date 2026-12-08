package com.example.santeimc.domain.model;

import com.example.santeimc.domain.calculation.ImcCalculator;
import com.example.santeimc.domain.interpretation.ImcInterpreter;

public final class ImcResultFactory {

    private ImcResultFactory() {
    }

    public static ImcResult create(
            double weightKg,
            double heightCm,
            PersonProfile profile) {

        // Verification du profil
        if (profile == null) {
            throw new IllegalArgumentException(
                    "Le profil de la personne doit être renseigné."
            );
        }

        // Calcul de l'IMC exact
        double imc = ImcCalculator.calculate(weightKg, heightCm);

        // Arrondi de l'IMC pour son affichage
        double displayedImc = ImcCalculator.roundForDisplay(imc);

        // Interpretation de l'IMC selon le profil
        String interpretation = ImcInterpreter.interpret(imc, profile);

        // Creation du resultat complet
        return new ImcResult(
                weightKg,
                heightCm,
                profile,
                imc,
                displayedImc,
                interpretation
        );
    }
}
