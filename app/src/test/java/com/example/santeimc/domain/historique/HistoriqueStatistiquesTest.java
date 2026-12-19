package com.example.santeimc.domain.historique;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.example.santeimc.data.historique.MesureImc;
import com.example.santeimc.domain.historique.HistoriqueStatistiques.Tendance;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class HistoriqueStatistiquesTest {

    private static final double DELTA = 1e-9;

    private static MesureImc mesure(long jour, double poids, double imc) {
        return MesureImc.creer(jour * 86_400_000L, poids, 175, imc, 360);
    }

    @Test
    public void listeVide_estVideEtIndeterminee() {
        HistoriqueStatistiques stats = HistoriqueStatistiques.calculer(new ArrayList<>());
        assertTrue(stats.estVide());
        assertEquals(0, stats.nombre);
        assertEquals(Tendance.INDETERMINEE, stats.tendance);
    }

    @Test
    public void listeNulle_estVide() {
        assertTrue(HistoriqueStatistiques.calculer(null).estVide());
    }

    @Test
    public void uneSeuleMesure_moyenneEgaleALaMesureEtTendanceIndeterminee() {
        HistoriqueStatistiques stats = HistoriqueStatistiques.calculer(
                Arrays.asList(mesure(1, 70, 22.9)));
        assertFalse(stats.estVide());
        assertEquals(1, stats.nombre);
        assertEquals(22.9, stats.imcMoyen, DELTA);
        assertEquals(22.9, stats.imcMin, DELTA);
        assertEquals(22.9, stats.imcMax, DELTA);
        assertEquals(70.0, stats.poidsMoyenKg, DELTA);
        assertEquals(0.0, stats.variationImc, DELTA);
        assertEquals(Tendance.INDETERMINEE, stats.tendance);
    }

    @Test
    public void plusieursMesures_moyenneMinMaxEtHausse() {
        List<MesureImc> mesures = Arrays.asList(
                mesure(1, 60, 20.8),
                mesure(10, 70, 22.9),
                mesure(19, 85, 27.8));
        HistoriqueStatistiques stats = HistoriqueStatistiques.calculer(mesures);
        assertEquals(3, stats.nombre);
        assertEquals((20.8 + 22.9 + 27.8) / 3, stats.imcMoyen, DELTA);
        assertEquals(20.8, stats.imcMin, DELTA);
        assertEquals(27.8, stats.imcMax, DELTA);
        assertEquals((60.0 + 70.0 + 85.0) / 3, stats.poidsMoyenKg, DELTA);
        assertEquals(27.8 - 20.8, stats.variationImc, DELTA);
        assertEquals(Tendance.HAUSSE, stats.tendance);
    }

    @Test
    public void ordreDeLaListe_neChangePasLeResultat() {
        List<MesureImc> mesures = new ArrayList<>(Arrays.asList(
                mesure(1, 60, 20.8),
                mesure(10, 70, 22.9),
                mesure(19, 85, 27.8)));
        HistoriqueStatistiques endroit = HistoriqueStatistiques.calculer(mesures);
        Collections.reverse(mesures);
        HistoriqueStatistiques envers = HistoriqueStatistiques.calculer(mesures);
        assertEquals(endroit.variationImc, envers.variationImc, DELTA);
        assertEquals(endroit.tendance, envers.tendance);
    }

    @Test
    public void imcQuiDiminue_donneBaisse() {
        HistoriqueStatistiques stats = HistoriqueStatistiques.calculer(Arrays.asList(
                mesure(1, 85, 27.8),
                mesure(19, 70, 22.9)));
        assertEquals(22.9 - 27.8, stats.variationImc, DELTA);
        assertEquals(Tendance.BAISSE, stats.tendance);
    }

    @Test
    public void petiteVariation_donneStable() {
        HistoriqueStatistiques stats = HistoriqueStatistiques.calculer(Arrays.asList(
                mesure(1, 70, 22.0),
                mesure(19, 70, 22.1)));
        assertEquals(Tendance.STABLE, stats.tendance);
    }
}
