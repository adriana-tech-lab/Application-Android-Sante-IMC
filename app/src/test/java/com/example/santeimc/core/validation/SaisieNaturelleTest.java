package com.example.santeimc.core.validation;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

import org.junit.Test;

public class SaisieNaturelleTest {

    @Test
    public void poidsSaisiNaturellement() {
        assertNull(SaisieNaturelle.erreurPoids("70", true));
        assertNull(SaisieNaturelle.erreurPoids("70,5", true));
        assertNull(SaisieNaturelle.erreurPoids("70.55", true));
        assertNotNull(SaisieNaturelle.erreurPoids("7,0,5", false));
        assertNotNull(SaisieNaturelle.erreurPoids("0", true));
        assertNull(SaisieNaturelle.erreurPoids("0", false));
    }

    @Test
    public void tailleEnMetres() {
        assertNull(SaisieNaturelle.erreurTaille("1,73", true));
        assertNull(SaisieNaturelle.erreurTaille("2", true));
        assertNotNull(SaisieNaturelle.erreurTaille("173", false));
        assertNotNull(SaisieNaturelle.erreurTaille("", true));
    }
}
