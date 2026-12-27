package com.example.santeimc.ui.connexion;

import android.app.Activity;
import android.os.CancellationSignal;

import androidx.core.content.ContextCompat;
import androidx.credentials.Credential;
import androidx.credentials.CredentialManager;
import androidx.credentials.CredentialManagerCallback;
import androidx.credentials.CustomCredential;
import androidx.credentials.GetCredentialRequest;
import androidx.credentials.GetCredentialResponse;
import androidx.credentials.exceptions.GetCredentialCancellationException;
import androidx.credentials.exceptions.GetCredentialException;
import androidx.credentials.exceptions.NoCredentialException;

import com.example.santeimc.R;
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption;
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential;

/** Ouvre la fenêtre Android de choix du compte Google. */
final class ConnexionGoogle {

    interface Retour {
        void jeton(String jeton);

        /** message vaut 0 quand la personne a simplement fermé la fenêtre. */
        void echec(int message);
    }

    private ConnexionGoogle() {
    }

    static void demander(Activity activite, Retour retour) {
        GetCredentialRequest requete = new GetCredentialRequest.Builder()
                .addCredentialOption(new GetSignInWithGoogleOption.Builder(
                        activite.getString(R.string.default_web_client_id)).build())
                .build();

        CredentialManager.create(activite).getCredentialAsync(
                activite,
                requete,
                new CancellationSignal(),
                ContextCompat.getMainExecutor(activite),
                new CredentialManagerCallback<GetCredentialResponse, GetCredentialException>() {
                    @Override
                    public void onResult(GetCredentialResponse reponse) {
                        Credential identifiant = reponse.getCredential();
                        try {
                            retour.jeton(GoogleIdTokenCredential
                                    .createFrom(((CustomCredential) identifiant).getData())
                                    .getIdToken());
                        } catch (Exception exception) {
                            retour.echec(R.string.auth_google_indisponible);
                        }
                    }

                    @Override
                    public void onError(GetCredentialException erreur) {
                        if (erreur instanceof GetCredentialCancellationException) {
                            retour.echec(0);
                        } else if (erreur instanceof NoCredentialException) {
                            retour.echec(R.string.auth_google_aucun_compte);
                        } else {
                            retour.echec(R.string.auth_google_indisponible);
                        }
                    }
                });
    }
}
