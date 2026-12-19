package com.example.santeimc.data.historique;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public final class HistoriqueStockage implements HistoriqueDepot {

    private static final String FICHIER = "historique_imc";
    private static final String CLE = "mesures";

    private final SharedPreferences preferences;

    public HistoriqueStockage(Context contexte) {
        preferences = contexte.getSharedPreferences(FICHIER, Context.MODE_PRIVATE);
    }

    public void ajouter(MesureImc mesure) {
        try {
            JSONArray tableau = lireTableau();
            tableau.put(mesure.versJson());
            preferences.edit().putString(CLE, tableau.toString()).apply();
        } catch (JSONException exception) {
            throw new IllegalStateException("Impossible d'enregistrer la mesure.", exception);
        }
    }

    public void supprimerParDate(long date) {
        try {
            JSONArray ancien = lireTableau();
            JSONArray nouveau = new JSONArray();
            boolean supprime = false;
            for (int i = 0; i < ancien.length(); i++) {
                JSONObject obj = ancien.getJSONObject(i);
                if (!supprime && obj.getLong("date") == date) {
                    supprime = true;
                    continue;
                }
                nouveau.put(obj);
            }
            preferences.edit().putString(CLE, nouveau.toString()).apply();
        } catch (JSONException exception) {
            throw new IllegalStateException("Impossible de supprimer la mesure.", exception);
        }
    }

    public List<MesureImc> lister() {
        List<MesureImc> mesures = new ArrayList<>();
        try {
            JSONArray tableau = lireTableau();
            for (int i = tableau.length() - 1; i >= 0; i--) {
                mesures.add(MesureImc.depuisJson(tableau.getJSONObject(i)));
            }
        } catch (JSONException exception) {
            throw new IllegalStateException("Historique illisible.", exception);
        }
        return mesures;
    }

    private JSONArray lireTableau() throws JSONException {
        return new JSONArray(preferences.getString(CLE, "[]"));
    }
}
