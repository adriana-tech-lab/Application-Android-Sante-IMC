package com.example.santeimc.domain.conseils;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;

import com.example.santeimc.R;
import com.example.santeimc.data.notification.NotificationDepot;
import com.example.santeimc.ui.tableaudebord.TableauDeBordActivity;

/** Enregistre une notification et l'envoie dans la barre Android. */
public final class NotificationAlerteHelper {

    public static final String OUVRIR_NOTIFICATIONS = "ouvrir_notifications";
    private static final String CANAL_ID = "alertes_medicales_imc";

    private NotificationAlerteHelper() {
    }

    public static void publier(Context context, String titre, String message) {
        new NotificationDepot(context).ajouter(titre, message);

        creerCanalSiNecessaire(context);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        // Toucher la notification ouvre la page des notifications
        Intent ouvrir = new Intent(context, TableauDeBordActivity.class)
                .putExtra(OUVRIR_NOTIFICATIONS, true)
                .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        PendingIntent action = PendingIntent.getActivity(context, 0, ouvrir,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CANAL_ID)
                .setSmallIcon(R.drawable.icone_notification)
                .setContentTitle(titre)
                .setContentText(message)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(message))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setContentIntent(action)
                .setAutoCancel(true);

        // Un identifiant différent à chaque fois : les notifications ne s'écrasent pas
        NotificationManagerCompat.from(context)
                .notify((int) (System.currentTimeMillis() % Integer.MAX_VALUE), builder.build());
    }

    private static void creerCanalSiNecessaire(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationManager manager = context.getSystemService(NotificationManager.class);
            if (manager != null) {
                NotificationChannel canal = new NotificationChannel(
                        CANAL_ID, "Alertes santé IMC", NotificationManager.IMPORTANCE_HIGH);
                canal.setDescription("Résultats et alertes après un calcul d'IMC");
                manager.createNotificationChannel(canal);
            }
        }
    }
}
