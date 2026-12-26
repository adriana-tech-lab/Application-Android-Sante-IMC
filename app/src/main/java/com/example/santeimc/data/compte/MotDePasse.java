package com.example.santeimc.data.compte;

/** Règles d'un mot de passe acceptable. */
public final class MotDePasse {

    public static final int LONGUEUR_MIN = 6;

    private MotDePasse() {
    }

    /** Ce qui manque au mot de passe, ou null s'il respecte toutes les règles. */
    public static String erreur(String motDePasse) {
        StringBuilder manque = new StringBuilder();
        if (motDePasse.length() < LONGUEUR_MIN) {
            manque.append(", ").append(LONGUEUR_MIN).append(" caractères");
        }
        if (!motDePasse.matches("(?s).*\\p{Lu}.*")) {
            manque.append(", une majuscule");
        }
        if (!motDePasse.matches("(?s).*\\p{Ll}.*")) {
            manque.append(", une minuscule");
        }
        if (!motDePasse.matches("(?s).*[0-9].*")) {
            manque.append(", un chiffre");
        }
        if (!motDePasse.matches("(?s).*[^\\p{L}0-9\\s].*")) {
            manque.append(", un caractère spécial");
        }
        return manque.length() == 0 ? null : "Il manque : " + manque.substring(2) + ".";
    }
}
