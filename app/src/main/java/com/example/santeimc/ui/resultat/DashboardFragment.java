package com.example.santeimc.ui.resultat;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.santeimc.R;
import com.example.santeimc.ui.formulaire.FormulaireImcFragment;

/** Écran de résultat, d'après le travail de Nathan. */
public class DashboardFragment extends Fragment {

    private static final String CLE_IMC = "imc";
    private static final String CLE_INTERPRETATION = "interpretation";
    private static final String CLE_ALERTE = "alerte";

    public DashboardFragment() {
        super(R.layout.fragment_dashboard);
    }

    public static DashboardFragment creer(double imc, String interpretation, String alerte) {
        Bundle donnees = new Bundle();
        donnees.putDouble(CLE_IMC, imc);
        donnees.putString(CLE_INTERPRETATION, interpretation);
        donnees.putString(CLE_ALERTE, alerte);
        DashboardFragment ecran = new DashboardFragment();
        ecran.setArguments(donnees);
        return ecran;
    }

    @Override
    public void onViewCreated(@NonNull View vue, @Nullable Bundle etat) {
        Bundle donnees = requireArguments();
        TextView texteImc = vue.findViewById(R.id.textImcValue);
        TextView texteAlerte = vue.findViewById(R.id.textAlerte);
        TextView texteInterpretation = vue.findViewById(R.id.textInterpretation);

        texteImc.setText(getString(R.string.imc_value_format, donnees.getDouble(CLE_IMC)));
        texteInterpretation.setText(donnees.getString(CLE_INTERPRETATION));
        String alerte = donnees.getString(CLE_ALERTE, "");
        texteAlerte.setText(alerte);
        texteAlerte.setVisibility(alerte.isEmpty() ? View.GONE : View.VISIBLE);

        vue.findViewById(R.id.buttonNewCalculation).setOnClickListener(bouton ->
                getParentFragmentManager().beginTransaction()
                        .replace(R.id.contenu, new FormulaireImcFragment())
                        .commit());
    }
}
