package com.example.santeimc.ui.tableaudebord.historique;

import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.BaseAdapter;
import android.widget.ImageButton;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.santeimc.R;
import com.example.santeimc.data.historique.HistoriqueStockage;
import com.example.santeimc.data.historique.MesureImc;
import com.example.santeimc.data.profil.ProfilStockage;
import com.example.santeimc.ui.tableaudebord.bilan.BilanPdf;
import com.example.santeimc.domain.historique.HistoriqueFiltre;
import com.example.santeimc.domain.historique.HistoriqueStatistiques;

import java.io.IOException;
import java.io.OutputStream;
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
    private final HistoriqueFiltre filtre = new HistoriqueFiltre();
    private TextView statistiques;
    private TextView texteVide;

    private View boutonBilan;

    private final ActivityResultLauncher<String> choixFichier = registerForActivityResult(
            new ActivityResultContracts.CreateDocument("application/pdf"), this::enregistrerBilan);

    public HistoriqueFragment() {
        super(R.layout.tableau_de_bord_historique);
    }

    @Override
    public void onViewCreated(@NonNull View vue, @Nullable Bundle etat) {
        stockage = new HistoriqueStockage(requireContext());
        graphe = vue.findViewById(R.id.grapheEvolutionImc);
        ListView liste = vue.findViewById(R.id.listeHistorique);
        texteVide = vue.findViewById(R.id.texteHistoriqueVide);
        statistiques = vue.findViewById(R.id.texteStatistiques);
        liste.setEmptyView(texteVide);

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
        configurerRecherche(vue);
        boutonBilan = vue.findViewById(R.id.boutonBilanPdf);
        boutonBilan.setOnClickListener(b -> {
            try {
                choixFichier.launch("bilan-sante-imc.pdf");
            } catch (ActivityNotFoundException exception) {
                Toast.makeText(requireContext(), R.string.bilan_erreur, Toast.LENGTH_LONG).show();
            }
        });
        recharger();
    }

    private void configurerRecherche(View vue) {
        EditText recherche = vue.findViewById(R.id.champRechercheHistorique);
        recherche.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence t, int d, int n, int a) {}
            @Override public void onTextChanged(CharSequence t, int d, int a, int n) {}
            @Override public void afterTextChanged(Editable saisie) {
                filtre.texte(saisie.toString());
                recharger();
            }
        });

        Spinner tri = vue.findViewById(R.id.choixTriHistorique);
        ArrayAdapter<CharSequence> choix = ArrayAdapter.createFromResource(requireContext(),
                R.array.historique_tris, android.R.layout.simple_spinner_item);
        choix.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        tri.setAdapter(choix);
        tri.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View v, int position, long id) {
                filtre.tri(HistoriqueFiltre.Tri.values()[position]);
                recharger();
            }

            @Override public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void enregistrerBilan(Uri destination) {
        if (destination == null || graphe == null) {
            return;
        }
        int message = R.string.bilan_enregistre;
        try (OutputStream sortie = requireContext().getContentResolver().openOutputStream(destination)) {
            BilanPdf.ecrire(sortie,
                    new ProfilStockage(requireContext()).lire(ProfilStockage.NOM),
                    stockage.lister(), graphe);
        } catch (IOException | SecurityException exception) {
            message = R.string.bilan_erreur;
        }
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();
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
        List<MesureImc> toutes = stockage.lister();
        mesures.clear();
        mesures.addAll(filtre.appliquer(toutes));
        graphe.definirMesures(toutes);
        graphe.setVisibility(toutes.isEmpty() ? View.GONE : View.VISIBLE);
        boutonBilan.setVisibility(toutes.isEmpty() ? View.GONE : View.VISIBLE);
        texteVide.setText(toutes.isEmpty()
                ? R.string.aucune_mesure : R.string.historique_aucun_resultat);
        afficherStatistiques(HistoriqueStatistiques.calculer(mesures));
        adaptateur.notifyDataSetChanged();
    }

    private void afficherStatistiques(HistoriqueStatistiques stats) {
        if (stats.estVide()) {
            statistiques.setVisibility(View.GONE);
            return;
        }
        String tendance;
        switch (stats.tendance) {
            case HAUSSE:
                tendance = "en hausse";
                break;
            case BAISSE:
                tendance = "en baisse";
                break;
            case STABLE:
                tendance = "stable";
                break;
            default:
                tendance = "à confirmer";
        }
        statistiques.setVisibility(View.VISIBLE);
        statistiques.setText(String.format(
                Locale.FRANCE,
                "%d mesure(s) · IMC moyen %.1f (min %.1f, max %.1f)\n"
                        + "Poids moyen %.1f kg · Tendance : %s",
                stats.nombre, stats.imcMoyen, stats.imcMin, stats.imcMax,
                stats.poidsMoyenKg, tendance));
    }
}
