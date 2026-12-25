package com.example.santeimc.domain.conseils;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;

import com.example.santeimc.domain.conseils.ConseilsParCategorie.Categorie;

import org.junit.Test;

public class ConseilsParCategorieTest {

    @Test
    public void seuilsDeLOms() {
        assertEquals(Categorie.INSUFFISANT, ConseilsParCategorie.categorie(18.4));
        assertEquals(Categorie.NORMAL, ConseilsParCategorie.categorie(18.5));
        assertEquals(Categorie.SURPOIDS, ConseilsParCategorie.categorie(25));
        assertEquals(Categorie.OBESITE, ConseilsParCategorie.categorie(30));
    }

    @Test
    public void conseilsDifferentsSelonLaCategorie() {
        assertNotEquals(
                ConseilsParCategorie.complets(17, 300),
                ConseilsParCategorie.complets(32, 300));
    }
}
