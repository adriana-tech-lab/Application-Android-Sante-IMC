package com.example.santeimc.domain.interpretation;

import com.example.santeimc.domain.model.PersonAge;
import com.example.santeimc.domain.model.PersonProfile;
import com.example.santeimc.domain.model.GrowthReferenceSex;

public final class ImcInterpreter {

    private ImcInterpreter() {
    }

    public static String interpret(double imc, PersonProfile profile) {

        if (!Double.isFinite(imc) || imc <= 0) {
            throw new IllegalArgumentException(
                    "La valeur de l'IMC est invalide."
            );
        }

        if (profile == null) {
            throw new IllegalArgumentException(
                    "Le profil de la personne doit être renseigné."
            );
        }

        int totalMonths = profile.getAge().getTotalMonths();

        if (totalMonths < 24) {
            return "INTERPRÉTATION NON DISPONIBLE\n\n"
                    + "L'IMC a été calculé, mais aucune catégorie "
                    + "ne peut être attribuée à cet âge.\n\n"
                    + "L'évaluation nécessite des courbes de croissance "
                    + "adaptées et l'avis d'un professionnel de santé.\n\n"
                    + getRecommendations(totalMonths);
        }

        if (totalMonths < 216) {

            if (profile.getGrowthReferenceSex()
                    == GrowthReferenceSex.NOT_SPECIFIED) {

                return "interprétation pédiatrique non disponible\n\n"
                        + "L'IMC a bien été calculé, mais sa catégorie "
                        + "ne peut pas encore être déterminée.\n\n"
                        + "Le sexe doit être renseigné pour sélectionner "
                        + "une référence de croissance appropriée.\n\n"
                        + "Une interprétation fiable nécessite des courbes "
                        + "validées adaptées à l'âge et au sexe.\n\n"
                        + getRecommendations(totalMonths);
            }

            return "interprétation pédiatrique non disponible\n\n"
                    + "L'IMC a bien été calculé, mais aucune catégorie "
                    + "ne peut être attribuée de manière fiable.\n\n"
                    + "Les seuils adultes ne doivent pas être utilisés "
                    + "pour les enfants et les adolescents.\n"
                    + "Une interprétation fiable nécessite des courbes "
                    + "de croissance adaptées à l'âge et au sexe.\n\n"
                    + getRecommendations(totalMonths);
        }

        String category;
        String explanation;

        if (imc < 18.5) {
            category = "CATÉGORIE : IMC INFÉRIEUR À LA RÉFÉRENCE ADULTE";
            explanation = "Seuil : inférieur à 18,5 kg/m².\n\n"
                    + "Cette valeur se situe sous la plage de référence "
                    + "utilisée pour les adultes. Elle ne permet pas, "
                    + "à elle seule, de déterminer l'état de santé "
                    + "d'une personne.";

        } else if (imc < 25) {
            category = "CATÉGORIE : IMC dans la plage de référence adulte";
            explanation = "Seuil : de 18,5 à moins de 25 kg/m².\n\n"
                    + "Cette valeur se situe dans la plage de référence "
                    + "habituellement utilisée pour les adultes. "
                    + "Cela ne constitue toutefois pas une garantie "
                    + "sur l'état de santé général.";

        } else if (imc < 30) {
            category = "CATÉGORIE : SURPOIDS (CLASSIFICATION ADULTE)";
            explanation = "Seuil : de 25 à moins de 30 kg/m².\n\n"
                    + "Cette valeur se situe au-dessus de la plage "
                    + "de référence adulte. Cette classification est "
                    + "un indicateur de dépistage et doit être "
                    + "interprétée dans son contexte.";

        } else if (imc < 35) {
            category = "CATÉGORIE : OBÉSITÉ DE CLASSE 1";
            explanation = "Seuil : de 30 à moins de 35 kg/m².\n\n"
                    + "Selon la classification adulte, cette valeur "
                    + "correspond à la classe 1. L'IMC seul ne permet "
                    + "pas de poser un diagnostic médical.";

        } else if (imc < 40) {
            category = "CATÉGORIE : OBÉSITÉ DE CLASSE 2";
            explanation = "Seuil : de 35 à moins de 40 kg/m².\n\n"
                    + "Selon la classification adulte, cette valeur "
                    + "correspond à la classe 2. Une évaluation "
                    + "médicale tient compte d'autres éléments "
                    + "que l'IMC.";

        } else {
            category = "CATÉGORIE : OBÉSITÉ DE CLASSE 3";
            explanation = "Seuil : 40 kg/m² ou plus.\n\n"
                    + "Selon la classification adulte, cette valeur "
                    + "correspond à la classe 3. L'IMC seul ne permet "
                    + "pas de poser un diagnostic médical.";
        }

        return category + "\n\n"
                + explanation + "\n\n"
                + getRecommendations(totalMonths)
                + "\n\nÀ RETENIR\n"
                + "L'IMC est un indicateur de dépistage. Il ne constitue "
                + "pas un diagnostic médical. En cas de question ou "
                + "d'inquiétude, demandez conseil à un professionnel "
                + "de santé.";
    }

