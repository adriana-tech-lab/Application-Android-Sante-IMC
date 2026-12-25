package com.example.santeimc.core.validation;

import java.util.Locale;

/** Contrôle un nombre pendant la frappe (« 70 », « 70,5 » ou « 70.5 »). */
public final class SaisieNaturelle {

    private static final String FORMAT = "[0-9]{1,3}([,.][0-9]{0,2})?";
    private static final String INCORRECT = " incorrect, veuillez ressaisir s'il vous plaît.";

    private SaisieNaturelle() {
    }

    /** Complète la saisie au format attendu par le validateur : « 70,5 » devient « 070,50 ». */
    private static String completer(String saisie, String format) {
        String texte = saisie.trim();
        if (!texte.matches(FORMAT)) {
            return texte;
        }
        double valeur = Double.parseDouble(texte.replace(',', '.'));
        return String.format(Locale.FRANCE, format, valeur);
    }

    /** Message d'erreur, ou null. Pendant la frappe, une valeur encore trop petite est tolérée. */
    public static String erreurPoids(String saisie, boolean terminee) {
        if (saisie.trim().isEmpty()) {
            return terminee ? "Veuillez saisir votre poids." : null;
        }
        if (!saisie.trim().matches(FORMAT)) {
            return "Poids" + INCORRECT + " Exemple : 65,5";
        }
        String complet = completer(saisie, "%06.2f");
        boolean tropPetit = ImcInputValidator.parseDecimal(complet) < 0.1;
        return tropPetit && !terminee ? null : ImcInputValidator.validateWeight(complet);
    }

    public static String erreurTaille(String saisie, boolean terminee) {
        if (saisie.trim().isEmpty()) {
            return terminee ? "Veuillez saisir votre taille." : null;
        }
        if (!saisie.trim().matches(FORMAT)) {
            return "Taille" + INCORRECT + " Exemple : 1,73";
        }
        double valeur = Double.parseDouble(saisie.trim().replace(',', '.'));
        if (valeur > 3) {
            return "Taille" + INCORRECT + " Elle se saisit en mètres, par exemple 1,73.";
        }
        if (valeur < 0.3) {
            return terminee ? "Taille" + INCORRECT + " Minimum : 0,30 m." : null;
        }
        return null;
    }
}
