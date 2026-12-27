package com.example.santeimc.data.compte;

import com.example.santeimc.R;
import com.google.firebase.FirebaseNetworkException;
import com.google.firebase.FirebaseTooManyRequestsException;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.EmailAuthProvider;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthInvalidUserException;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.auth.FirebaseAuthWeakPasswordException;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.GoogleAuthProvider;
import com.google.firebase.auth.UserInfo;
import com.google.firebase.auth.UserProfileChangeRequest;
import com.google.android.gms.tasks.Task;

/** Comptes en ligne (Firebase) : inscription, connexion et mots de passe. */
public final class Authentification {

    /** Réponse du serveur. Les messages sont des identifiants de R.string. */
    public interface Retour {
        void reussi(String email, String nom);

        void echec(int message);

        /** Le mot de passe est bon mais l'adresse n'a pas encore été confirmée. */
        default void nonVerifie() {
        }
    }

    private final FirebaseAuth auth;

    public Authentification() {
        auth = FirebaseAuth.getInstance();
        // Les e-mails envoyés sont en français
        auth.setLanguageCode("fr");
    }

    /** Vrai si une personne est connectée avec une adresse confirmée. */
    public boolean estConnecte() {
        FirebaseUser personne = auth.getCurrentUser();
        return personne != null && personne.isEmailVerified();
    }

    /** Faux pour un compte Google : son mot de passe se gère chez Google. */
    public boolean utiliseMotDePasse() {
        FirebaseUser personne = auth.getCurrentUser();
        if (personne != null) {
            for (UserInfo fournisseur : personne.getProviderData()) {
                if (EmailAuthProvider.PROVIDER_ID.equals(fournisseur.getProviderId())) {
                    return true;
                }
            }
        }
        return false;
    }

    /** Crée le compte puis envoie le lien de confirmation. */
    public void inscrire(String nom, String email, String motDePasse, Retour retour) {
        auth.createUserWithEmailAndPassword(email, motDePasse).addOnCompleteListener(creation -> {
            if (!creation.isSuccessful()) {
                retour.echec(message(creation.getException()));
                return;
            }
            FirebaseUser personne = creation.getResult().getUser();
            UserProfileChangeRequest profil = new UserProfileChangeRequest.Builder()
                    .setDisplayName(nom)
                    .build();
            personne.updateProfile(profil).addOnCompleteListener(maj ->
                    envoyerLien(personne, email, retour));
        });
    }

    public void connecter(String email, String motDePasse, Retour retour) {
        auth.signInWithEmailAndPassword(email, motDePasse)
                .addOnCompleteListener(connexion -> terminer(connexion, retour));
    }

    public void connecterGoogle(String jeton, Retour retour) {
        auth.signInWithCredential(GoogleAuthProvider.getCredential(jeton, null))
                .addOnCompleteListener(connexion -> terminer(connexion, retour));
    }

    /** Après nonVerifie() : renvoie le lien de confirmation. */
    public void renvoyerLien(Retour retour) {
        FirebaseUser personne = auth.getCurrentUser();
        if (personne == null) {
            retour.echec(R.string.auth_erreur);
            return;
        }
        envoyerLien(personne, personne.getEmail(), retour);
    }

    /** Envoie par e-mail le lien qui ouvre le formulaire de nouveau mot de passe. */
    public void reinitialiser(String email, Retour retour) {
        auth.sendPasswordResetEmail(email).addOnCompleteListener(envoi -> {
            if (envoi.isSuccessful()) {
                retour.reussi(email, "");
            } else {
                retour.echec(message(envoi.getException()));
            }
        });
    }

    public void changerMotDePasse(String ancien, String nouveau, Retour retour) {
        FirebaseUser personne = auth.getCurrentUser();
        if (personne == null || personne.getEmail() == null) {
            retour.echec(R.string.auth_erreur);
            return;
        }
        personne.reauthenticate(EmailAuthProvider.getCredential(personne.getEmail(), ancien))
                .addOnCompleteListener(controle -> {
                    if (!controle.isSuccessful()) {
                        Exception cause = controle.getException();
                        retour.echec(cause instanceof FirebaseAuthInvalidCredentialsException
                                ? R.string.profil_mot_de_passe_faux : message(cause));
                        return;
                    }
                    personne.updatePassword(nouveau).addOnCompleteListener(maj -> {
                        if (maj.isSuccessful()) {
                            retour.reussi(personne.getEmail(), "");
                        } else {
                            retour.echec(message(maj.getException()));
                        }
                    });
                });
    }

    public void deconnecter() {
        auth.signOut();
    }

    private void envoyerLien(FirebaseUser personne, String email, Retour retour) {
        personne.sendEmailVerification().addOnCompleteListener(envoi -> {
            auth.signOut();
            if (envoi.isSuccessful()) {
                retour.reussi(email, "");
            } else {
                retour.echec(R.string.auth_lien_non_envoye);
            }
        });
    }

    private void terminer(Task<AuthResult> connexion, Retour retour) {
        if (!connexion.isSuccessful()) {
            retour.echec(message(connexion.getException()));
            return;
        }
        FirebaseUser personne = connexion.getResult().getUser();
        if (!personne.isEmailVerified()) {
            retour.nonVerifie();
            return;
        }
        retour.reussi(personne.getEmail(), personne.getDisplayName());
    }

    private static int message(Exception cause) {
        // Du cas le plus précis au plus général
        if (cause instanceof FirebaseAuthWeakPasswordException) {
            return R.string.auth_mot_de_passe_faible;
        }
        if (cause instanceof FirebaseAuthInvalidCredentialsException
                || cause instanceof FirebaseAuthInvalidUserException) {
            return R.string.compte_identifiants_faux;
        }
        if (cause instanceof FirebaseAuthUserCollisionException) {
            return R.string.compte_email_pris;
        }
        if (cause instanceof FirebaseNetworkException) {
            return R.string.auth_reseau;
        }
        if (cause instanceof FirebaseTooManyRequestsException) {
            return R.string.auth_trop_essais;
        }
        return R.string.auth_erreur;
    }
}
