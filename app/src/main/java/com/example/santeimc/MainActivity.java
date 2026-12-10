package com.example.santeimc;

import android.text.TextWatcher;
import android.text.Editable;
import android.os.Bundle;
import android.view.View;
import android.widget.RadioGroup;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.santeimc.domain.age.BirthDateAgeCalculator;
import com.example.santeimc.domain.model.GrowthReferenceSex;
import com.example.santeimc.domain.model.ImcResult;
import com.example.santeimc.domain.model.ImcResultFactory;
import com.example.santeimc.domain.model.PersonAge;
import com.example.santeimc.domain.model.PersonProfile;
import com.example.santeimc.core.validation.ImcInputValidator;
import com.google.android.material.textfield.TextInputEditText;

import java.util.Date;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private TextInputEditText editWeight;
    private TextInputEditText editHeight;
    private TextInputEditText editBirthDate;

    private RadioGroup radioGroupSex;

    private TextView textError;
    private TextView textImcValue;
    private TextView textInterpretation;

    private View cardResult;

    private int birthDay = -1;
    private int birthMonth = -1;
    private int birthYear = -1;
    private int birthDateDigitCount = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_main);

        View mainView = findViewById(R.id.main);

        ViewCompat.setOnApplyWindowInsetsListener(mainView, (v, insets) -> {
            Insets systemBars = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars()
            );

            v.setPadding(
                    systemBars.left,
                    systemBars.top,
                    systemBars.right,
                    systemBars.bottom
            );

            return insets;
        });

        initializeViews();

        findViewById(R.id.buttonCalculate).setOnClickListener(
                view -> calculateImc()
        );
    }

    private void initializeViews() {

        editWeight = findViewById(R.id.editWeight);
        editHeight = findViewById(R.id.editHeight);
        editBirthDate = findViewById(R.id.editBirthDate);

        radioGroupSex = findViewById(R.id.radioGroupSex);

        textError = findViewById(R.id.textError);
        textImcValue = findViewById(R.id.textImcValue);
        textInterpretation = findViewById(R.id.textInterpretation);

        cardResult = findViewById(R.id.cardResult);

        configureMaskedInput(editWeight, true);
        configureMaskedInput(editHeight, false);
        configureDateMaskedInput();
    }


    private void configureMaskedInput(TextInputEditText field, boolean weight) {
        final int digitCount = weight ? 5 : 3;
        final String initialMask = weight ? "000,00" : "0,00";
        final StringBuilder enteredDigits = new StringBuilder();
        final boolean[] internalChange = {false};
        final String[] previousText = {initialMask};

        field.setText(initialMask);
        field.setSelection(field.length());

        field.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence text, int start, int count, int after) {
                if (!internalChange[0]) {
                    previousText[0] = text.toString();
                }
            }

            @Override
            public void onTextChanged(CharSequence text, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable editable) {
                if (internalChange[0]) {
                    return;
                }

                String oldText = previousText[0];
                String newText = editable.toString();

                if (newText.length() > oldText.length()) {
                    int prefix = 0;
                    while (prefix < oldText.length()
                            && prefix < newText.length()
                            && oldText.charAt(prefix) == newText.charAt(prefix)) {
                        prefix++;
                    }

                    int oldEnd = oldText.length();
                    int newEnd = newText.length();

                    while (oldEnd > prefix && newEnd > prefix
                            && oldText.charAt(oldEnd - 1) == newText.charAt(newEnd - 1)) {
                        oldEnd--;
                        newEnd--;
                    }

                    String inserted = newText.substring(prefix, newEnd);
                    for (int i = 0; i < inserted.length(); i++) {
                        char character = inserted.charAt(i);
                        if (Character.isDigit(character)
                                && enteredDigits.length() < digitCount) {
                            enteredDigits.append(character);
                        }
                    }
                } else if (newText.length() < oldText.length()) {
                    int removed = oldText.length() - newText.length();
                    int remaining = Math.max(0, enteredDigits.length() - removed);
                    enteredDigits.setLength(remaining);
                }

                String digits = enteredDigits.toString();
                String padded = String.format(
                        Locale.ROOT,
                        "%1$" + digitCount + "s",
                        digits
                ).replace(' ', '0');

                String formatted = weight
                        ? padded.substring(0, 3) + "," + padded.substring(3)
                        : padded.substring(0, 1) + "," + padded.substring(1);

                internalChange[0] = true;
                field.setText(formatted);
                field.setSelection(field.length());
                internalChange[0] = false;
                previousText[0] = formatted;
            }
        });
    }


    private void configureDateMaskedInput() {
        final StringBuilder enteredDigits = new StringBuilder();
        final boolean[] internalChange = {false};
        final String[] previousText = {"00/00/0000"};

        editBirthDate.setInputType(
                android.text.InputType.TYPE_CLASS_NUMBER
        );
        editBirthDate.setText("00/00/0000");
        editBirthDate.setSelection(editBirthDate.length());

        editBirthDate.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(
                    CharSequence text, int start, int count, int after
            ) {
                if (!internalChange[0]) {
                    previousText[0] = text.toString();
                }
            }

            @Override
            public void onTextChanged(
                    CharSequence text, int start, int before, int count
            ) {
            }

            @Override
            public void afterTextChanged(Editable editable) {
                if (internalChange[0]) {
                    return;
                }

                String oldText = previousText[0];
                String newText = editable.toString();

                if (newText.length() > oldText.length()) {
                    int prefix = 0;

                    while (prefix < oldText.length()
                            && prefix < newText.length()
                            && oldText.charAt(prefix) == newText.charAt(prefix)) {
                        prefix++;
                    }

                    int oldEnd = oldText.length();
                    int newEnd = newText.length();

                    while (oldEnd > prefix && newEnd > prefix
                            && oldText.charAt(oldEnd - 1)
                            == newText.charAt(newEnd - 1)) {
                        oldEnd--;
                        newEnd--;
                    }

                    String inserted = newText.substring(prefix, newEnd);

                    for (int i = 0; i < inserted.length(); i++) {
                        char c = inserted.charAt(i);

                        if (Character.isDigit(c)
                                && enteredDigits.length() < 8) {
                            enteredDigits.append(c);
                        }
                    }

                } else if (newText.length() < oldText.length()) {
                    int removed = oldText.length() - newText.length();
                    int remaining = Math.max(
                            0,
                            enteredDigits.length() - removed
                    );
                    enteredDigits.setLength(remaining);
                }

                String digits = enteredDigits.toString();
                String completed = digits + "00000000".substring(digits.length());

                String formatted =
                        completed.substring(0, 2) + "/"
                        + completed.substring(2, 4) + "/"
                        + completed.substring(4, 8);

                birthDateDigitCount = enteredDigits.length();

                if (birthDateDigitCount == 8) {
                    birthDay = Integer.parseInt(completed.substring(0, 2));
                    birthMonth = Integer.parseInt(completed.substring(2, 4));
                    birthYear = Integer.parseInt(completed.substring(4, 8));
                } else {
                    birthDay = -1;
                    birthMonth = -1;
                    birthYear = -1;
                }

                internalChange[0] = true;
                editBirthDate.setText(formatted);
                editBirthDate.setSelection(editBirthDate.length());
                internalChange[0] = false;

                previousText[0] = formatted;

                textError.setVisibility(View.GONE);
                cardResult.setVisibility(View.GONE);
            }
        });
    }

    private void calculateImc() {

        String weightInput = getInput(editWeight);
        String heightInput = getInput(editHeight);

        // Vérification du poids
        String error = ImcInputValidator.validateWeight(weightInput);

        if (error != null) {
            showError(error, editWeight);
            return;
        }

        // Validation de la taille saisie en mètres
        error = ImcInputValidator.validateHeight(heightInput);
        if (error != null) {
            showError(error, editHeight);
            return;
        }

        // Conversion des mètres en centimètres pour le calcul
        double heightMeters = ImcInputValidator.parseDecimal(heightInput);
        double heightCm = heightMeters * 100.0;

        // Vérification de la date de naissance
        if (birthDateDigitCount != 8) {
            showError(
                    getString(R.string.birth_date_required),
                    editBirthDate
            );
            return;
        }

        try {

            // La date saisie est vérifiée avec le calendrier de Douala.
            BirthDateAgeCalculator.Age calculatedAge =
                    BirthDateAgeCalculator.calculate(
                            birthDay,
                            birthMonth,
                            birthYear,
                            new Date()
                    );

            int totalMonths =
                    calculatedAge.getYears() * 12
                            + calculatedAge.getMonths();

            PersonAge age = PersonAge.fromMonths(totalMonths);

            // Conversion du poids
            double weight = ImcInputValidator.parseDecimal(weightInput);

            // Récupération du sexe de référence
            GrowthReferenceSex referenceSex = getSelectedSex();

            // Création du profil
            PersonProfile profile = new PersonProfile(
                    age,
                    referenceSex
            );

            // Calcul de l'IMC
            ImcResult result = ImcResultFactory.create(
                    weight,
                    heightCm,
                    profile
            );

            displayResult(result);

        } catch (IllegalArgumentException exception) {

            String message = exception.getMessage();

            showError(
                    message == null
                            ? getString(R.string.invalid_input)
                            : message,
                    editBirthDate
            );
        }
    }

    private String getInput(TextInputEditText field) {

        return field.getText() == null
                ? ""
                : field.getText().toString();
    }

    private GrowthReferenceSex getSelectedSex() {

        int selectedId = radioGroupSex.getCheckedRadioButtonId();

        if (selectedId == R.id.radioFemale) {
            return GrowthReferenceSex.FEMALE;
        }

        if (selectedId == R.id.radioMale) {
            return GrowthReferenceSex.MALE;
        }

        return GrowthReferenceSex.NOT_SPECIFIED;
    }

    private void displayResult(ImcResult result) {

        textError.setVisibility(View.GONE);

        textImcValue.setText(
                getString(
                        R.string.imc_value_format,
                        result.getDisplayedImc()
                )
        );

        textInterpretation.setText(result.getInterpretation());

        cardResult.setVisibility(View.VISIBLE);
    }

    private void showError(
            String message,
            TextInputEditText field
    ) {

        textError.setText(message);
        textError.setVisibility(View.VISIBLE);

        cardResult.setVisibility(View.GONE);

        field.requestFocus();
    }
}