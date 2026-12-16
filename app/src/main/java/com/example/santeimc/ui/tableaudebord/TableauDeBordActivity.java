package com.example.santeimc.ui.tableaudebord;

import android.content.Intent;
import android.Manifest;
import android.app.AlertDialog;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;

import androidx.activity.OnBackPressedCallback;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.core.content.ContextCompat;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.GravityCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;

import com.example.santeimc.R;
import com.example.santeimc.domain.conseils.NotificationAlerteHelper;
import com.example.santeimc.data.profil.ProfilStockage;
import com.example.santeimc.ui.connexion.ConnexionDeconnexionActivity;
import com.example.santeimc.ui.formulaire.FormulaireImcFragment;
import com.example.santeimc.ui.tableaudebord.conseils.ConseilsFragment;
import com.example.santeimc.ui.tableaudebord.donnees.DonneesFragment;
import com.example.santeimc.ui.tableaudebord.historique.HistoriqueFragment;
import com.example.santeimc.ui.tableaudebord.profil.ProfilFragment;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.navigation.NavigationView;

/** Écran principal : header, menu latéral, contenu et footer. */
public class TableauDeBordActivity extends AppCompatActivity {

    private static final String CLE_TITRE = "titre";

    private DrawerLayout tiroir;
    private MaterialToolbar entete;

    @Override
    protected void onCreate(Bundle etat) {
        super.onCreate(etat);

        if (new ProfilStockage(this).estDeconnecte()) {
            ouvrirDeconnexion();
            return;
        }

        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.tableau_de_bord_activite);

        tiroir = findViewById(R.id.tiroir);
        entete = findViewById(R.id.entete);
        configurerMarges(findViewById(R.id.zonePrincipale));

        entete.setNavigationOnClickListener(vue -> tiroir.openDrawer(GravityCompat.START));
        entete.getMenu().clear();
        entete.getMenu().add(0, 9001, 0, "Alertes")
                .setIcon(android.R.drawable.ic_popup_reminder)
                .setShowAsAction(MenuItem.SHOW_AS_ACTION_ALWAYS);
        entete.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == 9001) {
                String derniere = NotificationAlerteHelper.lireDerniereAlerte(this);
                new AlertDialog.Builder(this)
                        .setTitle("Dernière alerte médicale")
                        .setMessage(derniere.isEmpty() ? "Aucune alerte enregistrée." : derniere)
                        .setPositiveButton("OK", null)
                        .show();
                return true;
            }
            return false;
        });
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), ok -> {})
                    .launch(Manifest.permission.POST_NOTIFICATIONS);
        }

        NavigationView menu = findViewById(R.id.menuLateral);
        // Le défilement s'arrête net sur « Déconnexion »
        menu.getChildAt(0).setOverScrollMode(View.OVER_SCROLL_NEVER);
        menu.setNavigationItemSelectedListener(this::choisirSection);

        // Le bouton retour ne fait pas quitter la session
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (tiroir.isDrawerOpen(GravityCompat.START)) {
                    tiroir.closeDrawer(GravityCompat.START);
                } else {
                    moveTaskToBack(true);
                }
            }
        });

        if (etat == null) {
            menu.setCheckedItem(R.id.menuFormulaire);
            afficher(new FormulaireImcFragment(), getString(R.string.menu_formulaire));
        } else {
            entete.setTitle(etat.getCharSequence(CLE_TITRE));
        }

        TextView nom = menu.getHeaderView(0).findViewById(R.id.texteNomMenu);
        String nomEnregistre = new ProfilStockage(this).lire(ProfilStockage.NOM);
        if (!nomEnregistre.isEmpty()) {
            nom.setText(nomEnregistre);
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle etat) {
        super.onSaveInstanceState(etat);
        if (entete != null) {
            etat.putCharSequence(CLE_TITRE, entete.getTitle());
        }
    }

    private boolean choisirSection(MenuItem element) {
        int id = element.getItemId();
        tiroir.closeDrawer(GravityCompat.START);

        if (id == R.id.menuDeconnexion) {
            new ProfilStockage(this).definirDeconnecte(true);
            ouvrirDeconnexion();
            return false;
        }

        Fragment section;
        if (id == R.id.menuProfil) {
            section = new ProfilFragment();
        } else if (id == R.id.menuDonnees) {
            section = new DonneesFragment();
        } else if (id == R.id.menuConseils) {
            section = new ConseilsFragment();
        } else if (id == R.id.menuHistorique) {
            section = new HistoriqueFragment();
        } else {
            section = new FormulaireImcFragment();
        }

        afficher(section, String.valueOf(element.getTitle()));
        return true;
    }

    private void afficher(Fragment section, String titre) {
        entete.setTitle(titre);
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.contenu, section)
                .commit();
    }

    private void ouvrirDeconnexion() {
        Intent intention = new Intent(this, ConnexionDeconnexionActivity.class);
        intention.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intention);
        finish();
    }

    private void configurerMarges(View zone) {
        ViewCompat.setOnApplyWindowInsetsListener(zone, (vue, marges) -> {
            Insets barres = marges.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime());
            vue.setPadding(barres.left, barres.top, barres.right, barres.bottom);
            return marges;
        });
    }
}
