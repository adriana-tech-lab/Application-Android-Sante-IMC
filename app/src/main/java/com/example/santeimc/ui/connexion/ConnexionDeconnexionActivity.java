package com.example.santeimc.ui.connexion;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.example.santeimc.R;
import com.example.santeimc.data.profil.ProfilStockage;
import com.example.santeimc.ui.tableaudebord.TableauDeBordActivity;

/** Écran provisoire, à remplacer par l'écran de connexion du groupe. */
public class ConnexionDeconnexionActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle etat) {
        super.onCreate(etat);
        setContentView(R.layout.connexion_deconnexion);

        findViewById(R.id.boutonReconnexion).setOnClickListener(vue -> {
            new ProfilStockage(this).definirDeconnecte(false);
            startActivity(new Intent(this, TableauDeBordActivity.class));
            finish();
        });
    }
}
