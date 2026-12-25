package com.example.santeimc.data.base;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

/** Base SQLite locale : les comptes et les mesures de chaque personne. */
public final class BaseDonnees extends SQLiteOpenHelper {

    private static final String NOM_FICHIER = "sante_imc.db";
    private static final int VERSION = 2;

    private static BaseDonnees instance;

    public static synchronized BaseDonnees obtenir(Context contexte) {
        if (instance == null) {
            instance = new BaseDonnees(contexte.getApplicationContext());
        }
        return instance;
    }

    private BaseDonnees(Context contexte) {
        super(contexte, NOM_FICHIER, null, VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase base) {
        base.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase base) {
        base.execSQL("CREATE TABLE utilisateurs ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "nom TEXT NOT NULL,"
                + "email TEXT NOT NULL UNIQUE,"
                + "telephone TEXT NOT NULL DEFAULT '',"
                + "sel BLOB NOT NULL,"
                + "empreinte BLOB NOT NULL)");
        base.execSQL("CREATE TABLE mesures ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "utilisateur_id INTEGER NOT NULL "
                + "REFERENCES utilisateurs(id) ON DELETE CASCADE,"
                + "date INTEGER NOT NULL,"
                + "poids REAL NOT NULL,"
                + "taille REAL NOT NULL,"
                + "imc REAL NOT NULL,"
                + "age_mois INTEGER NOT NULL)");
        base.execSQL("CREATE INDEX mesures_utilisateur ON mesures(utilisateur_id, date)");
        creerNotifications(base);
    }

    @Override
    public void onUpgrade(SQLiteDatabase base, int ancienne, int nouvelle) {
        // Les comptes et les mesures sont conservés.
        if (ancienne < 2) {
            creerNotifications(base);
        }
    }

    private static void creerNotifications(SQLiteDatabase base) {
        base.execSQL("CREATE TABLE notifications ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "utilisateur_id INTEGER NOT NULL "
                + "REFERENCES utilisateurs(id) ON DELETE CASCADE,"
                + "date INTEGER NOT NULL,"
                + "titre TEXT NOT NULL,"
                + "message TEXT NOT NULL,"
                + "lu INTEGER NOT NULL DEFAULT 0)");
    }
}
