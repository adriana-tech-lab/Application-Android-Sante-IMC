package com.example.santeimc.ui.connexion;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.santeimc.R;
import com.example.santeimc.data.compte.Authentification;
import com.example.santeimc.data.compte.CompteDepot;
import com.example.santeimc.data.compte.MotDePasse;
import com.example.santeimc.data.compte.Session;
import com.example.santeimc.domain.conseils.NotificationAlerteHelper;
import com.example.santeimc.ui.commun.CadreTelephone;
import com.example.santeimc.ui.commun.MessageErreur;
import com.example.santeimc.ui.tableaudebord.TableauDeBordActivity;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

/** Connexion à un compte existant ou création d'un nouveau compte. */
public class ConnexionDeconnexionActivity extends AppCompatActivity {

    private static final String CLE_INSCRIPTION = "inscription";

    private boolean inscription;
    private CompteDepot comptes;
    private Authentification authentification;

    @Override
    protected void onCreate(Bundle etat) {
        super.onCreate(etat);
        setContentView(R.layout.connexion_deconnexion);
        CadreTelephone.appliquer(this);
        comptes = new CompteDepot(this);
        authentification = new Authentification();
        inscription = etat == null
                ? !comptes.existeUnCompte()
                : etat.getBoolean(CLE_INSCRIPTION);

        findViewById(R.id.boutonValider).setOnClickListener(vue -> valider());
        findViewById(R.id.boutonChangerMode).setOnClickListener(vue -> {
            inscription = !inscription;
            actualiser();
        });
        findViewById(R.id.boutonInvite).setOnClickListener(vue -> {
            authentification.deconnecter();
            ouvrirSession(Session.INVITE);
        });
        findViewById(R.id.boutonGoogle).setOnClickListener(vue -> connecterAvecGoogle());
        findViewById(R.id.boutonOublie).setOnClickListener(vue -> demanderReinitialisation());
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
        findViewById(R.id.boutonInvite).setVisibility(inscription ? View.GONE : View.VISIBLE);
        findViewById(R.id.boutonOublie).setVisibility(inscription ? View.GONE : View.VISIBLE);
        ((Button) findViewById(R.id.boutonValider)).setText(
                inscription ? R.string.compte_creer : R.string.compte_se_connecter);
        ((TextView) findViewById(R.id.boutonChangerMode)).setText(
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

        effacer(R.id.texteErreurCompte);
        occuper(true);
        if (inscription) {
            authentification.inscrire(nom, email, motDePasse, retourInscription());
        } else {
            authentification.connecter(email, motDePasse, retourConnexion());
        }
    }

    private Authentification.Retour retourInscription() {
        return new Authentification.Retour() {
            @Override
            public void reussi(String email, String nom) {
                if (isDestroyed()) {
                    return;
                }
                passerEnConnexion();
                informer(R.string.auth_verifiez_titre,
                        getString(R.string.auth_verifiez_message, email));
            }

            @Override
            public void echec(int message) {
                afficherEchec(message);
                // Le compte existe mais le lien n'est pas parti : la connexion le renverra
                if (message == R.string.auth_lien_non_envoye && !isDestroyed()) {
                    passerEnConnexion();
                    signaler(R.id.texteErreurCompte, getString(message));
                }
            }
        };
    }

    private Authentification.Retour retourConnexion() {
        return new Authentification.Retour() {
            @Override
            public void reussi(String email, String nom) {
                if (isDestroyed()) {
                    return;
                }
                boolean nouveau = !comptes.existeEmail(email);
                long id = comptes.ouvrirLocal(email, nom);
                if (nouveau) {
                    new Session(ConnexionDeconnexionActivity.this).ouvrir(id);
                    NotificationAlerteHelper.publier(ConnexionDeconnexionActivity.this,
                            getString(R.string.compte_bienvenue),
                            getString(R.string.compte_bienvenue_message));
                }
                ouvrirSession(id);
            }

            @Override
            public void echec(int message) {
                afficherEchec(message);
            }

            @Override
            public void nonVerifie() {
                if (!isDestroyed()) {
                    occuper(false);
                    proposerNouveauLien();
                }
            }
        };
    }

    private void connecterAvecGoogle() {
        occuper(true);
        ConnexionGoogle.demander(this, new ConnexionGoogle.Retour() {
            @Override
            public void jeton(String jeton) {
                authentification.connecterGoogle(jeton, retourConnexion());
            }

            @Override
            public void echec(int message) {
                afficherEchec(message);
            }
        });
    }

    private void proposerNouveauLien() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.auth_non_verifie_titre)
                .setMessage(R.string.auth_non_verifie_message)
                .setNegativeButton(R.string.fermer, (d, choix) -> authentification.deconnecter())
                .setOnCancelListener(d -> authentification.deconnecter())
                .setPositiveButton(R.string.auth_renvoyer, (d, choix) ->
                        authentification.renvoyerLien(new Authentification.Retour() {
                            @Override
                            public void reussi(String email, String nom) {
                                if (!isDestroyed()) {
                                    informer(R.string.auth_verifiez_titre,
                                            getString(R.string.auth_verifiez_message, email));
                                }
                            }

                            @Override
                            public void echec(int message) {
                                afficherEchec(message);
                            }
                        }))
                .show();
    }

    /** « Mot de passe oublié ? » : demande l'adresse puis envoie le lien. */
    private void demanderReinitialisation() {
        EditText champ = new EditText(this);
        champ.setInputType(InputType.TYPE_CLASS_TEXT
                | InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        champ.setHint(R.string.profil_email);
        champ.setText(saisie(R.id.champCompteEmail).trim());
        FrameLayout cadre = new FrameLayout(this);
        int marge = Math.round(24 * getResources().getDisplayMetrics().density);
        cadre.setPadding(marge, 0, marge, 0);
        cadre.addView(champ);

        AlertDialog fenetre = new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.auth_oublie_titre)
                .setMessage(R.string.auth_oublie_message)
                .setView(cadre)
                .setNegativeButton(R.string.annuler, null)
                .setPositiveButton(R.string.auth_envoyer_lien, null)
                .create();
        fenetre.show();
        // Posé après show() : la fenêtre reste ouverte si l'adresse est mal écrite
        fenetre.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(vue -> {
            String email = champ.getText().toString().trim();
            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                champ.setError(getString(R.string.profil_email_invalide));
                return;
            }
            fenetre.dismiss();
            envoyerReinitialisation(email);
        });
    }

    private void envoyerReinitialisation(String email) {
        occuper(true);
        authentification.reinitialiser(email, new Authentification.Retour() {
            @Override
            public void reussi(String adresse, String nom) {
                if (!isDestroyed()) {
                    occuper(false);
                    informer(R.string.auth_oublie_titre,
                            getString(R.string.auth_oublie_envoye, adresse));
                }
            }

            @Override
            public void echec(int message) {
                afficherEchec(message);
            }
        });
    }

    private void passerEnConnexion() {
        inscription = false;
        occuper(false);
        texte(R.id.champCompteMotDePasse).setText("");
        texte(R.id.champCompteConfirmation).setText("");
        actualiser();
    }

    private void afficherEchec(int message) {
        if (isDestroyed()) {
            return;
        }
        occuper(false);
        if (message != 0) {
            signaler(R.id.texteErreurCompte, getString(message));
        }
    }

    private void informer(int titre, String message) {
        new MaterialAlertDialogBuilder(this)
                .setTitle(titre)
                .setMessage(message)
                .setPositiveButton(R.string.fermer, null)
                .show();
    }

    /** Bloque les boutons pendant qu'on attend la réponse d'Internet. */
    private void occuper(boolean attente) {
        findViewById(R.id.progression).setVisibility(attente ? View.VISIBLE : View.GONE);
        for (int bouton : new int[]{R.id.boutonValider, R.id.boutonGoogle, R.id.boutonInvite,
                R.id.boutonOublie, R.id.boutonChangerMode}) {
            findViewById(bouton).setEnabled(!attente);
        }
    }

    private void ouvrirSession(long id) {
        new Session(this).ouvrir(id);
        ouvrirTableauDeBord();
    }

    private void ouvrirTableauDeBord() {
        startActivity(new Intent(this, TableauDeBordActivity.class));
        finish();
    }
}
