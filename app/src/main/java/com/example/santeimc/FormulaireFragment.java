package com.example.santeimc;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import androidx.fragment.app.Fragment;

public class FormulaireFragment extends Fragment {

    EditText etPoids, etTaille, etAge;
    TextView tvErreur;
    Button btnCalculer;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_formulaire_imc, container, false);

        etPoids = view.findViewById(R.id.etPoids);
        etTaille = view.findViewById(R.id.etTaille);
        etAge = view.findViewById(R.id.etAge);
        tvErreur = view.findViewById(R.id.tvErreur);
        btnCalculer = view.findViewById(R.id.btnCalculer);

        btnCalculer.setOnClickListener(v -> validerEtCalculer());
        return view;
    }

    private void validerEtCalculer() {
        String poidsStr = etPoids.getText().toString().trim();
        String tailleStr = etTaille.getText().toString().trim();
        String ageStr = etAge.getText().toString().trim();

        if (poidsStr.isEmpty() || tailleStr.isEmpty() || ageStr.isEmpty()) {
            tvErreur.setText("Erreur : Remplis tous les champs !");
            return;
        }

        double poids = Double.parseDouble(poidsStr);
        double tailleCm = Double.parseDouble(tailleStr);
        int age = Integer.parseInt(ageStr);

        if (poids <= 0 || poids > 300) {
            tvErreur.setText("Erreur : Poids invalide (1 à 300 kg)");
            return;
        }
        if (tailleCm <= 50 || tailleCm > 250) {
            tvErreur.setText("Erreur : Taille invalide (50 à 250 cm)");
            return;
        }
        if (age <= 0 || age > 120) {
            tvErreur.setText("Erreur : Âge invalide");
            return;
        }

        tvErreur.setText("");
        double tailleM = tailleCm / 100.0;
        double imc = poids / (tailleM * tailleM);

        Bundle bundle = new Bundle();
        bundle.putDouble("IMC", imc);
        bundle.putDouble("POIDS", poids);
        bundle.putDouble("TAILLE", tailleCm);

        DashboardFragment dashboard = new DashboardFragment();
        dashboard.setArguments(bundle);

        getParentFragmentManager().beginTransaction()
                .replace(R.id.fragment_container, dashboard)
                .addToBackStack(null)
                .commit();
    }
}
