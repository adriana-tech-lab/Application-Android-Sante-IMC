package com.example.santeimc.ui.formulaire;

import com.example.santeimc.core.formatting.MasqueDecimal;

import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;

/** Applique le masque du poids ou de la taille à un champ. */
final class FormulaireMasqueSaisie implements TextWatcher {

    private final EditText champ;
    private final int nombreChiffres;
    private boolean modificationInterne;

    private FormulaireMasqueSaisie(EditText champ, int nombreChiffres) {
        this.champ = champ;
        this.nombreChiffres = nombreChiffres;
    }

    static void appliquer(EditText champ, int nombreChiffres) {
        champ.setText(MasqueDecimal.formater("", nombreChiffres));
        champ.setSelection(champ.length());
        champ.addTextChangedListener(new FormulaireMasqueSaisie(champ, nombreChiffres));
    }

    @Override
    public void beforeTextChanged(CharSequence texte, int debut, int nombre, int apres) {
    }

    @Override
    public void onTextChanged(CharSequence texte, int debut, int avant, int nombre) {
    }

    @Override
    public void afterTextChanged(Editable editable) {
        if (modificationInterne) {
            return;
        }
        modificationInterne = true;
        champ.setText(MasqueDecimal.formater(editable.toString(), nombreChiffres));
        champ.setSelection(champ.length());
        modificationInterne = false;
    }
}
