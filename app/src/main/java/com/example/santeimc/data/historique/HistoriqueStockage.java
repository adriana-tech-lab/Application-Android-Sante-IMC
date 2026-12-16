package com.example.santeimc.data.historique;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;

import java.util.ArrayList;
import java.util.List;

/** Conserve toutes les mesures sur le téléphone. */
public final class HistoriqueStockage {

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

    /** Renvoie les mesures, de la plus récente à la plus ancienne. */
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
