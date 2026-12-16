package com.example.santeimc.core.formatting;

/** Remplit un masque décimal (000,00 ou 0,00) par la droite, chiffre après chiffre. */
public final class MasqueDecimal {

    private static final int DECIMALES = 2;

    private MasqueDecimal() {
    }

    public static String formater(String saisie, int nombreChiffres) {
        String chiffres = saisie.replaceAll("[^0-9]", "").replaceFirst("^0+", "");

        // Les chiffres en trop sont ignorés
        if (chiffres.length() > nombreChiffres) {
            chiffres = chiffres.substring(0, nombreChiffres);
        }

        StringBuilder complet = new StringBuilder(chiffres);
        while (complet.length() < nombreChiffres) {
            complet.insert(0, '0');
        }

        complet.insert(nombreChiffres - DECIMALES, ',');
        return complet.toString();
    }
}
