package com.example.santeimc.ui.commun;

import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

/** Messages en rouge placés au-dessus des champs. */
public final class MessageErreur {

    private MessageErreur() {
    }

    /** Affiche le message, ou masque la zone s'il est nul. Renvoie true s'il n'y a pas d'erreur. */
    public static boolean afficher(TextView zone, String message) {
        zone.setText(message);
        zone.setVisibility(message == null ? View.GONE : View.VISIBLE);
        return message == null;
    }

    /** Exécute l'action à chaque modification du champ. */
    public static void surSaisie(EditText champ, Runnable action) {
        champ.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence t, int d, int n, int a) {}
            @Override public void onTextChanged(CharSequence t, int d, int a, int n) {}
            @Override public void afterTextChanged(Editable e) {
                action.run();
            }
        });
    }
}
