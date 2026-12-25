package com.example.santeimc.domain.conseils;

/** Un conseil nutritif et un conseil sportif différents selon le jour et l'âge (moins de 18 ans). */
public final class ConseilsDuJour {

    private static final String[][] NOURRISSON = {
            {"Suivez l'avis du médecin pour l'allaitement et la diversification.",
                    "Laissez-le bouger librement sur un tapis, sous surveillance."},
            {"N'imposez aucun régime à un bébé.",
                    "Proposez des jeux d'éveil adaptés à son âge."}
    };

    private static final String[][] ENFANT = {
            {"Ajoutez un fruit au goûter.", "Une heure de jeux actifs : ballon, corde, vélo."},
            {"Remplacez les boissons sucrées par de l'eau.", "Marchez ou dansez en famille."},
            {"Proposez un légume à chaque repas principal.", "Limitez le temps passé assis."}
    };

    private ConseilsDuJour() {
    }

    public static String pour(int ageEnMois, int jourDeLAnnee) {
        String[][] liste = ageEnMois < 24 ? NOURRISSON : ENFANT;
        String[] conseil = liste[jourDeLAnnee % liste.length];
        return "NUTRITION\n" + conseil[0] + "\n\nACTIVITÉ\n" + conseil[1];
    }
}

