package com.example.santeimc.data.profil;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;

import com.example.santeimc.data.base.BaseDonnees;
import com.example.santeimc.data.compte.Session;

/** Profil de la personne connectée. */
public final class ProfilStockage {

    public static final String NOM = "nom";
    public static final String EMAIL = "email";
    public static final String TELEPHONE = "telephone";

    private final BaseDonnees base;
    private final String[] id;

    public ProfilStockage(Context contexte) {
        base = BaseDonnees.obtenir(contexte);
        id = new String[]{String.valueOf(new Session(contexte).utilisateurId())};
    }

    /** {@code cle} vaut NOM, EMAIL ou TELEPHONE. */
    public String lire(String cle) {
        try (Cursor c = base.getReadableDatabase().query(
                "utilisateurs", new String[]{cle}, "id = ?", id, null, null, null)) {
            return c.moveToFirst() ? c.getString(0) : "";
        }
    }

    /** L'adresse e-mail est l'identifiant du compte : elle ne se modifie pas ici. */
    public void enregistrer(String nom, String telephone) {
        ContentValues valeurs = new ContentValues();
        valeurs.put(NOM, nom);
        valeurs.put(TELEPHONE, telephone);
        base.getWritableDatabase().update("utilisateurs", valeurs, "id = ?", id);
    }
}
