package com.example.santeimc.ui.formulaire;

import android.content.Context;
import android.widget.ArrayAdapter;
import android.widget.Filter;

import java.util.ArrayList;
import java.util.List;

/**
 * Liste déroulante filtrée par les chiffres tapés.
 * « 5 » propose aussi « 05 ».
 */
final class FormulaireFiltreChiffresAdapter extends ArrayAdapter<String> {

    private final List<String> toutes = new ArrayList<>();

    FormulaireFiltreChiffresAdapter(Context contexte) {
        super(contexte, android.R.layout.simple_dropdown_item_1line, new ArrayList<>());
    }

    void remplacer(List<String> options) {
        toutes.clear();
        toutes.addAll(options);
        afficher(options);
    }

    /** Réaffiche toute la liste, après un choix ou un effacement. */
    void reinitialiser() {
        afficher(toutes);
    }

    private void afficher(List<String> options) {
        setNotifyOnChange(false);
        clear();
        addAll(options);
        notifyDataSetChanged();
    }

    @Override
    public Filter getFilter() {
        return filtre;
    }

    private final Filter filtre = new Filter() {
        @Override
        protected FilterResults performFiltering(CharSequence saisie) {
            String texte = saisie == null ? "" : saisie.toString().trim();
            List<String> resultat = new ArrayList<>();

            for (String option : new ArrayList<>(toutes)) {
                if (texte.isEmpty()
                        || option.toLowerCase().startsWith(texte.toLowerCase())
                        || option.replaceFirst("^0", "").startsWith(texte)) {
                    resultat.add(option);
                }
            }

            FilterResults resultats = new FilterResults();
            resultats.values = resultat;
            resultats.count = resultat.size();
            return resultats;
        }

        @Override
        @SuppressWarnings("unchecked")
        protected void publishResults(CharSequence saisie, FilterResults resultats) {
            if (resultats.values != null) {
                afficher((List<String>) resultats.values);
            }
        }
    };
}
