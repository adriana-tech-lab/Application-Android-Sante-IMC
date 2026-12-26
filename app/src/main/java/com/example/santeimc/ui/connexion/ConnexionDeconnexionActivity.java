package com.example.santeimc.ui.connexion;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.santeimc.R;
import com.example.santeimc.data.compte.CompteDepot;
import com.example.santeimc.data.compte.MotDePasse;
import com.example.santeimc.data.compte.Session;
import com.example.santeimc.domain.conseils.NotificationAlerteHelper;
import com.example.santeimc.ui.commun.CadreTelephone;
import com.example.santeimc.ui.commun.MessageErreur;
import com.example.santeimc.ui.tableaudebord.TableauDeBordActivity;

/** Connexion à un compte existant ou création d'un nouveau compte. */
public class ConnexionDeconnexionActivity extends AppCompatActivity {

    private static final String CLE_INSCRIPTION = "inscription";

    private boolean inscription;
    private CompteDepot comptes;

    @Override
    protected void onCreate(Bundle etat) {
        super.onCreate(etat);
        setContentView(R.layout.connexion_deconnexion);
        CadreTelephone.appliquer(this);
        comptes = new CompteDepot(this);
        inscription = etat == null
                ? !comptes.existeUnCompte()
                : etat.getBoolean(CLE_INSCRIPTION);

        findViewById(R.id.boutonValider).setOnClickListener(vue -> valider());
        View lienOublie = findViewById(R.id.lienMotDePasseOublie);
        if (lienOublie != null) {
            lienOublie.setOnClickListener(vue -> {
                String emailSaisi = saisie(R.id.champCompteEmail).trim();
                android.widget.EditText champ = new android.widget.EditText(this);
                champ.setInputType(android.text.InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
                champ.setHint("Adresse e-mail");
                if (!emailSaisi.isEmpty()) {
                    champ.setText(emailSaisi);
                }
                new androidx.appcompat.app.AlertDialog.Builder(this)
                        .setTitle("Mot de passe oublié")
                        .setMessage("Saisissez votre adresse e-mail pour recevoir le lien de réinitialisation.")
                        .setView(champ)
                        .setPositiveButton("Envoyer", (d, w) -> {
                            String cible = champ.getText().toString().trim();
                            String msg = cible.isEmpty()
                                    ? "Adresse e-mail requise."
                                    : "Demande enregistrée pour " + cible + " (connexion serveur requise).";
                            android.widget.Toast.makeText(this, msg, android.widget.Toast.LENGTH_LONG).show();
                        })
                        .setNegativeButton("Annuler", null)
                        .show();
            });
        }
        View boutonInvite = findViewById(R.id.boutonInvite);
        if (boutonInvite != null) {
            boutonInvite.setOnClickListener(vue -> {
                new Session(this).ouvrir(Session.AUCUN);
                startActivity(new Intent(this, TableauDeBordActivity.class));
                finish();
            });
        }
        findViewById(R.id.boutonChangerMode).setOnClickListener(vue -> {
            inscription = !inscription;
            actualiser();
        });
        findViewById(R.id.boutonInvite).setOnClickListener(vue -> {
            new Session(this).ouvrir(Session.AUCUN);
            startActivity(new Intent(this, TableauDeBordActivity.class));
            finish();
        });
        findViewById(R.id.boutonInvite).setOnClickListener(vue -> {
            new Session(this).ouvrir(Session.AUCUN);
            startActivity(new Intent(this, TableauDeBordActivity.class));
            finish();
        });
        actualiser();
        surveiller();
    }

    /** Contrôle chaque champ pendant la saisie. */
    private void surveiller() {
        MessageErreur.surSaisie(texte(R.id.champCompteNom), () -> effacer(R.id.erreurNom));
        MessageErreur.surSaisie(texte(R.id.champCompteEmail), () -> effacer(R.id.erreurEmail));
        MessageErreur.surSaisie(texte(R.id.champCompteMotDePasse), () -> {
            effacer(R.id.erreurMotDePasse);
            effacer(R.id.texteErreurCompte);
            String saisie = saisie(R.id.champCompteMotDePasse);
            if (inscription && !saisie.isEmpty()) {
                signaler(R.id.erreurMotDePasse, MotDePasse.erreur(saisie));
            }
        });
        MessageErreur.surSaisie(texte(R.id.champCompteConfirmation), () -> {
            String confirmation = saisie(R.id.champCompteConfirmation);
            boolean commence = saisie(R.id.champCompteMotDePasse).startsWith(confirmation);
            signaler(R.id.erreurConfirmation,
                    commence ? null : getString(R.string.compte_confirmation_differente));
        });
        texte(R.id.champCompteEmail).setOnFocusChangeListener((vue, focus) -> {
            if (!focus && !saisie(R.id.champCompteEmail).isEmpty()) {
                signaler(R.id.erreurEmail, erreurEmail());
            }
        });
    }

    private EditText texte(int id) {
        return findViewById(id);
    }

    private String saisie(int id) {
        return texte(id).getText().toString();
    }

    private boolean signaler(int zone, String message) {
        return MessageErreur.afficher(findViewById(zone), message);
    }

    private void effacer(int zone) {
        signaler(zone, null);
    }

    private String erreurEmail() {
        String email = saisie(R.id.champCompteEmail).trim();
        return Patterns.EMAIL_ADDRESS.matcher(email).matches()
                ? null : getString(R.string.profil_email_invalide);
    }

    @Override
    protected void onSaveInstanceState(Bundle etat) {
        super.onSaveInstanceState(etat);
        etat.putBoolean(CLE_INSCRIPTION, inscription);
    }

    private void actualiser() {
        int visibilite = inscription ? View.VISIBLE : View.GONE;
        findViewById(R.id.blocConfirmation).setVisibility(visibilite);
        ((TextView) findViewById(R.id.titreConnexion)).setText(
                inscription ? R.string.compte_creer : R.string.compte_connexion);
        android.view.View lienOublie = findViewById(R.id.lienMotDePasseOublie);
        if (lienOublie != null) {
            lienOublie.setVisibility(inscription ? android.view.View.GONE : android.view.View.VISIBLE);
        android.widget.LinearLayout ligneLiens = findViewById(R.id.ligneLiensAuth);
        if (ligneLiens != null) {
            ligneLiens.setGravity(inscription ? android.view.Gravity.START : android.view.Gravity.CENTER_VERTICAL);
        }
        }
        android.view.View btnInvite = findViewById(R.id.boutonInvite);
        if (btnInvite != null) {
            btnInvite.setVisibility(inscription ? android.view.View.GONE : android.view.View.VISIBLE);
        }
        android.widget.TextView changerMode = findViewById(R.id.boutonChangerMode);
        if (changerMode != null) {
            changerMode.setText(inscription ? "Déjà un compte ? Connectez-vous" : "Pas de compte ? Inscrivez-vous");
        }
        ((Button) findViewById(R.id.boutonValider)).setText(
                inscription ? R.string.compte_creer : R.string.compte_se_connecter);
        ((android.widget.TextView) findViewById(R.id.boutonChangerMode)).setText(
                inscription ? R.string.compte_deja_inscrit : R.string.compte_pas_encore);
        findViewById(R.id.blocNom).setVisibility(visibilite);
        for (int zone : new int[]{R.id.erreurNom, R.id.erreurEmail, R.id.erreurMotDePasse,
                R.id.erreurConfirmation, R.id.texteErreurCompte}) {
            effacer(zone);
        }
    }

    private void valider() {
        String nom = saisie(R.id.champCompteNom).trim();
        String email = saisie(R.id.champCompteEmail).trim();
        String motDePasse = saisie(R.id.champCompteMotDePasse);

        boolean correct = signaler(R.id.erreurEmail, erreurEmail());
        if (inscription) {
            correct &= signaler(R.id.erreurNom,
                    nom.isEmpty() ? getString(R.string.compte_nom_requis) : null);
            correct &= signaler(R.id.erreurMotDePasse, MotDePasse.erreur(motDePasse));
            correct &= signaler(R.id.erreurConfirmation,
                    motDePasse.equals(saisie(R.id.champCompteConfirmation))
                            ? null : getString(R.string.compte_confirmation_differente));
        }
        if (!correct) {
            return;
        }

        long id = inscription
                ? comptes.inscrire(nom, email, motDePasse)
                : comptes.connecter(email, motDePasse);
        if (id == Session.AUCUN) {
            String msg = inscription
                    ? getString(R.string.compte_email_pris)
                    : (comptes.existeEmail(email)
                            ? getString(R.string.compte_identifiants_faux)
                            : "Votre adresse e-mail n'a pas de compte, veuillez vous inscrire.");
            signaler(R.id.texteErreurCompte, msg);
            return;
        }

        new Session(this).ouvrir(id);
        if (inscription) {
            NotificationAlerteHelper.publier(this, "Bienvenue " + nom,
                    "Votre compte est créé. Faites votre premier calcul d'IMC.");
        }
        startActivity(new Intent(this, TableauDeBordActivity.class));
        finish();
    }
}
