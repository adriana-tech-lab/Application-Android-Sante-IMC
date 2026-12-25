package com.example.santeimc.domain.conseils;

/** Conseils nutrition et activité d'un adulte, selon la catégorie OMS de son IMC. */
public final class ConseilsParCategorie {

    public enum Categorie { INSUFFISANT, NORMAL, SURPOIDS, OBESITE }

    private static final int AGE_SENIOR_MOIS = 65 * 12;

    private ConseilsParCategorie() {
    }

    public static Categorie categorie(double imc) {
        if (imc < 18.5) {
            return Categorie.INSUFFISANT;
        }
        if (imc < 25) {
            return Categorie.NORMAL;
        }
        return imc < 30 ? Categorie.SURPOIDS : Categorie.OBESITE;
    }

    /** Liste des couples {nutrition, activité} de la catégorie. */
    private static String[][] liste(Categorie categorie) {
        switch (categorie) {
            case INSUFFISANT:
                return new String[][]{
                        {"Ajoutez une collation nourrissante : arachides, yaourt, fruit.",
                                "Renforcez vos muscles deux fois par semaine, en douceur."},
                        {"Ne sautez pas de repas : visez trois repas et des collations.",
                                "Essayez des exercices avec le poids du corps : squats, pompes au mur."},
                        {"Associez féculents et protéines : riz et haricots, œufs, poisson.",
                                "Marchez à votre rythme, sans efforts épuisants."}};
            case NORMAL:
                return new String[][]{
                        {"Gardez des repas variés avec des légumes chaque jour.",
                                "Bougez 150 à 300 minutes par semaine à intensité modérée."},
                        {"Préférez l'eau aux boissons sucrées.",
                                "Ajoutez du renforcement musculaire deux jours par semaine."},
                        {"Mangez des fruits entiers plutôt que des jus.",
                                "Variez les plaisirs : vélo, danse, football, natation."}};
            case SURPOIDS:
                return new String[][]{
                        {"Remplissez la moitié de l'assiette avec des légumes.",
                                "Marchez vite 30 minutes, cinq jours par semaine."},
                        {"Remplacez les boissons sucrées par de l'eau.",
                                "Essayez le vélo ou la danse, puis augmentez la durée peu à peu."},
                        {"Limitez les fritures : préférez la cuisson à l'eau, à la vapeur ou grillée.",
                                "Renforcez vos muscles deux jours par semaine."}};
            default:
                return new String[][]{
                        {"Changez une habitude à la fois, par exemple les boissons sucrées.",
                                "Commencez par 10 minutes de marche, puis allongez progressivement."},
                        {"Ajoutez des légumes et des haricots pour être rassasié plus longtemps.",
                                "Choisissez des activités douces pour les articulations : natation, vélo."},
                        {"Évitez les régimes extrêmes : faites-vous accompagner par un soignant.",
                                "Coupez les longues périodes assises par quelques pas."}};
        }
    }

    public static String duJour(double imc, int ageEnMois, int jourDeLAnnee) {
        String[][] liste = liste(categorie(imc));
        String[] conseil = liste[jourDeLAnnee % liste.length];
        return "NUTRITION\n" + conseil[0] + "\n\nACTIVITÉ\n" + conseil[1] + finDeConseil(imc, ageEnMois);
    }

    public static String complets(double imc, int ageEnMois) {
        StringBuilder nutrition = new StringBuilder("CONSEILS ET RECOMMANDATIONS\n\nALIMENTATION\n");
        StringBuilder activite = new StringBuilder("\nACTIVITÉ PHYSIQUE\n");
        for (String[] conseil : liste(categorie(imc))) {
            nutrition.append("• ").append(conseil[0]).append('\n');
            activite.append("• ").append(conseil[1]).append('\n');
        }
        return nutrition.toString() + activite.toString().trim() + finDeConseil(imc, ageEnMois);
    }

    private static String finDeConseil(double imc, int ageEnMois) {
        String fin = "";
        if (ageEnMois >= AGE_SENIOR_MOIS) {
            fin += "\n\nAprès 65 ans, ajoutez des exercices d'équilibre.";
        }
        if (categorie(imc) == Categorie.INSUFFISANT || categorie(imc) == Categorie.OBESITE) {
            fin += "\n\nConsultez un médecin avant de changer fortement vos habitudes.";
        }
        return fin;
    }
}
