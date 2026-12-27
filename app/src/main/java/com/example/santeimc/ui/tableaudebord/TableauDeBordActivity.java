package com.example.santeimc.ui.tableaudebord;

import android.content.Intent;
import android.Manifest;
import android.graphics.BitmapFactory;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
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
import androidx.fragment.app.FragmentManager;

import com.example.santeimc.R;
import com.example.santeimc.domain.conseils.NotificationAlerteHelper;
import com.example.santeimc.data.compte.Authentification;
import com.example.santeimc.data.compte.CompteDepot;
import com.example.santeimc.data.compte.Session;
import com.example.santeimc.data.notification.NotificationDepot;
import com.example.santeimc.data.profil.ProfilStockage;
import com.example.santeimc.ui.commun.CadreTelephone;
import com.example.santeimc.ui.connexion.ConnexionDeconnexionActivity;
import com.example.santeimc.ui.formulaire.FormulaireImcFragment;
import com.example.santeimc.ui.tableaudebord.conseils.ConseilsFragment;
import com.example.santeimc.ui.tableaudebord.donnees.DonneesFragment;
import com.example.santeimc.ui.tableaudebord.historique.HistoriqueFragment;
import com.example.santeimc.ui.tableaudebord.notifications.NotificationsFragment;
import com.example.santeimc.ui.tableaudebord.profil.ProfilFragment;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.navigation.NavigationView;

import java.io.File;

/** Écran principal : header, menu latéral, contenu et footer. */
public class TableauDeBordActivity extends AppCompatActivity {

    private static final String CLE_TITRE = "titre";
    private static final int ID_CLOCHE = 9001;

    private DrawerLayout tiroir;
    private MaterialToolbar entete;

    @Override
    protected void onCreate(Bundle etat) {
        super.onCreate(etat);

        Session session = new Session(this);
        boolean compteValide = session.estConnecte()
                && new CompteDepot(this).existe(session.utilisateurId())
                && new Authentification().estConnecte();
        if (!session.estInvite() && !compteValide) {
            ouvrirDeconnexion();
            return;
        }

        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.tableau_de_bord_activite);
        CadreTelephone.appliquer(this);

        tiroir = findViewById(R.id.tiroir);
        entete = findViewById(R.id.entete);
        configurerMarges(findViewById(R.id.zonePrincipale));

        entete.setNavigationOnClickListener(vue -> tiroir.openDrawer(GravityCompat.START));
        entete.getMenu().clear();
        entete.getMenu().add(0, ID_CLOCHE, 0, R.string.menu_notifications)
                .setIcon(R.drawable.icone_notification)
                .setShowAsAction(MenuItem.SHOW_AS_ACTION_ALWAYS);
        entete.setOnMenuItemClickListener(item -> {
            ouvrirNotifications();
            return true;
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
        if (session.estInvite()) {
            // L'invité n'a ni profil ni données enregistrées
            for (int id : new int[]{R.id.menuProfil, R.id.menuDonnees,
                    R.id.menuConseils, R.id.menuHistorique}) {
                menu.getMenu().findItem(id).setVisible(false);
            }
            entete.getMenu().findItem(ID_CLOCHE).setVisible(false);
        }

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

        // La cloche signale les nouveautés à chaque changement d'écran
        getSupportFragmentManager().registerFragmentLifecycleCallbacks(
                new FragmentManager.FragmentLifecycleCallbacks() {
                    @Override
                    public void onFragmentResumed(@NonNull FragmentManager gestion, @NonNull Fragment f) {
                        actualiserCloche();
                    }
                }, false);

        // La photo du menu suit les changements du profil
        tiroir.addDrawerListener(new DrawerLayout.SimpleDrawerListener() {
            @Override
            public void onDrawerStateChanged(int nouvelEtat) {
                actualiserEntete();
            }
        });

        if (etat == null) {
            menu.setCheckedItem(R.id.menuFormulaire);
            afficher(new FormulaireImcFragment(), getString(R.string.menu_formulaire));
        } else {
            entete.setTitle(etat.getCharSequence(CLE_TITRE));
        }

        actualiserEntete();
        if (etat == null && getIntent().getBooleanExtra(
                NotificationAlerteHelper.OUVRIR_NOTIFICATIONS, false)) {
            ouvrirNotifications();
        }
    }

    @Override
    protected void onNewIntent(Intent intention) {
        super.onNewIntent(intention);
        if (tiroir != null && intention.getBooleanExtra(
                NotificationAlerteHelper.OUVRIR_NOTIFICATIONS, false)) {
            ouvrirNotifications();
        }
    }

    private void ouvrirNotifications() {
        NavigationView menu = findViewById(R.id.menuLateral);
        MenuItem coche = menu.getCheckedItem();
        if (coche != null) {
            coche.setChecked(false);
        }
        afficher(new NotificationsFragment(), getString(R.string.menu_notifications));
    }

    private void actualiserCloche() {
        boolean nouvelles = new NotificationDepot(this).nombreNonLues() > 0;
        entete.getMenu().findItem(ID_CLOCHE).setIcon(
                nouvelles ? R.drawable.icone_notification_nouvelle : R.drawable.icone_notification);
    }

    private void actualiserEntete() {
        View haut = ((NavigationView) findViewById(R.id.menuLateral)).getHeaderView(0);
        String nom = new ProfilStockage(this).lire(ProfilStockage.NOM);
        if (!nom.isEmpty()) {
            ((TextView) haut.findViewById(R.id.texteNomMenu)).setText(nom);
        }
        File photo = new File(getFilesDir(),
                "photo_profil_" + new Session(this).utilisateurId() + ".jpg");
        if (photo.exists()) {
            ((ImageView) haut.findViewById(R.id.imagePhotoMenu))
                    .setImageBitmap(BitmapFactory.decodeFile(photo.getPath()));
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
            new Session(this).fermer();
            new Authentification().deconnecter();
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
