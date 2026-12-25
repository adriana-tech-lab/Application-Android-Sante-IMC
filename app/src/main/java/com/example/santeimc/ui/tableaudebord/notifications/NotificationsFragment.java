package com.example.santeimc.ui.tableaudebord.notifications;

import android.graphics.Typeface;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.santeimc.R;
import com.example.santeimc.data.notification.NotificationDepot;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/** Liste des notifications reçues ; les nouvelles sont en gras. */
public class NotificationsFragment extends Fragment {

    public NotificationsFragment() {
        super(R.layout.tableau_de_bord_notifications);
    }

    @Override
    public void onViewCreated(@NonNull View vue, @Nullable Bundle etat) {
        NotificationDepot depot = new NotificationDepot(requireContext());
        List<NotificationDepot.Notification> notifications = depot.lister();
        SimpleDateFormat format = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.FRANCE);

        ListView liste = vue.findViewById(R.id.listeNotifications);
        View effacer = vue.findViewById(R.id.boutonEffacerNotifications);
        liste.setEmptyView(vue.findViewById(R.id.texteNotificationsVide));
        effacer.setVisibility(notifications.isEmpty() ? View.GONE : View.VISIBLE);

        ArrayAdapter<NotificationDepot.Notification> adaptateur =
                new ArrayAdapter<NotificationDepot.Notification>(
                        requireContext(), 0, notifications) {
                    @NonNull
                    @Override
                    public View getView(int position, View ligne, @NonNull ViewGroup parent) {
                        if (ligne == null) {
                            ligne = LayoutInflater.from(parent.getContext())
                                    .inflate(R.layout.element_notification, parent, false);
                        }
                        NotificationDepot.Notification n = getItem(position);
                        TextView titre = ligne.findViewById(R.id.titreNotification);
                        titre.setText(n.titre);
                        titre.setTypeface(null, n.lue ? Typeface.NORMAL : Typeface.BOLD);
                        ((TextView) ligne.findViewById(R.id.messageNotification)).setText(n.message);
                        ((TextView) ligne.findViewById(R.id.dateNotification))
                                .setText(format.format(new Date(n.date)));
                        return ligne;
                    }
                };
        liste.setAdapter(adaptateur);

        effacer.setOnClickListener(bouton -> {
            depot.toutEffacer();
            adaptateur.clear();
            effacer.setVisibility(View.GONE);
        });
        depot.toutMarquerLu();
    }
}
