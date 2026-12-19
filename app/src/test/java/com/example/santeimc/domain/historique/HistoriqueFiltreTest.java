package com.example.santeimc.domain.historique;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.example.santeimc.data.historique.MesureImc;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.List;

public class HistoriqueFiltreTest {

    private static long date(int jour) {
        return new GregorianCalendar(2026, Calendar.DECEMBER, jour, 10, 0).getTimeInMillis();
    }

    private static List<MesureImc> mesures() {
        // Ordre de l'écran : de la plus récente à la plus ancienne.
        return Arrays.asList(
                MesureImc.creer(date(19), 85, 175, 27.8, 360),
                MesureImc.creer(date(10), 70, 175, 22.9, 360),
                MesureImc.creer(date(1), 60, 170, 20.8, 360));
    }

    @Test
    public void filtreVide_gardeToutEtEstVide() {
        HistoriqueFiltre filtre = new HistoriqueFiltre();
        assertTrue(filtre.estVide());
        assertEquals(3, filtre.appliquer(mesures()).size());
    }

    @Test
    public void triParDefaut_plusRecentEnPremier() {
        List<MesureImc> inverse = new ArrayList<>(mesures());
        java.util.Collections.reverse(inverse);
        List<MesureImc> resultat = new HistoriqueFiltre().appliquer(inverse);
        assertEquals(date(19), resultat.get(0).date);
        assertEquals(date(1), resultat.get(2).date);
    }

    @Test
    public void triPlusAncien() {
        List<MesureImc> resultat = new HistoriqueFiltre()
                .tri(HistoriqueFiltre.Tri.PLUS_ANCIEN).appliquer(mesures());
        assertEquals(date(1), resultat.get(0).date);
        assertEquals(date(19), resultat.get(2).date);
    }

    @Test
    public void triParImc() {
        List<MesureImc> croissant = new HistoriqueFiltre()
                .tri(HistoriqueFiltre.Tri.IMC_CROISSANT).appliquer(mesures());
        assertEquals(20.8, croissant.get(0).imc, 1e-9);
        assertEquals(27.8, croissant.get(2).imc, 1e-9);

        List<MesureImc> decroissant = new HistoriqueFiltre()
                .tri(HistoriqueFiltre.Tri.IMC_DECROISSANT).appliquer(mesures());
        assertEquals(27.8, decroissant.get(0).imc, 1e-9);
    }

    @Test
    public void rechercheParDate() {
        List<MesureImc> resultat = new HistoriqueFiltre().texte("10/12/2026").appliquer(mesures());
        assertEquals(1, resultat.size());
        assertEquals(date(10), resultat.get(0).date);
    }

    @Test
    public void rechercheParImc_virguleOuPoint() {
        assertEquals(1, new HistoriqueFiltre().texte("22,9").appliquer(mesures()).size());
        assertEquals(1, new HistoriqueFiltre().texte("22.9").appliquer(mesures()).size());
    }

    @Test
    public void rechercheIgnoreEspacesEtNull() {
        assertEquals(1, new HistoriqueFiltre().texte("  27.8  ").appliquer(mesures()).size());
        HistoriqueFiltre filtre = new HistoriqueFiltre().texte(null);
        assertTrue(filtre.estVide());
        assertEquals(3, filtre.appliquer(mesures()).size());
    }

    @Test
    public void rechercheSansResultat() {
        HistoriqueFiltre filtre = new HistoriqueFiltre().texte("99.9");
        assertFalse(filtre.estVide());
        assertTrue(filtre.appliquer(mesures()).isEmpty());
    }

    @Test
    public void periode_bornesIncluses() {
        List<MesureImc> resultat = new HistoriqueFiltre()
                .periode(date(10), date(19)).appliquer(mesures());
        assertEquals(2, resultat.size());
    }

    @Test
    public void periode_uneSeuleBorne() {
        assertEquals(2, new HistoriqueFiltre().periode(date(5), null).appliquer(mesures()).size());
        assertEquals(1, new HistoriqueFiltre().periode(null, date(5)).appliquer(mesures()).size());
    }

    @Test
    public void plageImc_bornesIncluses() {
        List<MesureImc> resultat = new HistoriqueFiltre()
                .plageImc(20.8, 22.9).appliquer(mesures());
        assertEquals(2, resultat.size());
    }

    @Test
    public void criteresCombines() {
        List<MesureImc> resultat = new HistoriqueFiltre()
                .periode(date(5), date(25))
                .plageImc(25.0, null)
                .appliquer(mesures());
        assertEquals(1, resultat.size());
        assertEquals(27.8, resultat.get(0).imc, 1e-9);
    }

    @Test
    public void listeNulle_donneListeVide() {
        assertTrue(new HistoriqueFiltre().appliquer(null).isEmpty());
    }

    @Test
    public void debutEtFinDeJournee_encadrentLaJournee() {
        long debut = HistoriqueFiltre.debutDeJournee(date(10));
        long fin = HistoriqueFiltre.finDeJournee(date(10));
        assertTrue(debut <= date(10) && date(10) <= fin);
        assertTrue(fin < date(11));
        assertTrue(debut > date(9));
    }

    @Test
    public void finDeJournee_inclutUneMesureDuSoir() {
        long soir = new GregorianCalendar(2026, Calendar.DECEMBER, 10, 23, 30).getTimeInMillis();
        List<MesureImc> liste = Arrays.asList(MesureImc.creer(soir, 70, 175, 22.9, 360));
        List<MesureImc> resultat = new HistoriqueFiltre()
                .periode(HistoriqueFiltre.debutDeJournee(date(10)), HistoriqueFiltre.finDeJournee(date(10)))
                .appliquer(liste);
        assertEquals(1, resultat.size());
    }
}
