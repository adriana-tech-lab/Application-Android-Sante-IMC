package com.example.santeimc;
 
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.fragment.app.Fragment;
import java.text.DecimalFormat;
 
public class DashboardFragment extends Fragment {
 
    TextView tvResultatIMC, tvCategorie, tvConseil;
    Button btnNouveauCalcul;
 
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_dashboard, container, false);
 
        tvResultatIMC = view.findViewById(R.id.tvResultatIMC);
        tvCategorie = view.findViewById(R.id.tvCategorie);
        tvConseil = view.findViewById(R.id.tvConseil);
        btnNouveauCalcul = view.findViewById(R.id.btnNouveauCalcul);
 
        if (getArguments() != null) {
            double imc = getArguments().getDouble("IMC", 0);
            afficherResultat(imc);
        }
 
        btnNouveauCalcul.setOnClickListener(v -> {
            getParentFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container, new FormulaireFragment())
                    .commit();
        });
        return view;
    }
 
    private void afficherResultat(double imc) {
        DecimalFormat df = new DecimalFormat("0.0");
        tvResultatIMC.setText("IMC : " + df.format(imc));
 
        String categorie, conseil;
        if (imc < 18.5) {
            categorie = "Insuffisance pondérale";
            conseil = "Pense à manger équilibré et consulte un médecin.";
        } else if (imc < 25) {
            categorie = "Poids normal";
            conseil = "Bravo ! Continue comme ça.";
        } else if (imc < 30) {
            categorie = "Surpoids";
            conseil = "Essaie de bouger plus et de réduire les aliments gras.";
        } else {
            categorie = "Obésité";
            conseil = "Il est conseillé de consulter un professionnel de santé.";
        }
 
        tvCategorie.setText("Catégorie : " + categorie);
        tvConseil.setText("Conseil : " + conseil);
    }
}