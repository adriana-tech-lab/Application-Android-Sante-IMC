package com.example.santeimc.domain.conseils;

/** Indique quand orienter la personne vers un médecin. */
public final class AlerteMedicale {

    private static final int AGE_ADULTE_MOIS = 216;

    private AlerteMedicale() {
    }

    /** Renvoie le message à afficher, ou une chaîne vide s'il n'y en a pas. */
    public static String message(double imc, int ageEnMois) {
        if (ageEnMois < AGE_ADULTE_MOIS) {
            return "Pour un enfant ou un adolescent, faites vérifier "
                    + "la croissance par un médecin.";
        }
        if (imc < 16 || imc >= 35) {
            return "⚠ Consultez un médecin rapidement.";
        }
        if (imc < 18.5 || imc >= 30) {
            return "Il est conseillé de consulter un médecin.";
        }
        return "";
    }
}
