package com.example.santeimc.ui.tableaudebord;

import android.content.Intent;
import android.Manifest;
import android.app.AlertDialog;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.content.res.Configuration;
import android.view.Gravity;
import android.view.Menu;
import android.view.MenuItem;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.util.TypedValue;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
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

    private static final String PREFS_AFFICHAGE = "affichage_ecran";
    private static final String CLE_MODE_TEL = "mode_telephone";

    private DrawerLayout tiroir;
    private MaterialToolbar entete;
    private boolean modeTelephone;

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
        modeTelephone = getSharedPreferences(PREFS_AFFICHAGE, MODE_PRIVATE)
                .getBoolean(CLE_MODE_TEL, false);
        configurerMarges(findViewById(R.id.zonePrincipale));

        entete.setNavigationOnClickListener(vue -> tiroir.openDrawer(GravityCompat.START));
        entete.getMenu().clear();
        MenuItem itemTel = entete.getMenu().add(0, 9002, 0,
                modeTelephone ? "Mode émulateur" : "Mode téléphone");
        itemTel.setIcon(android.R.drawable.ic_menu_crop);
        itemTel.setShowAsAction(MenuItem.SHOW_AS_ACTION_IF_ROOM);

        entete.getMenu().add(0, 9001, 0, "Alertes")
                .setIcon(android.R.drawable.ic_popup_reminder)
                .setShowAsAction(MenuItem.SHOW_AS_ACTION_ALWAYS);

        entete.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == 9002) {
                modeTelephone = !modeTelephone;
                getSharedPreferences(PREFS_AFFICHAGE, MODE_PRIVATE)
                        .edit().putBoolean(CLE_MODE_TEL, modeTelephone).apply();
                item.setTitle(modeTelephone ? "Mode émulateur" : "Mode téléphone");
                appliquerCadreEcran();
                return true;
            }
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
        appliquerCadreEcran();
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

        getSupportFragmentManager().registerFragmentLifecycleCallbacks(new androidx.fragment.app.FragmentManager.FragmentLifecycleCallbacks() { @Override public void onFragmentViewCreated(@NonNull androidx.fragment.app.FragmentManager fm, @NonNull Fragment f, @NonNull View v, Bundle s) { appliquerCadreEcran(); } }, false);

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

    @Override
    protected void onResume() {
        super.onResume();
        appliquerCadreEcran();
    }

    @Override
    public void onConfigurationChanged(@NonNull Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        appliquerCadreEcran();
    }

    private void appliquerCadreEcran() {
        View zone = findViewById(R.id.zonePrincipale);
        View contenu = findViewById(R.id.contenu);
        if (zone == null || contenu == null) {
            return;
        }

        float densite = getResources().getDisplayMetrics().density;
        float scaledDensite = densite * getResources().getConfiguration().fontScale;
        int orientation = getResources().getConfiguration().orientation;
        boolean paysage = (orientation == Configuration.ORIENTATION_LANDSCAPE);
        int largeurEcranPx = getResources().getDisplayMetrics().widthPixels;

        float echelleBoutons;
        float echelleTexte;
        int largeurCible;

        if (!modeTelephone) {
            largeurCible = ViewGroup.LayoutParams.MATCH_PARENT;
            contenu.setPadding(0, 0, 0, 0);
            echelleBoutons = paysage ? 0.90f : 1.0f;
            echelleTexte = paysage ? 0.94f : 1.0f;
        } else {
            int largeurDp = paysage ? 480 : 360;
            int ciblePx = (int) (largeurDp * densite);
            largeurCible = largeurEcranPx > 0 ? Math.min(ciblePx, largeurEcranPx) : ciblePx;
            int margeHorizontale = (int) ((paysage ? 12 : 8) * densite);
            contenu.setPadding(margeHorizontale, 0, margeHorizontale, 0);
            echelleBoutons = paysage ? 0.78f : 0.85f;
            echelleTexte = paysage ? 0.86f : 0.90f;
        }

        ViewGroup.LayoutParams lpActuel = contenu.getLayoutParams();
        if (lpActuel instanceof LinearLayout.LayoutParams) {
            LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) lpActuel;
            lp.width = largeurCible;
            lp.gravity = Gravity.CENTER_HORIZONTAL;
            contenu.setLayoutParams(lp);
        } else if (lpActuel != null) {
            lpActuel.width = largeurCible;
            contenu.setLayoutParams(lpActuel);
        }

        if (entete != null) {
            int insetNav = modeTelephone ? (int) (4 * densite) : (int) (8 * densite);
            int insetSide = modeTelephone ? (int) (4 * densite) : (int) (8 * densite);
            entete.setContentInsetStartWithNavigation(insetNav);
            entete.setContentInsetsRelative(insetSide, insetSide);
            entete.setContentInsetsAbsolute(insetSide, insetSide);
            int padBarre = modeTelephone ? (int) (4 * densite) : (int) (8 * densite);
            entete.setPadding(padBarre, 0, padBarre, 0);
            ViewGroup.LayoutParams tlp = entete.getLayoutParams();
            if (tlp instanceof LinearLayout.LayoutParams) {
                LinearLayout.LayoutParams barLp = (LinearLayout.LayoutParams) tlp;
                barLp.width = modeTelephone ? largeurCible : ViewGroup.LayoutParams.MATCH_PARENT;
                barLp.gravity = Gravity.CENTER_HORIZONTAL;
                entete.setLayoutParams(barLp);
            }
            entete.requestLayout();
        }

        View root = findViewById(android.R.id.content);
        if (root instanceof ViewGroup) {
            for (int i = 0; i < ((ViewGroup) root).getChildCount(); i++) {
                View enfant = ((ViewGroup) root).getChildAt(i);
                if (enfant instanceof androidx.drawerlayout.widget.DrawerLayout) {
                    androidx.drawerlayout.widget.DrawerLayout dl = (androidx.drawerlayout.widget.DrawerLayout) enfant;
                    for (int j = 0; j < dl.getChildCount(); j++) {
                        View child = dl.getChildAt(j);
                        ViewGroup.LayoutParams clp = child.getLayoutParams();
                        if (clp instanceof androidx.drawerlayout.widget.DrawerLayout.LayoutParams) {
                            androidx.drawerlayout.widget.DrawerLayout.LayoutParams dLP =
                                    (androidx.drawerlayout.widget.DrawerLayout.LayoutParams) clp;
                            if (dLP.gravity == Gravity.START || dLP.gravity == Gravity.LEFT) {
                                int maxDrawer = modeTelephone
                                        ? Math.min((int) (210 * densite), (int) (largeurCible * 0.75f))
                                        : (int) (250 * densite);
                                dLP.width = Math.max((int) (180 * densite), maxDrawer);
                                child.setLayoutParams(dLP);
                            }
                        }
                        if (child instanceof com.google.android.material.navigation.NavigationView) {
                            com.google.android.material.navigation.NavigationView nav =
                                    (com.google.android.material.navigation.NavigationView) child;
                            nav.setItemMaxLines(1);
                            int itemPadH = modeTelephone ? (int) (8 * densite) : (int) (14 * densite);
                            int itemPadV = modeTelephone ? (int) (4 * densite) : (int) (8 * densite);
                            nav.setPadding(itemPadH, itemPadV, itemPadH, itemPadV);
                            adapterArbreVues(nav, echelleBoutons, echelleTexte, densite, scaledDensite);
                            nav.post(() -> adapterArbreVues(nav, echelleBoutons, echelleTexte, densite, scaledDensite));
                            nav.requestLayout();
                        }
                    }
                    dl.requestLayout();
                }
            }
        }

        adapterArbreVues(zone, echelleBoutons, echelleTexte, densite, scaledDensite);
        zone.post(() -> {
            adapterArbreVues(zone, echelleBoutons, echelleTexte, densite, scaledDensite);
            zone.requestLayout();
        });
        zone.requestLayout();
    }

    private void adapterArbreVues(View vue, float echelleBoutons, float echelleTexte, float densite, float scaledDensite) {
        if (vue == null) {
            return;
        }
        if (vue instanceof Button) {
            Button btn = (Button) vue;
            int padH = Math.max(4, (int) (12 * densite * echelleBoutons));
            int padV = Math.max(4, (int) (8 * densite * echelleBoutons));
            btn.setPadding(padH, padV, padH, padV);
            btn.setMinimumHeight(0);
            btn.setMinHeight(Math.max(32, (int) (40 * densite * echelleBoutons)));
            Object baseSize = btn.getTag(R.id.boutonEnregistrer);
            if (!(baseSize instanceof Float)) {
                baseSize = btn.getTextSize() / scaledDensite;
                btn.setTag(R.id.boutonEnregistrer, baseSize);
            }
            btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, ((Float) baseSize) * echelleTexte);
            btn.requestLayout();
        } else if (vue instanceof ImageButton) {
            ImageButton imgBtn = (ImageButton) vue;
            int taille = Math.max(28, (int) (36 * densite * echelleBoutons));
            ViewGroup.LayoutParams glp = imgBtn.getLayoutParams();
            if (glp != null) {
                glp.width = taille;
                glp.height = taille;
                imgBtn.setLayoutParams(glp);
            }
            imgBtn.requestLayout();
        } else if (vue instanceof TextView) {
            TextView tv = (TextView) vue;
            String texte = tv.getText() != null ? tv.getText().toString().toLowerCase() : "";
            boolean estDeconnecter = texte.contains("connect") || texte.contains("déconnect")
                    || texte.contains("deconnect") || texte.contains("reconnect");
            float facteurSpec = estDeconnecter ? (echelleBoutons * 0.80f) : echelleTexte;
            Object baseText = tv.getTag(R.id.texteHistoriqueVide);
            if (!(baseText instanceof Float)) {
                baseText = tv.getTextSize() / scaledDensite;
                tv.setTag(R.id.texteHistoriqueVide, baseText);
            }
            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, ((Float) baseText) * facteurSpec);
            if (estDeconnecter) {
                int mV = Math.max(4, (int) (6 * densite * echelleBoutons));
                int mH = Math.max(8, (int) (12 * densite * echelleBoutons));
                tv.setPadding(mH, mV, mH, mV);
                tv.setMaxLines(1);
                tv.setEllipsize(android.text.TextUtils.TruncateAt.END);
                tv.setMinWidth(0);
                tv.setMinimumWidth(0);
                ViewGroup.LayoutParams tlp = tv.getLayoutParams();
                if (tlp != null && modeTelephone) {
                    tlp.width = ViewGroup.LayoutParams.WRAP_CONTENT;
                    tv.setLayoutParams(tlp);
                }
                tv.requestLayout();
            }
        }

        if (vue instanceof ViewGroup) {
            ViewGroup groupe = (ViewGroup) vue;
            for (int i = 0; i < groupe.getChildCount(); i++) {
                adapterArbreVues(groupe.getChildAt(i), echelleBoutons, echelleTexte, densite, scaledDensite);
            }
        }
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