    private static String getRecommendations(int totalMonths) {

        if (totalMonths < 24) {
            return "CONSEILS ET RECOMMANDATIONS\n\n"
                    + "• Respecter les besoins alimentaires du jeune "
                    + "enfant en fonction de son âge.\n"
                    + "• Suivre les recommandations du professionnel "
                    + "de santé concernant l'allaitement et "
                    + "la diversification alimentaire.\n"
                    + "• Favoriser les moments d'éveil et les mouvements "
                    + "libres adaptés à son développement.\n"
                    + "• Respecter son rythme de sommeil.\n"
                    + "• Faire suivre régulièrement sa croissance "
                    + "par un professionnel de santé.";
        }

        if (totalMonths < 216) {
            return "CONSEILS ET RECOMMANDATIONS\n\n"
                    + "ALIMENTATION\n"
                    + "• Proposer des repas variés et équilibrés.\n"
                    + "• Intégrer des fruits, des légumes, des céréales "
                    + "et des sources de protéines.\n"
                    + "• Encourager une hydratation régulière, "
                    + "notamment avec de l'eau.\n"
                    + "• Éviter les régimes restrictifs et les "
                    + "interdictions alimentaires injustifiées.\n\n"
                    + "ACTIVITÉS\n"
                    + "• Encourager les activités ludiques : marche, "
                    + "vélo, danse, jeux et sports appréciés.\n"
                    + "• Favoriser le mouvement au quotidien, "
                    + "sans imposer d'exercice excessif.\n\n"
                    + "HYGIÈNE DE VIE\n"
                    + "• Maintenir des horaires de sommeil réguliers.\n"
                    + "• Favoriser des habitudes positives en famille.\n"
                    + "• Demander conseil à un professionnel de santé "
                    + "pour un accompagnement adapté à la croissance.";
        }

        return "CONSEILS ET RECOMMANDATIONS\n\n"
                + "ALIMENTATION\n"
                + "• Privilégier une alimentation variée comprenant "
                + "des fruits, des légumes, des céréales et "
                + "des sources de protéines.\n"
                + "• Varier les aliments et les modes de préparation.\n"
                + "• Boire régulièrement de l'eau.\n"
                + "• Limiter la consommation habituelle de boissons "
                + "très sucrées et d'aliments très transformés.\n\n"
                + "ACTIVITÉS PHYSIQUES\n"
                + "• Choisir une activité appréciée : marche, vélo, "
                + "natation, danse ou autre activité adaptée.\n"
                + "• Reprendre progressivement si l'activité physique "
                + "est inhabituelle.\n"
                + "• Éviter les efforts excessifs et tenir compte "
                + "de ses capacités.\n\n"
                + "HYGIÈNE DE VIE\n"
                + "• Maintenir un sommeil régulier et suffisant.\n"
                + "• Prendre des repas dans de bonnes conditions.\n"
                + "• Éviter de se fier uniquement au chiffre de l'IMC "
                + "pour évaluer sa santé.\n\n"
                + "SUIVI\n"
                + "• Un professionnel de santé peut proposer "
                + "des recommandations adaptées à la situation "
                + "et aux besoins de chacun.";
    }
}