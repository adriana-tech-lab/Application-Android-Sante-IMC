package com.example.santeimc.data.compte;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

import org.junit.Test;

public class MotDePasseTest {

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
