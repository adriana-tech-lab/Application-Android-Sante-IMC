package com.example.santeimc.ui.tableaudebord.conseils;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.santeimc.R;
import com.example.santeimc.data.historique.HistoriqueStockage;
import com.example.santeimc.data.historique.MesureImc;
import com.example.santeimc.domain.conseils.AlerteMedicale;
import com.example.santeimc.domain.conseils.ConseilsDuJour;

import java.util.Calendar;
import java.util.List;

/** Conseils du jour, adaptés à la dernière mesure. */
public class ConseilsFragment extends Fragment {

    public ConseilsFragment() {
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
        String conseils = ConseilsDuJour.pour(
                derniere.ageEnMois, Calendar.getInstance().get(Calendar.DAY_OF_YEAR));
        String alerte = AlerteMedicale.message(derniere.imc, derniere.ageEnMois);

        texte.setText(alerte.isEmpty() ? conseils : alerte + "\n\n" + conseils);
    }
}
