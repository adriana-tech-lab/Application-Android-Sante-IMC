package com.example.santeimc.domain.interpretation;

import com.example.santeimc.domain.model.PersonAge;
import com.example.santeimc.domain.model.PersonProfile;
import com.example.santeimc.domain.model.GrowthReferenceSex;

public final class ImcInterpreter {

    private ImcInterpreter() {
    }

    public static String interpret(double imc, PersonProfile profile) {

        // Verification de l'IMC
        if (!Double.isFinite(imc) || imc <= 0) {
            throw new IllegalArgumentException(
                    "La valeur de l'IMC est invalide."
            );
        }

        // Verification du profil
        if (profile == null) {
            throw new IllegalArgumentException(
                    "Le profil de la personne doit être renseigné."
            );
        }

        PersonAge age = profile.getAge();
        int totalMonths = age.getTotalMonths();

        // Interpretation des enfants de moins de 2 ans
        if (totalMonths < 24) {
            return "IMC calculé : aucune catégorie ne peut être attribuée. "
                    + "L'évaluation nécessite les courbes de croissance "
                    + "et l'avis d'un professionnel de santé.";
        }

        // Verification du sexe pour la reference pediatrique
        if (totalMonths < 216) {

            if (profile.getGrowthReferenceSex()
                    == GrowthReferenceSex.NOT_SPECIFIED) {

                return "IMC calculé : interprétation pédiatrique indisponible. "
                        + "Le sexe doit être renseigné pour sélectionner "
                        + "une référence de croissance adaptée.";
            }

            return "IMC calculé : interprétation pédiatrique non disponible. "
                    + "Une référence validée adaptée à l'âge et au sexe "
                    + "est nécessaire.";
        }

        // Interpretation selon les seuils adultes
        String category;

        if (imc < 18.5) {
            category = "IMC inférieur au seuil de référence adulte.";
        } else if (imc < 25) {
            category = "IMC dans la plage de référence adulte.";
        } else if (imc < 30) {
            category = "IMC supérieur à la plage de référence adulte.";
        } else if (imc < 35) {
            category = "Obésité de classe 1 selon la classification adulte.";
        } else if (imc < 40) {
            category = "Obésité de classe 2 selon la classification adulte.";
        } else {
            category = "Obésité de classe 3 selon la classification adulte.";
        }

        // Ajout de la precaution medicale
        return category + " L'IMC est un indicateur de dépistage "
                + "et ne constitue pas un diagnostic médical.";
    }
}
