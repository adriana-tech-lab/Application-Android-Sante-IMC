package com.example.santeimc.domain.historique;

import com.example.santeimc.data.historique.MesureImc;

import java.util.List;

/** Statistiques d'une liste de mesures. Aucune dépendance Android : testable sur le PC. */
public final class HistoriqueStatistiques {

    public enum Tendance { HAUSSE, BAISSE, STABLE, INDETERMINEE }

    /** Variation d'IMC (en points) en dessous de laquelle l'évolution est jugée stable. */
    public static final double SEUIL_STABLE = 0.2;

    public final int nombre;
    public final double imcMoyen;
    public final double imcMin;
    public final double imcMax;
    public final double poidsMoyenKg;
    /** IMC de la mesure la plus récente moins celui de la plus ancienne (0 s'il y a moins de 2 mesures). */
    public final double variationImc;
    public final Tendance tendance;

    private HistoriqueStatistiques(int nombre, double imcMoyen, double imcMin, double imcMax,
                                   double poidsMoyenKg, double variationImc, Tendance tendance) {
        this.nombre = nombre;
        this.imcMoyen = imcMoyen;
        this.imcMin = imcMin;
        this.imcMax = imcMax;
        this.poidsMoyenKg = poidsMoyenKg;
        this.variationImc = variationImc;
        this.tendance = tendance;
    }

    public boolean estVide() {
        return nombre == 0;
    }

    /** L'ordre de la liste n'a pas d'importance : la chronologie est lue dans la date des mesures. */
    public static HistoriqueStatistiques calculer(List<MesureImc> mesures) {
        if (mesures == null || mesures.isEmpty()) {
            return new HistoriqueStatistiques(0, 0, 0, 0, 0, 0, Tendance.INDETERMINEE);
        }

        double sommeImc = 0;
        double sommePoids = 0;
        double min = Double.POSITIVE_INFINITY;
        double max = Double.NEGATIVE_INFINITY;
        MesureImc premiere = mesures.get(0);
        MesureImc derniere = mesures.get(0);

        for (MesureImc mesure : mesures) {
            sommeImc += mesure.imc;
            sommePoids += mesure.poidsKg;
            min = Math.min(min, mesure.imc);
            max = Math.max(max, mesure.imc);
            if (mesure.date < premiere.date) {
                premiere = mesure;
            }
            if (mesure.date > derniere.date) {
                derniere = mesure;
            }
        }

        int n = mesures.size();
        double moyenneImc = sommeImc / n;
        double moyennePoids = sommePoids / n;
        if (n < 2) {
            return new HistoriqueStatistiques(n, moyenneImc, min, max, moyennePoids, 0,
                    Tendance.INDETERMINEE);
        }

        double variation = derniere.imc - premiere.imc;
        Tendance tendance;
        if (variation > SEUIL_STABLE) {
            tendance = Tendance.HAUSSE;
        } else if (variation < -SEUIL_STABLE) {
            tendance = Tendance.BAISSE;
        } else {
            tendance = Tendance.STABLE;
        }
        return new HistoriqueStatistiques(n, moyenneImc, min, max, moyennePoids,
                variation, tendance);
    }
}
