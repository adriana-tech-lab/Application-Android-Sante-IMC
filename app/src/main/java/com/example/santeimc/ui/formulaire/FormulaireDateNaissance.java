package com.example.santeimc.ui.formulaire;

import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;

import com.example.santeimc.R;
import com.example.santeimc.core.constants.AppConstants;
import com.example.santeimc.domain.age.BirthDateAgeCalculator;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

final class FormulaireDateNaissance {

    private static final String[] MOIS = {
            "Janvier", "Février", "Mars", "Avril", "Mai", "Juin",
            "Juillet", "Août", "Septembre", "Octobre", "Novembre", "Décembre"
    };

    private final MaterialAutoCompleteTextView champJour;
    private final MaterialAutoCompleteTextView champMois;
    private final MaterialAutoCompleteTextView champAnnee;
    private final FormulaireFiltreChiffresAdapter jours;
    private final FormulaireFiltreChiffresAdapter mois;
    private final Calendar aujourdhui = Calendar.getInstance(TimeZone.getTimeZone("Africa/Douala"));

    FormulaireDateNaissance(View racine, Runnable aChaqueChangement) {
        champJour = racine.findViewById(R.id.editBirthDay);
        champMois = racine.findViewById(R.id.editBirthMonth);
        champAnnee = racine.findViewById(R.id.editBirthYear);

        jours = new FormulaireFiltreChiffresAdapter(racine.getContext());
        mois = new FormulaireFiltreChiffresAdapter(racine.getContext());
        FormulaireFiltreChiffresAdapter annees = new FormulaireFiltreChiffresAdapter(racine.getContext());

        List<String> listeAnnees = new ArrayList<>();
        int anneeCourante = aujourdhui.get(Calendar.YEAR);
        for (int i = 0; i <= AppConstants.MAX_AGE_YEARS; i++) {
            listeAnnees.add(String.valueOf(anneeCourante - i));
        }
        annees.remplacer(listeAnnees);
        actualiserMois();
        actualiserJours();

        configurer(champJour, jours, aChaqueChangement);
        configurer(champMois, mois, () -> { actualiserJours(); aChaqueChangement.run(); });
        configurer(champAnnee, annees, () -> { actualiserMois(); actualiserJours(); aChaqueChangement.run(); });
    }

    private void configurer(MaterialAutoCompleteTextView champ, FormulaireFiltreChiffresAdapter adaptateur, Runnable action) {
        champ.setAdapter(adaptateur);
        champ.setThreshold(0);
        champ.setOnClickListener(vue -> ouvrirListe(champ, adaptateur));
        View.OnFocusChangeListener ancien = champ.getOnFocusChangeListener();
        champ.setOnFocusChangeListener((vue, aLeFocus) -> {
            if (ancien != null) {
                ancien.onFocusChange(vue, aLeFocus);
            }
            if (aLeFocus) {
                ouvrirListe(champ, adaptateur);
            }
        });
        champ.setOnItemClickListener((parent, vue, position, id) -> {
            adaptateur.reinitialiser();
            action.run();
        });
        champ.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence t, int d, int n, int a) {}
            @Override public void onTextChanged(CharSequence t, int d, int a, int n) {}
            @Override public void afterTextChanged(Editable editable) {
                if (editable.length() == 0) {
                    adaptateur.reinitialiser();
                } else {
                    adaptateur.getFilter().filter(editable.toString());
                    if (champ.hasFocus() && !champ.isPopupShowing()) {
                        champ.showDropDown();
                    }
                }
                action.run();
            }
        });
    }

    private void ouvrirListe(MaterialAutoCompleteTextView champ, FormulaireFiltreChiffresAdapter adaptateur) {
        champ.post(() -> {
            // Champ déjà rempli : on propose de nouveau toute la liste
            if (lire(champ) > 0) {
                adaptateur.reinitialiser();
            } else {
                adaptateur.getFilter().filter(champ.getText());
            }
            champ.showDropDown();
        });
    }

    private void actualiserMois() {
        int maximum = annee() == aujourdhui.get(Calendar.YEAR) ? aujourdhui.get(Calendar.MONTH) + 1 : 12;
        List<String> liste = new ArrayList<>();
        for (int i = 0; i < maximum; i++) {
            liste.add(MOIS[i]);
        }
        mois.remplacer(liste);
    }

    private void actualiserJours() {
        int moisChoisi = lire(champMois);
        int anneeChoisie = annee();
        int maximum = 31;
        if (moisChoisi >= 1 && moisChoisi <= 12) {
            maximum = new GregorianCalendar(anneeChoisie > 0 ? anneeChoisie : 2000, moisChoisi - 1, 1)
                    .getActualMaximum(Calendar.DAY_OF_MONTH);
            if (anneeChoisie == aujourdhui.get(Calendar.YEAR) && moisChoisi == aujourdhui.get(Calendar.MONTH) + 1) {
                maximum = aujourdhui.get(Calendar.DAY_OF_MONTH);
            }
        }
        List<String> liste = new ArrayList<>();
        for (int i = 1; i <= maximum; i++) {
            liste.add(String.format(Locale.ROOT, "%02d", i));
        }
        jours.remplacer(liste);
    }

    boolean estComplete() {
        return lire(champJour) > 0 && lire(champMois) > 0 && annee() > 0;
    }

    BirthDateAgeCalculator.Age calculerAge() {
        return BirthDateAgeCalculator.calculate(lire(champJour), lire(champMois), annee(), new Date());
    }

    /** Message à afficher au-dessus de la date, ou null. */
    String erreur(boolean terminee) {
        String jour = champJour.getText().toString().trim();
        String annee = champAnnee.getText().toString().trim();
        String incorrecte = "Date incorrecte, veuillez réessayer s'il vous plaît.";

        if (!jour.isEmpty() && (lire(champJour) < 1 || lire(champJour) > 31)) {
            return incorrecte + " Le jour va de 1 à 31.";
        }
        if (annee.length() >= 4) {
            int ecart = aujourdhui.get(Calendar.YEAR) - lire(champAnnee);
            if (annee.length() > 4 || ecart < 0 || ecart > AppConstants.MAX_AGE_YEARS) {
                return incorrecte + " Vérifiez l'année.";
            }
        }
        if (!estComplete()) {
            return terminee ? "Veuillez renseigner votre date de naissance complète." : null;
        }
        try {
            calculerAge();
            return null;
        } catch (IllegalArgumentException exception) {
            return incorrecte + " " + exception.getMessage();
        }
    }

    View champAFocaliser() {
        int jour = lire(champJour);
        int moisChoisi = lire(champMois);
        if (jour < 1 || jour > 31) return champJour;
        if (moisChoisi < 1 || moisChoisi > 12) return champMois;
        return annee() > 0 ? champJour : champAnnee;
    }

    private int annee() {
        return champAnnee.getText().toString().trim().length() == 4 ? lire(champAnnee) : -1;
    }

    private static int lire(MaterialAutoCompleteTextView champ) {
        String valeur = champ.getText().toString().trim();
        for (int i = 0; i < MOIS.length; i++) {
            if (MOIS[i].equalsIgnoreCase(valeur)) {
                return i + 1;
            }
        }
        try {
            return Integer.parseInt(valeur);
        } catch (NumberFormatException exception) {
            return -1;
        }
    }
}
