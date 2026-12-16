package com.example.santeimc.ui.tableaudebord.historique;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageButton;
import android.widget.ListView;
import android.widget.TextView;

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

public class HistoriqueFragment extends Fragment {

    private final List<MesureImc> mesures = new ArrayList<>();
    private final SimpleDateFormat format = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.FRANCE);

    private HistoriqueStockage stockage;
    private GrapheEvolutionImcView graphe;
    private BaseAdapter adaptateur;

    public HistoriqueFragment() {
        super(R.layout.tableau_de_bord_historique);
    }

    @Override
    public void onViewCreated(@NonNull View vue, @Nullable Bundle etat) {
        stockage = new HistoriqueStockage(requireContext());
        graphe = vue.findViewById(R.id.grapheEvolutionImc);
        ListView liste = vue.findViewById(R.id.listeHistorique);
        liste.setEmptyView(vue.findViewById(R.id.texteHistoriqueVide));

        adaptateur = new BaseAdapter() {
            @Override
            public int getCount() {
                return mesures.size();
            }

            @Override
            public MesureImc getItem(int position) {
                return mesures.get(position);
            }

            @Override
            public long getItemId(int position) {
                return mesures.get(position).date;
            }

            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                View ligne = convertView;
                if (ligne == null) {
                    ligne = LayoutInflater.from(parent.getContext())
                            .inflate(R.layout.element_historique_imc, parent, false);
                }
                MesureImc mesure = getItem(position);
                TextView texte = ligne.findViewById(R.id.texteLigneHistorique);
                ImageButton poubelle = ligne.findViewById(R.id.boutonSupprimerMesure);

                texte.setText(String.format(
                        Locale.FRANCE,
                        "%s\nIMC %.1f | %.2f kg | %.2f m",
                        format.format(new Date(mesure.date)),
                        mesure.imc,
                        mesure.poidsKg,
                        mesure.tailleCm / 100.0));

                poubelle.setOnClickListener(b -> confirmerSuppression(mesure));
                return ligne;
            }
        };

        liste.setAdapter(adaptateur);
        recharger();
    }

    private void confirmerSuppression(MesureImc mesure) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Supprimer la mesure")
                .setMessage("Voulez-vous supprimer cette mesure d'IMC du "
                        + format.format(new Date(mesure.date)) + " ?")
                .setNegativeButton("Annuler", null)
                .setPositiveButton("Supprimer", (d, w) -> {
                    stockage.supprimerParDate(mesure.date);
                    recharger();
                })
                .show();
    }

    private void recharger() {
        mesures.clear();
        mesures.addAll(stockage.lister());
        graphe.definirMesures(mesures);
        graphe.setVisibility(mesures.isEmpty() ? View.GONE : View.VISIBLE);
        adaptateur.notifyDataSetChanged();
    }
}
