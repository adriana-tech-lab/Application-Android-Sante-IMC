package com.example.santeimc.ui.formulaire;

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
import com.example.santeimc.core.validation.SaisieNaturelle;
import com.example.santeimc.data.compte.Session;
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
import com.example.santeimc.ui.commun.MessageErreur;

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
    private TextView erreurPoids;
    private TextView erreurDate;
    private TextView erreurTaille;
    private FormulaireDateNaissance dateNaissance;

    public FormulaireImcFragment() {
        super(R.layout.formulaire_imc);
    }

    @Override
    public void onViewCreated(@NonNull View vue, @Nullable Bundle etat) {
        champPoids = vue.findViewById(R.id.editWeight);
        champTaille = vue.findViewById(R.id.editHeight);
        choixSexe = vue.findViewById(R.id.radioGroupSex);
        erreurPoids = vue.findViewById(R.id.erreurPoids);
        erreurDate = vue.findViewById(R.id.erreurDate);
        erreurTaille = vue.findViewById(R.id.erreurTaille);

        // Contrôle pendant la frappe, puis contrôle complet quand on quitte le champ
        MessageErreur.surSaisie(champPoids, () -> controlerPoids(false));
        MessageErreur.surSaisie(champTaille, () -> controlerTaille(false));
        champPoids.setOnFocusChangeListener((v, focus) -> {
            if (!focus && champPoids.length() > 0) {
                controlerPoids(true);
            }
        });
        champTaille.setOnFocusChangeListener((v, focus) -> {
            if (!focus && champTaille.length() > 0) {
                controlerTaille(true);
            }
        });
        dateNaissance = new FormulaireDateNaissance(vue, this::controlerDate);

        vue.findViewById(R.id.buttonWeightMinus).setOnClickListener(
                b -> ajusterValeur(champPoids, -PAS_POIDS_KG, POIDS_MIN, POIDS_MAX, "%.1f"));
        vue.findViewById(R.id.buttonWeightPlus).setOnClickListener(
                b -> ajusterValeur(champPoids, PAS_POIDS_KG, POIDS_MIN, POIDS_MAX, "%.1f"));

        vue.findViewById(R.id.buttonHeightMinus).setOnClickListener(
                b -> ajusterValeur(champTaille, -PAS_TAILLE_M, TAILLE_MIN, TAILLE_MAX, "%.2f"));
        vue.findViewById(R.id.buttonHeightPlus).setOnClickListener(
                b -> ajusterValeur(champTaille, PAS_TAILLE_M, TAILLE_MIN, TAILLE_MAX, "%.2f"));

        vue.findViewById(R.id.buttonCalculate).setOnClickListener(bouton -> calculer());
    }

    private void ajusterValeur(
            EditText champ,
            double delta,
            double min,
            double max,
            String format
    ) {
        Double courant = ImcInputValidator.parseDecimal(champ.getText().toString());
        double valeur = courant == null ? min : courant + delta;
        valeur = Math.max(min, Math.min(max, valeur));
        champ.setText(String.format(Locale.FRANCE, format, valeur));
        champ.setSelection(champ.length());
    }

    private boolean controlerPoids(boolean terminee) {
        return MessageErreur.afficher(erreurPoids,
                SaisieNaturelle.erreurPoids(champPoids.getText().toString(), terminee));
    }

    private boolean controlerTaille(boolean terminee) {
        return MessageErreur.afficher(erreurTaille,
                SaisieNaturelle.erreurTaille(champTaille.getText().toString(), terminee));
    }

    private void controlerDate() {
        MessageErreur.afficher(erreurDate, dateNaissance.erreur(false));
    }

    private void calculer() {
        // Toutes les erreurs apparaissent en même temps, chacune au-dessus de son champ
        boolean correct = controlerPoids(true);
        correct &= controlerTaille(true);
        correct &= MessageErreur.afficher(erreurDate, dateNaissance.erreur(true));
        if (!correct) {
            return;
        }

        try {
            BirthDateAgeCalculator.Age age = dateNaissance.calculerAge();
            PersonProfile profil = new PersonProfile(
                    PersonAge.fromMonths(age.getYears() * 12 + age.getMonths()),
                    sexeChoisi()
            );

            ImcResult resultat = ImcResultFactory.create(
                    ImcInputValidator.parseDecimal(champPoids.getText().toString()),
                    ImcInputValidator.parseDecimal(champTaille.getText().toString()) * 100.0,
                    profil
            );

            if (!new Session(requireContext()).estInvite()) {
                new HistoriqueStockage(requireContext()).ajouter(MesureImc.depuis(resultat));
            }
            afficherResultat(resultat);

        } catch (IllegalArgumentException exception) {
            MessageErreur.afficher(erreurDate, exception.getMessage());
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
        String alerte = AlerteMedicale.message(
                resultat.getImc(), resultat.getAge().getTotalMonths());
        if (!new Session(requireContext()).estInvite()) {
            NotificationAlerteHelper.publier(
                    requireContext(),
                    String.format(Locale.FRANCE, "%s : IMC %.1f",
                            alerte.isEmpty() ? "Nouveau résultat" : "Alerte santé",
                            resultat.getImc()),
                    alerte.isEmpty() ? "Votre IMC est dans la plage de référence." : alerte);
        }
        getParentFragmentManager().beginTransaction()
                .replace(R.id.contenu, com.example.santeimc.ui.resultat.ResultatFragment.creer(
                        resultat.getDisplayedImc(), resultat.getInterpretation(), alerte))
                .commit();
    }
}
