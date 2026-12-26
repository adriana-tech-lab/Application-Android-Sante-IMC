package com.example.santeimc.data.compte;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;

import com.example.santeimc.data.base.BaseDonnees;
import com.example.santeimc.data.historique.HistoriqueStockage;

import java.io.File;
import java.util.Locale;

/** Fiches des comptes sur le téléphone. L'adresse e-mail sert d'identifiant. */
public final class CompteDepot {

    private final Context contexte;
    private final BaseDonnees base;

    public CompteDepot(Context contexte) {
        this.contexte = contexte.getApplicationContext();
        base = BaseDonnees.obtenir(contexte);
    }

    public static String normaliserEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    /**
     * Renvoie la fiche locale de la personne connectée, créée à sa première visite.
     * L'adresse a déjà été confirmée par Firebase : elle retrouve donc son historique.
     */
    public long ouvrirLocal(String email, String nom) {
        String adresse = normaliserEmail(email);
        try (Cursor c = base.getReadableDatabase().rawQuery(
                "SELECT id FROM utilisateurs WHERE email = ?", new String[]{adresse})) {
            if (c.moveToFirst()) {
                return c.getLong(0);
            }
        }

        boolean premierCompte = !existeUnCompte();
        ContentValues valeurs = new ContentValues();
        valeurs.put("nom", nom == null || nom.trim().isEmpty()
                ? adresse.split("@")[0] : nom.trim());
        valeurs.put("email", adresse);
        // Colonnes de l'ancienne version : le mot de passe n'est plus gardé sur le téléphone
        valeurs.put("sel", new byte[0]);
        valeurs.put("empreinte", new byte[0]);

        long id = base.getWritableDatabase().insert("utilisateurs", null, valeurs);
        if (id != Session.AUCUN && premierCompte) {
            reprendreAnciennesDonnees(id);
        }
        return id;
    }

    public boolean existeEmail(String email) {
        try (Cursor c = base.getReadableDatabase().rawQuery(
                "SELECT 1 FROM utilisateurs WHERE email = ? LIMIT 1",
                new String[]{normaliserEmail(email)})) {
            return c.moveToFirst();
        }
    }

    public boolean existe(long id) {
        try (Cursor c = base.getReadableDatabase().rawQuery(
                "SELECT 1 FROM utilisateurs WHERE id = ?",
                new String[]{String.valueOf(id)})) {
            return c.moveToFirst();
        }
    }

    public boolean existeUnCompte() {
        try (Cursor c = base.getReadableDatabase().rawQuery(
                "SELECT 1 FROM utilisateurs LIMIT 1", null)) {
            return c.moveToFirst();
        }
    }

    /** L'historique et la photo de l'ancienne version reviennent au premier compte créé. */
    private void reprendreAnciennesDonnees(long id) {
        new HistoriqueStockage(contexte, id).reprendreAncienHistorique(contexte);
        File ancienne = new File(contexte.getFilesDir(), "photo_profil.jpg");
        if (ancienne.exists()) {
            ancienne.renameTo(new File(contexte.getFilesDir(), "photo_profil_" + id + ".jpg"));
        }
        contexte.getSharedPreferences("profil", Context.MODE_PRIVATE).edit().clear().apply();
    }
}
