package com.example.santeimc.ui.formulaire;

import com.example.santeimc.core.formatting.MasqueDecimal;

import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.santeimc.R;
import com.example.santeimc.core.validation.ImcInputValidator;
import com.example.santeimc.data.historique.HistoriqueStockage;
import com.example.santeimc.data.historique.MesureImc;
import com.example.santeimc.domain.age.BirthDateAgeCalculator;
import com.example.santeimc.domain.conseils.AlerteMedicale;
import com.example.santeimc.domain.conseils.NotificationAlerteHelper;
import com.example.santeimc.domain.model.GrowthReferenceSex;
import com.example.santeimc.domain.model.ImcResult;
import com.example.santeimc.domain.model.ImcResultFactory;
import com.example.santeimc.domain.model.PersonAge;
import com.example.santeimc.domain.model.PersonProfile;

import java.util.Locale;

public class FormulaireImcFragment extends Fragment {

    private static final double PAS_POIDS_KG = 0.50;
    private static final double PAS_TAILLE_M = 0.01;
    private static final double POIDS_MIN = 0.10;
    private static final double POIDS_MAX = 999.99;
    private static final double TAILLE_MIN = 0.30;
    private static final double TAILLE_MAX = 3.00;

    private EditText champPoids;
    private EditText champTaille;
    private RadioGroup choixSexe;
    private TextView texteErreur;
    private TextView texteImc;
    private TextView texteInterpretation;
    private TextView texteAlerte;
    private View carteResultat;
    private FormulaireDateNaissance dateNaissance;

    public FormulaireImcFragment() {
        super(R.layout.formulaire_imc);
    }

    @Override
    public void onViewCreated(@NonNull View vue, @Nullable Bundle etat) {
        champPoids = vue.findViewById(R.id.editWeight);
        champTaille = vue.findViewById(R.id.editHeight);
        choixSexe = vue.findViewById(R.id.radioGroupSex);
        texteErreur = vue.findViewById(R.id.textError);
        texteImc = vue.findViewById(R.id.textImcValue);
        texteInterpretation = vue.findViewById(R.id.textInterpretation);
        texteAlerte = vue.findViewById(R.id.textAlerte);
        carteResultat = vue.findViewById(R.id.cardResult);

        FormulaireMasqueSaisie.appliquer(champPoids, 5);
        FormulaireMasqueSaisie.appliquer(champTaille, 3);
        dateNaissance = new FormulaireDateNaissance(vue, this::controlerDate);

        vue.findViewById(R.id.buttonWeightMinus).setOnClickListener(
                b -> ajusterValeur(champPoids, -PAS_POIDS_KG, POIDS_MIN, POIDS_MAX, 5, "%.2f"));
        vue.findViewById(R.id.buttonWeightPlus).setOnClickListener(
                b -> ajusterValeur(champPoids, PAS_POIDS_KG, POIDS_MIN, POIDS_MAX, 5, "%.2f"));

        vue.findViewById(R.id.buttonHeightMinus).setOnClickListener(
                b -> ajusterValeur(champTaille, -PAS_TAILLE_M, TAILLE_MIN, TAILLE_MAX, 3, "%.2f"));
        vue.findViewById(R.id.buttonHeightPlus).setOnClickListener(
                b -> ajusterValeur(champTaille, PAS_TAILLE_M, TAILLE_MIN, TAILLE_MAX, 3, "%.2f"));

        vue.findViewById(R.id.buttonCalculate).setOnClickListener(bouton -> calculer());
    }

    private void ajusterValeur(
            EditText champ,
            double delta,
            double min,
            double max,
            int nombreChiffres,
            String format
    ) {
        Double courant = ImcInputValidator.parseDecimal(champ.getText().toString());
        double valeur = courant == null ? min : courant + delta;
        if (valeur < min) {
            valeur = min;
        } else if (valeur > max) {
            valeur = max;
        }
        String brut = String.format(Locale.ROOT, format, valeur)
                .replace(".", "")
                .replace(",", "");
        champ.setText(MasqueDecimal.formater(brut, nombreChiffres));
        champ.setSelection(champ.length());
    }

    private void controlerDate() {
        carteResultat.setVisibility(View.GONE);
        texteErreur.setVisibility(View.GONE);

        if (dateNaissance.estComplete()) {
            try {
                dateNaissance.calculerAge();
            } catch (IllegalArgumentException exception) {
                texteErreur.setText(exception.getMessage());
                texteErreur.setVisibility(View.VISIBLE);
            }
        }
    }

    private void calculer() {
        String poidsSaisi = champPoids.getText().toString();
        String tailleSaisie = champTaille.getText().toString();

        String erreur = ImcInputValidator.validateWeight(poidsSaisi);
        if (erreur != null) {
            afficherErreur(erreur, champPoids);
            return;
        }

        erreur = ImcInputValidator.validateHeight(tailleSaisie);
        if (erreur != null) {
            afficherErreur(erreur, champTaille);
            return;
        }

        if (!dateNaissance.estComplete()) {
            afficherErreur(
                    getString(R.string.birth_date_required),
                    dateNaissance.champAFocaliser()
            );
            return;
        }

        try {
            BirthDateAgeCalculator.Age age = dateNaissance.calculerAge();
            PersonProfile profil = new PersonProfile(
                    PersonAge.fromMonths(age.getYears() * 12 + age.getMonths()),
                    sexeChoisi()
            );

            ImcResult resultat = ImcResultFactory.create(
                    ImcInputValidator.parseDecimal(poidsSaisi),
                    ImcInputValidator.parseDecimal(tailleSaisie) * 100.0,
                    profil
            );

            afficherResultat(resultat);
            new HistoriqueStockage(requireContext()).ajouter(MesureImc.depuis(resultat));

        } catch (IllegalArgumentException exception) {
            afficherErreur(exception.getMessage(), dateNaissance.champAFocaliser());
        }
    }

    private GrowthReferenceSex sexeChoisi() {
        int id = choixSexe.getCheckedRadioButtonId();
        if (id == R.id.radioFemale) {
            return GrowthReferenceSex.FEMALE;
        }
        if (id == R.id.radioMale) {
            return GrowthReferenceSex.MALE;
        }
        return GrowthReferenceSex.NOT_SPECIFIED;
    }

    private void afficherResultat(ImcResult resultat) {
        texteErreur.setVisibility(View.GONE);
        texteImc.setText(getString(R.string.imc_value_format, resultat.getDisplayedImc()));
        texteInterpretation.setText(resultat.getInterpretation());

        String alerte = AlerteMedicale.message(
                resultat.getImc(), resultat.getAge().getTotalMonths());
        texteAlerte.setText(alerte);
        texteAlerte.setVisibility(alerte.isEmpty() ? View.GONE : View.VISIBLE);

        carteResultat.setVisibility(View.VISIBLE);
        NotificationAlerteHelper.enregistrerEtNotifierSiBesoin(
                requireContext(), alerte, resultat.getImc());
    }

    private void afficherErreur(String message, View champ) {
        texteErreur.setText(message);
        texteErreur.setVisibility(View.VISIBLE);
        carteResultat.setVisibility(View.GONE);
        champ.requestFocus();
    }
}
