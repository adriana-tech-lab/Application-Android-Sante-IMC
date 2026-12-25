package com.example.santeimc.data.notification;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;

import com.example.santeimc.data.base.BaseDonnees;
import com.example.santeimc.data.compte.Session;

import java.util.ArrayList;
import java.util.List;

/** Notifications de la personne connectée. */
public final class NotificationDepot {

    public static final class Notification {
        public final long date;
        public final String titre;
        public final String message;
        public final boolean lue;

        Notification(long date, String titre, String message, boolean lue) {
            this.date = date;
            this.titre = titre;
            this.message = message;
            this.lue = lue;
        }
    }

    private final BaseDonnees base;
    private final String[] utilisateur;

    public NotificationDepot(Context contexte) {
        base = BaseDonnees.obtenir(contexte);
        utilisateur = new String[]{String.valueOf(new Session(contexte).utilisateurId())};
    }

    public void ajouter(String titre, String message) {
        ContentValues valeurs = new ContentValues();
        valeurs.put("utilisateur_id", utilisateur[0]);
        valeurs.put("date", System.currentTimeMillis());
        valeurs.put("titre", titre);
        valeurs.put("message", message);
        base.getWritableDatabase().insert("notifications", null, valeurs);
    }

    public List<Notification> lister() {
        List<Notification> liste = new ArrayList<>();
        try (Cursor c = base.getReadableDatabase().rawQuery(
                "SELECT date, titre, message, lu FROM notifications "
                        + "WHERE utilisateur_id = ? ORDER BY date DESC, id DESC", utilisateur)) {
            while (c.moveToNext()) {
                liste.add(new Notification(
                        c.getLong(0), c.getString(1), c.getString(2), c.getInt(3) == 1));
            }
        }
        return liste;
    }

    public int nombreNonLues() {
        try (Cursor c = base.getReadableDatabase().rawQuery(
                "SELECT COUNT(*) FROM notifications WHERE utilisateur_id = ? AND lu = 0",
                utilisateur)) {
            return c.moveToFirst() ? c.getInt(0) : 0;
        }
    }

    public void toutMarquerLu() {
        ContentValues valeurs = new ContentValues();
        valeurs.put("lu", 1);
        base.getWritableDatabase().update(
                "notifications", valeurs, "utilisateur_id = ?", utilisateur);
    }

    public void toutEffacer() {
        base.getWritableDatabase().delete("notifications", "utilisateur_id = ?", utilisateur);
    }
}
