package com.example.santeimc.domain.conseils;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;

public final class NotificationAlerteHelper {

    public static final String CANAL_ID = "alertes_medicales_imc";
    private static final String PREFS = "alertes_medicales_prefs";
    private static final String CLE_DERNIERE = "derniere_alerte";
    private static final int NOTIF_ID = 1001;

    private NotificationAlerteHelper() {
    }

    public static void enregistrerEtNotifierSiBesoin(Context context, String message, double imc) {
        if (message == null || message.isEmpty()) {
            return;
        }
        SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        prefs.edit().putString(CLE_DERNIERE, message).apply();

        creerCanalSiNecessaire(context);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CANAL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_alert)
                .setContentTitle(String.format(java.util.Locale.FRANCE, "Alerte IMC (%.1f)", imc))
                .setContentText(message)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(message))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true);

        NotificationManagerCompat.from(context).notify(NOTIF_ID, builder.build());
    }

    public static String lireDerniereAlerte(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .getString(CLE_DERNIERE, "");
    }

    private static void creerCanalSiNecessaire(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationManager manager = context.getSystemService(NotificationManager.class);
            if (manager != null) {
                NotificationChannel canal = new NotificationChannel(
                        CANAL_ID,
                        "Alertes médicales IMC",
                        NotificationManager.IMPORTANCE_HIGH
                );
                canal.setDescription("Notifications en cas d'IMC hors zone ou de suivi pédiatrique");
                manager.createNotificationChannel(canal);
            }
        }
    }
}
