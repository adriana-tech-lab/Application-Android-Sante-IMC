package com.example.santeimc.data.profil;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.santeimc.data.base.BaseDonnees;
import com.example.santeimc.data.compte.CompteDepot;
import com.example.santeimc.data.compte.MotDePasse;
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

    /** Renvoie false si l'adresse e-mail appartient déjà à un autre compte. */
    public boolean enregistrer(String nom, String email, String telephone) {
        ContentValues valeurs = new ContentValues();
        valeurs.put(NOM, nom);
        valeurs.put(EMAIL, CompteDepot.normaliserEmail(email));
        valeurs.put(TELEPHONE, telephone);
        return base.getWritableDatabase().updateWithOnConflict(
                "utilisateurs", valeurs, "id = ?", id, SQLiteDatabase.CONFLICT_IGNORE) == 1;
    }

    public boolean verifierMotDePasse(String motDePasse) {
        try (Cursor c = base.getReadableDatabase().rawQuery(
                "SELECT sel, empreinte FROM utilisateurs WHERE id = ?", id)) {
            return c.moveToFirst()
                    && MotDePasse.correspond(motDePasse, c.getBlob(0), c.getBlob(1));
        }
    }

    public void changerMotDePasse(String motDePasse) {
        byte[] sel = MotDePasse.nouveauSel();
        ContentValues valeurs = new ContentValues();
        valeurs.put("sel", sel);
        valeurs.put("empreinte", MotDePasse.empreinte(motDePasse, sel));
        base.getWritableDatabase().update("utilisateurs", valeurs, "id = ?", id);
    }
}
