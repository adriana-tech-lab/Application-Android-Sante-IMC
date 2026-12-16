package com.example.santeimc.ui.tableaudebord.profil;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.santeimc.R;
import com.example.santeimc.data.profil.ProfilStockage;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;

public class ProfilFragment extends Fragment {

    private static final String PHOTO = "photo_profil.jpg";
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
        imagePhoto = vue.findViewById(R.id.imagePhoto);

        if (etat == null) {
            nom.setText(stockage.lire(ProfilStockage.NOM));
            email.setText(stockage.lire(ProfilStockage.EMAIL));
            telephone.setText(stockage.lire(ProfilStockage.TELEPHONE));
        }
        afficherPhoto();

        vue.findViewById(R.id.boutonEditerMotDePasse).setOnClickListener(b -> {
            boolean afficher = blocMotDePasse.getVisibility() != View.VISIBLE;
            blocMotDePasse.setVisibility(afficher ? View.VISIBLE : View.GONE);
            if (afficher) {
                nouveau.requestFocus();
            }
        });

        vue.findViewById(R.id.boutonPhoto).setOnClickListener(b -> choixPhoto.launch("image/*"));

        vue.findViewById(R.id.boutonEnregistrer).setOnClickListener(b -> {
            String adresse = email.getText().toString().trim();
            if (!adresse.isEmpty() && !Patterns.EMAIL_ADDRESS.matcher(adresse).matches()) {
                email.setError(getString(R.string.profil_email_invalide));
                return;
            }

            String motDePasse = nouveau.getText().toString();
            if (!motDePasse.isEmpty()) {
                if (motDePasse.length() < 8) {
                    blocMotDePasse.setVisibility(View.VISIBLE);
                    nouveau.setError(getString(R.string.profil_mot_de_passe_court));
                    return;
                }
                if (stockage.aUnMotDePasse()
                        && !stockage.verifierMotDePasse(ancien.getText().toString())) {
                    blocMotDePasse.setVisibility(View.VISIBLE);
                    ancien.setError(getString(R.string.profil_mot_de_passe_faux));
                    return;
                }
                stockage.changerMotDePasse(motDePasse);
                ancien.setText("");
                nouveau.setText("");
                blocMotDePasse.setVisibility(View.GONE);
            }

            stockage.enregistrer(
                    nom.getText().toString().trim(),
                    adresse,
                    telephone.getText().toString().trim());
            informer(R.string.profil_enregistre);
        });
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
                 FileOutputStream sortie = contexte.openFileOutput(PHOTO, Context.MODE_PRIVATE)) {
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
        File photo = new File(requireContext().getFilesDir(), PHOTO);
        if (imagePhoto != null && photo.exists()) {
            imagePhoto.setImageBitmap(BitmapFactory.decodeFile(photo.getPath()));
        }
    }

    private void informer(int message) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();
    }
}
