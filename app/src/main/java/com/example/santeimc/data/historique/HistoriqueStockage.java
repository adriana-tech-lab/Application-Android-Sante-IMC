package com.example.santeimc.data.historique;

import android.content.ContentValues;
import android.content.Context;
import android.content.SharedPreferences;
import android.database.Cursor;

import com.example.santeimc.data.base.BaseDonnees;
import com.example.santeimc.data.compte.Session;

import org.json.JSONArray;
import org.json.JSONException;

import java.util.ArrayList;
import java.util.List;

/** Historique SQLite, limité à la personne connectée. */
public final class HistoriqueStockage implements HistoriqueDepot {

    private final BaseDonnees base;
    private final long utilisateurId;

    public HistoriqueStockage(Context contexte) {
        this(contexte, new Session(contexte).utilisateurId());
    }

    public HistoriqueStockage(Context contexte, long utilisateurId) {
        base = BaseDonnees.obtenir(contexte);
        this.utilisateurId = utilisateurId;
    }

    @Override
    public void ajouter(MesureImc mesure) {
        ContentValues valeurs = new ContentValues();
        valeurs.put("utilisateur_id", utilisateurId);
        valeurs.put("date", mesure.date);
        valeurs.put("poids", mesure.poidsKg);
        valeurs.put("taille", mesure.tailleCm);
        valeurs.put("imc", mesure.imc);
        valeurs.put("age_mois", mesure.ageEnMois);
        base.getWritableDatabase().insertOrThrow("mesures", null, valeurs);
    }

    @Override
    public void supprimerParDate(long date) {
        base.getWritableDatabase().delete("mesures",
                "utilisateur_id = ? AND date = ?",
                new String[]{String.valueOf(utilisateurId), String.valueOf(date)});
    }

    @Override
    public List<MesureImc> lister() {
        List<MesureImc> mesures = new ArrayList<>();
        try (Cursor c = base.getReadableDatabase().rawQuery(
                "SELECT date, poids, taille, imc, age_mois FROM mesures "
                        + "WHERE utilisateur_id = ? ORDER BY date DESC, id DESC",
                new String[]{String.valueOf(utilisateurId)})) {
            while (c.moveToNext()) {
                mesures.add(MesureImc.creer(c.getLong(0), c.getDouble(1),
                        c.getDouble(2), c.getDouble(3), c.getInt(4)));
            }
        }
        return mesures;
    }

    /** Transfère l'historique enregistré par l'ancienne version (SharedPreferences). */
    public void reprendreAncienHistorique(Context contexte) {
        SharedPreferences ancien =
                contexte.getSharedPreferences("historique_imc", Context.MODE_PRIVATE);
        try {
            JSONArray tableau = new JSONArray(ancien.getString("mesures", "[]"));
            for (int i = 0; i < tableau.length(); i++) {
                ajouter(MesureImc.depuisJson(tableau.getJSONObject(i)));
            }
            ancien.edit().clear().apply();
        } catch (JSONException exception) {
            // Ancien historique illisible : on le laisse en place sans bloquer l'inscription.
        }
    }
}
