package com.example.santeimc.ui.tableaudebord.profil;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.santeimc.R;
import com.example.santeimc.data.compte.Authentification;
import com.example.santeimc.data.compte.MotDePasse;
import com.example.santeimc.data.compte.Session;
import com.example.santeimc.data.profil.ProfilStockage;
import com.example.santeimc.ui.commun.MessageErreur;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;

public class ProfilFragment extends Fragment {

    private static final int TAILLE_PHOTO = 512;

    private ImageView imagePhoto;

    private final ActivityResultLauncher<String> choixPhoto = registerForActivityResult(
            new ActivityResultContracts.GetContent(), this::enregistrerPhoto);

    public ProfilFragment() {
        super(R.layout.tableau_de_bord_profil);
    }

    @Override
    public void onViewCreated(@NonNull View vue, @Nullable Bundle etat) {
        ProfilStockage stockage = new ProfilStockage(requireContext());

        EditText nom = vue.findViewById(R.id.champNom);
        EditText email = vue.findViewById(R.id.champEmail);
        EditText telephone = vue.findViewById(R.id.champTelephone);
        View blocMotDePasse = vue.findViewById(R.id.blocMotDePasse);
        EditText ancien = vue.findViewById(R.id.champAncienMotDePasse);
        EditText nouveau = vue.findViewById(R.id.champNouveauMotDePasse);
        EditText confirmation = vue.findViewById(R.id.champConfirmationNouveau);
        imagePhoto = vue.findViewById(R.id.imagePhoto);
        Authentification authentification = new Authentification();
        // L'adresse identifie le compte ; un compte Google n'a pas de mot de passe ici
        email.setEnabled(false);
        if (!authentification.utiliseMotDePasse()) {
            vue.findViewById(R.id.ligneMotDePasse).setVisibility(View.GONE);
        }

        if (etat == null) {
            nom.setText(stockage.lire(ProfilStockage.NOM));
            telephone.setText(stockage.lire(ProfilStockage.TELEPHONE));
        }
        email.setText(stockage.lire(ProfilStockage.EMAIL));
        afficherPhoto();

        TextView erreurAncien = vue.findViewById(R.id.erreurAncien);
        TextView erreurNouveau = vue.findViewById(R.id.erreurNouveau);
        MessageErreur.surSaisie(ancien, () -> MessageErreur.afficher(erreurAncien, null));
        MessageErreur.surSaisie(nouveau, () -> {
            String saisie = nouveau.getText().toString();
            MessageErreur.afficher(erreurNouveau,
                    saisie.isEmpty() ? null : MotDePasse.erreur(saisie));
        });

        TextView erreurConfirmation = vue.findViewById(R.id.erreurConfirmationNouveau);
        MessageErreur.surSaisie(confirmation, () -> {
            boolean commence = nouveau.getText().toString()
                    .startsWith(confirmation.getText().toString());
            MessageErreur.afficher(erreurConfirmation,
                    commence ? null : getString(R.string.compte_confirmation_differente));
        });

        vue.findViewById(R.id.boutonEditerMotDePasse).setOnClickListener(b -> {
            boolean afficher = blocMotDePasse.getVisibility() != View.VISIBLE;
            blocMotDePasse.setVisibility(afficher ? View.VISIBLE : View.GONE);
            if (afficher) {
                nouveau.requestFocus();
            }
        });

        vue.findViewById(R.id.boutonPhoto).setOnClickListener(b -> choixPhoto.launch("image/*"));

        vue.findViewById(R.id.boutonEnregistrer).setOnClickListener(b -> {
            String ancienSaisi = ancien.getText().toString();
            String motDePasse = nouveau.getText().toString();
            String confirmationSaisie = confirmation.getText().toString();
            boolean tenteChangementMdp = !motDePasse.isEmpty()
                    || !ancienSaisi.isEmpty()
                    || !confirmationSaisie.isEmpty();

            if (tenteChangementMdp) {
                if (ancienSaisi.isEmpty()) {
                    blocMotDePasse.setVisibility(View.VISIBLE);
                    MessageErreur.afficher(erreurAncien, getString(R.string.profil_mot_de_passe_faux));
                    return;
                }
                String erreurMdp = MotDePasse.erreur(motDePasse);
                if (erreurMdp != null) {
                    blocMotDePasse.setVisibility(View.VISIBLE);
                    MessageErreur.afficher(erreurNouveau, erreurMdp);
                    return;
                }
                if (!motDePasse.equals(confirmationSaisie)) {
                    blocMotDePasse.setVisibility(View.VISIBLE);
                    MessageErreur.afficher(erreurConfirmation,
                            getString(R.string.compte_confirmation_differente));
                    return;
                }
            }

            stockage.enregistrer(
                    nom.getText().toString().trim(),
                    telephone.getText().toString().trim());
            if (!tenteChangementMdp) {
                informer(R.string.profil_enregistre);
                return;
            }

            b.setEnabled(false);
            authentification.changerMotDePasse(ancienSaisi, motDePasse, new Authentification.Retour() {
                @Override
                public void reussi(String adresse, String inutile) {
                    if (getView() != vue) {
                        return;
                    }
                    b.setEnabled(true);
                    ancien.setText("");
                    nouveau.setText("");
                    confirmation.setText("");
                    blocMotDePasse.setVisibility(View.GONE);
                    informer(R.string.profil_mot_de_passe_modifie);
                }

                @Override
                public void echec(int message) {
                    if (getView() != vue) {
                        return;
                    }
                    b.setEnabled(true);
                    MessageErreur.afficher(erreurAncien, getString(message));
                }
            });
        });
    }

    private String nomPhoto() {
        return "photo_profil_" + new Session(requireContext()).utilisateurId() + ".jpg";
    }

    private void enregistrerPhoto(Uri source) {
        if (source == null) {
            return;
        }
        Context contexte = requireContext();
        try {
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inJustDecodeBounds = true;
            try (InputStream flux = contexte.getContentResolver().openInputStream(source)) {
                BitmapFactory.decodeStream(flux, null, options);
            }

            options.inSampleSize = 1;
            while (Math.max(options.outWidth, options.outHeight)
                    / options.inSampleSize > TAILLE_PHOTO) {
                options.inSampleSize *= 2;
            }
            options.inJustDecodeBounds = false;

            try (InputStream flux = contexte.getContentResolver().openInputStream(source);
                 FileOutputStream sortie = contexte.openFileOutput(nomPhoto(), Context.MODE_PRIVATE)) {
                Bitmap image = BitmapFactory.decodeStream(flux, null, options);
                if (image == null) {
                    informer(R.string.profil_photo_erreur);
                    return;
                }
                image.compress(Bitmap.CompressFormat.JPEG, 90, sortie);
            }
            afficherPhoto();
        } catch (IOException | SecurityException exception) {
            informer(R.string.profil_photo_erreur);
        }
    }

    private void afficherPhoto() {
        File photo = new File(requireContext().getFilesDir(), nomPhoto());
        if (imagePhoto != null && photo.exists()) {
            imagePhoto.setImageBitmap(BitmapFactory.decodeFile(photo.getPath()));
        }
    }

    private void informer(int message) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();
    }
}
