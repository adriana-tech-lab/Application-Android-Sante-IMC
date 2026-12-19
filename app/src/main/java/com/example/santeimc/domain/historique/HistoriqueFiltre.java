package com.example.santeimc.domain.historique;

import com.example.santeimc.data.historique.MesureImc;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/** Recherche, filtres et tri d'une liste de mesures. Aucune dépendance Android : testable sur le PC. */
public final class HistoriqueFiltre {

    public enum Tri { PLUS_RECENT, PLUS_ANCIEN, IMC_CROISSANT, IMC_DECROISSANT }

    private String texte = "";
    private Long dateMin;
    private Long dateMax;
    private Double imcMin;
    private Double imcMax;
    private Tri tri = Tri.PLUS_RECENT;

    /** Texte libre : date (ex. 19/12/2026), IMC (ex. 22,5), poids ou taille en mètres. */
    public HistoriqueFiltre texte(String valeur) {
        texte = normaliser(valeur);
        return this;
    }

    /** Bornes incluses, en millisecondes ; null = pas de borne. */
    public HistoriqueFiltre periode(Long debut, Long fin) {
        dateMin = debut;
        dateMax = fin;
        return this;
    }

    /** Bornes incluses ; null = pas de borne. */
    public HistoriqueFiltre plageImc(Double min, Double max) {
        imcMin = min;
        imcMax = max;
        return this;
    }

    public HistoriqueFiltre tri(Tri valeur) {
        tri = valeur == null ? Tri.PLUS_RECENT : valeur;
        return this;
    }

    /** Vrai si aucun critère de recherche ou de filtre n'est actif (le tri n'est pas un filtre). */
    public boolean estVide() {
        return texte.isEmpty() && dateMin == null && dateMax == null
                && imcMin == null && imcMax == null;
    }

    public List<MesureImc> appliquer(List<MesureImc> mesures) {
        List<MesureImc> resultat = new ArrayList<>();
        if (mesures == null) {
            return resultat;
        }
        for (MesureImc mesure : mesures) {
            if (correspond(mesure)) {
                resultat.add(mesure);
            }
        }
        Collections.sort(resultat, comparateur());
        return resultat;
    }

    /** Premier instant du jour qui contient {@code millis} (pour une borne de début). */
    public static long debutDeJournee(long millis) {
        Calendar jour = Calendar.getInstance();
        jour.setTimeInMillis(millis);
        jour.set(Calendar.HOUR_OF_DAY, 0);
        jour.set(Calendar.MINUTE, 0);
        jour.set(Calendar.SECOND, 0);
        jour.set(Calendar.MILLISECOND, 0);
        return jour.getTimeInMillis();
    }

    /** Dernier instant du jour qui contient {@code millis} (pour une borne de fin). */
    public static long finDeJournee(long millis) {
        Calendar jour = Calendar.getInstance();
        jour.setTimeInMillis(millis);
        jour.set(Calendar.HOUR_OF_DAY, 23);
        jour.set(Calendar.MINUTE, 59);
        jour.set(Calendar.SECOND, 59);
        jour.set(Calendar.MILLISECOND, 999);
        return jour.getTimeInMillis();
    }

    private boolean correspond(MesureImc mesure) {
        if (dateMin != null && mesure.date < dateMin) {
            return false;
        }
        if (dateMax != null && mesure.date > dateMax) {
            return false;
        }
        if (imcMin != null && mesure.imc < imcMin) {
            return false;
        }
        if (imcMax != null && mesure.imc > imcMax) {
            return false;
        }
        return texte.isEmpty() || texteRecherche(mesure).contains(texte);
    }

    private Comparator<MesureImc> comparateur() {
        switch (tri) {
            case PLUS_ANCIEN:
                return (a, b) -> Long.compare(a.date, b.date);
            case IMC_CROISSANT:
                return (a, b) -> Double.compare(a.imc, b.imc);
            case IMC_DECROISSANT:
                return (a, b) -> Double.compare(b.imc, a.imc);
            default:
                return (a, b) -> Long.compare(b.date, a.date);
        }
    }

    /** Même présentation que l'écran : date, IMC à 1 décimale, poids en kg, taille en m. */
    private static String texteRecherche(MesureImc mesure) {
        String date = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.FRANCE)
                .format(new Date(mesure.date));
        String valeurs = String.format(Locale.US, "%.1f %.2f %.2f",
                mesure.imc, mesure.poidsKg, mesure.tailleCm / 100.0);
        return (date + " " + valeurs).toLowerCase(Locale.ROOT);
    }

    private static String normaliser(String valeur) {
        return valeur == null ? "" : valeur.trim().toLowerCase(Locale.ROOT).replace(',', '.');
    }
}
