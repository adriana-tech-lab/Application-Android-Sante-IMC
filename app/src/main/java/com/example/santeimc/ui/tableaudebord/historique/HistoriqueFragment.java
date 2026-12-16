package com.example.santeimc.ui.tableaudebord.historique;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ListView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.santeimc.R;
import com.example.santeimc.data.historique.HistoriqueStockage;
import com.example.santeimc.data.historique.MesureImc;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/** Toutes les mesures, de la plus récente à la plus ancienne. */
public class HistoriqueFragment extends Fragment {

    public HistoriqueFragment() {
        super(R.layout.tableau_de_bord_historique);
    }

    @Override
    public void onViewCreated(@NonNull View vue, @Nullable Bundle etat) {
        SimpleDateFormat format = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.FRANCE);
        List<String> lignes = new ArrayList<>();

        for (MesureImc mesure : new HistoriqueStockage(requireContext()).lister()) {
            lignes.add(String.format(
                    Locale.FRANCE,
                    "%s\nIMC %.1f  •  %.2f kg  •  %.2f m",
                    format.format(new Date(mesure.date)),
                    mesure.imc,
                    mesure.poidsKg,
                    mesure.tailleCm / 100.0));
        }

        ListView liste = vue.findViewById(R.id.listeHistorique);
        liste.setEmptyView(vue.findViewById(R.id.texteHistoriqueVide));
        liste.setAdapter(new ArrayAdapter<>(
                requireContext(), android.R.layout.simple_list_item_1, lignes));
    }
}
