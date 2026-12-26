package com.example.santeimc.data.compte;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.santeimc.data.base.BaseDonnees;
import com.example.santeimc.data.historique.HistoriqueStockage;

import java.io.File;
import java.util.Locale;

/** Inscription et connexion. L'adresse e-mail sert d'identifiant. */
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

    /** Crée le compte et renvoie son identifiant, ou Session.AUCUN si l'e-mail est déjà pris. */
    public long inscrire(String nom, String email, String motDePasse) {
        boolean premierCompte = !existeUnCompte();
        byte[] sel = MotDePasse.nouveauSel();
        ContentValues valeurs = new ContentValues();
        valeurs.put("nom", nom.trim());
        valeurs.put("email", normaliserEmail(email));
        valeurs.put("sel", sel);
        valeurs.put("empreinte", MotDePasse.empreinte(motDePasse, sel));

        // insert() renvoie -1 quand la contrainte UNIQUE sur l'e-mail est violée.
        long id = base.getWritableDatabase().insert("utilisateurs", null, valeurs);
        if (id != Session.AUCUN && premierCompte) {
            reprendreAnciennesDonnees(id);
        }
        return id;
    }

    /** Renvoie l'identifiant du compte, ou Session.AUCUN si les identifiants sont faux. */
    public long connecter(String email, String motDePasse) {
        SQLiteDatabase lecture = base.getReadableDatabase();
        try (Cursor c = lecture.rawQuery(
                "SELECT id, sel, empreinte FROM utilisateurs WHERE email = ?",
                new String[]{normaliserEmail(email)})) {
            if (c.moveToFirst()
                    && MotDePasse.correspond(motDePasse, c.getBlob(1), c.getBlob(2))) {
                return c.getLong(0);
            }
        }
        return Session.AUCUN;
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
