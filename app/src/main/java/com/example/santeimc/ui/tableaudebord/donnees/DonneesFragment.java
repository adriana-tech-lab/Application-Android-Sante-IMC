package com.example.santeimc.ui.tableaudebord.donnees;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.santeimc.R;
import com.example.santeimc.data.historique.HistoriqueStockage;
import com.example.santeimc.data.historique.MesureImc;

import java.util.List;
import java.util.Locale;

/** « Mes données » : la dernière mesure enregistrée. */
public class DonneesFragment extends Fragment {

    public DonneesFragment() {
        super(R.layout.tableau_de_bord_texte);
    }

    @Override
    public void onViewCreated(@NonNull View vue, @Nullable Bundle etat) {
        TextView texte = vue.findViewById(R.id.texteSection);
        List<MesureImc> mesures = new HistoriqueStockage(requireContext()).lister();

        if (mesures.isEmpty()) {
            texte.setText(R.string.aucune_mesure);
            return;
        }

        MesureImc derniere = mesures.get(0);
        texte.setText(String.format(
                Locale.FRANCE,
                "Poids : %.2f kg\n\nTaille : %.2f m\n\nIMC : %.1f\n\n"
                        + "Âge : %d ans et %d mois\n\nMesures enregistrées : %d",
                derniere.poidsKg,
                derniere.tailleCm / 100.0,
                derniere.imc,
                derniere.ageEnMois / 12,
                derniere.ageEnMois % 12,
                mesures.size()));
    }
}
