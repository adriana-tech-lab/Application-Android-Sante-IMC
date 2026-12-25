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
import com.example.santeimc.domain.conseils.ConseilsParCategorie;

import java.util.Calendar;
import java.util.List;

/** Conseils du jour, adaptés à l'âge et à la catégorie de la dernière mesure. */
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
        int jour = Calendar.getInstance().get(Calendar.DAY_OF_YEAR);
        String conseils = derniere.ageEnMois < 216
                ? ConseilsDuJour.pour(derniere.ageEnMois, jour)
                : ConseilsParCategorie.duJour(derniere.imc, derniere.ageEnMois, jour);
        String alerte = AlerteMedicale.message(derniere.imc, derniere.ageEnMois);

        texte.setText(alerte.isEmpty() ? conseils : alerte + "\n\n" + conseils);
    }
}
