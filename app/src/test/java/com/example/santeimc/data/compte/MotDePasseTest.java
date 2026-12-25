package com.example.santeimc.data.compte;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class MotDePasseTest {

    @Test
    public void seulLeBonMotDePasseCorrespond() {
        byte[] sel = MotDePasse.nouveauSel();
        byte[] empreinte = MotDePasse.empreinte("motdepasse1", sel);

        assertTrue(MotDePasse.correspond("motdepasse1", sel, empreinte));
        assertFalse(MotDePasse.correspond("motdepasse2", sel, empreinte));
    }

    @Test
    public void reglesDuMotDePasse() {
        assertNull(MotDePasse.erreur("Abc1!x"));
        assertNotNull(MotDePasse.erreur("Ab1!x"));
        assertNotNull(MotDePasse.erreur("abc1!x"));
        assertNotNull(MotDePasse.erreur("ABC1!X"));
        assertNotNull(MotDePasse.erreur("Abcd!x"));
        assertNotNull(MotDePasse.erreur("Abcd1x"));
    }
}
