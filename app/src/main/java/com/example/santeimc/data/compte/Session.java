package com.example.santeimc.data.compte;

import android.content.Context;
import android.content.SharedPreferences;

/** Retient la personne connectée. */
public final class Session {

    public static final long AUCUN = -1;
    /** Mode invité : calcul possible, rien n'est enregistré. */
    public static final long INVITE = 0;
    private static final String CLE = "utilisateur_id";

    private final SharedPreferences preferences;

    public Session(Context contexte) {
        preferences = contexte.getSharedPreferences("session", Context.MODE_PRIVATE);
    }

    public long utilisateurId() {
        return preferences.getLong(CLE, AUCUN);
    }

    public boolean estConnecte() {
        return utilisateurId() != AUCUN;
    }

    public boolean estInvite() {
        return utilisateurId() == INVITE;
    }

    public void ouvrir(long utilisateurId) {
        preferences.edit().putLong(CLE, utilisateurId).apply();
    }

    public void fermer() {
        preferences.edit().remove(CLE).apply();
    }
}
