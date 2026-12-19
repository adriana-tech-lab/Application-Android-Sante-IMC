package com.example.santeimc.data.historique;

import com.example.santeimc.domain.model.ImcResult;

import org.json.JSONException;
import org.json.JSONObject;

/** Une mesure enregistrée dans l'historique. */
public final class MesureImc {

    public final long date;
    public final double poidsKg;
    public final double tailleCm;
    public final double imc;
    public final int ageEnMois;

    private MesureImc(long date, double poidsKg, double tailleCm, double imc, int ageEnMois) {
        this.date = date;
        this.poidsKg = poidsKg;
        this.tailleCm = tailleCm;
        this.imc = imc;
        this.ageEnMois = ageEnMois;
    }

    /** Crée une mesure à partir de valeurs brutes (tests, import). */
    public static MesureImc creer(long date, double poidsKg, double tailleCm, double imc, int ageEnMois) {
        return new MesureImc(date, poidsKg, tailleCm, imc, ageEnMois);
    }

    public static MesureImc depuis(ImcResult resultat) {
        return new MesureImc(
                System.currentTimeMillis(),
                resultat.getWeightKg(),
                resultat.getHeightCm(),
                resultat.getImc(),
                resultat.getAge().getTotalMonths()
        );
    }

    JSONObject versJson() throws JSONException {
        return new JSONObject()
                .put("date", date)
                .put("poids", poidsKg)
                .put("taille", tailleCm)
                .put("imc", imc)
                .put("age", ageEnMois);
    }

    static MesureImc depuisJson(JSONObject json) throws JSONException {
        return new MesureImc(
                json.getLong("date"),
                json.getDouble("poids"),
                json.getDouble("taille"),
                json.getDouble("imc"),
                json.getInt("age")
        );
    }
}
