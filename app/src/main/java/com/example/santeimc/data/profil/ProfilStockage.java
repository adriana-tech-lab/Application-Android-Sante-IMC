package com.example.santeimc.data.profil;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Base64;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/** Profil et état de connexion. Le mot de passe n'est jamais enregistré en clair. */
public final class ProfilStockage {

    public static final String NOM = "nom";
    public static final String EMAIL = "email";
    public static final String TELEPHONE = "telephone";

    private static final String SEL = "sel";
    private static final String EMPREINTE = "empreinte";
    private static final String DECONNECTE = "deconnecte";

    private final SharedPreferences preferences;

    public ProfilStockage(Context contexte) {
        preferences = contexte.getSharedPreferences("profil", Context.MODE_PRIVATE);
    }

    public String lire(String cle) {
        return preferences.getString(cle, "");
    }

    public void enregistrer(String nom, String email, String telephone) {
        preferences.edit()
                .putString(NOM, nom)
                .putString(EMAIL, email)
                .putString(TELEPHONE, telephone)
                .apply();
    }

    public boolean aUnMotDePasse() {
        return preferences.contains(EMPREINTE);
    }

    public boolean verifierMotDePasse(String motDePasse) {
        byte[] sel = Base64.decode(lire(SEL), Base64.NO_WRAP);
        byte[] attendue = Base64.decode(lire(EMPREINTE), Base64.NO_WRAP);
        return MessageDigest.isEqual(attendue, calculerEmpreinte(motDePasse, sel));
    }

    public void changerMotDePasse(String motDePasse) {
        byte[] sel = new byte[16];
        new SecureRandom().nextBytes(sel);
        preferences.edit()
                .putString(SEL, Base64.encodeToString(sel, Base64.NO_WRAP))
                .putString(EMPREINTE, Base64.encodeToString(
                        calculerEmpreinte(motDePasse, sel), Base64.NO_WRAP))
                .apply();
    }

    public boolean estDeconnecte() {
        return preferences.getBoolean(DECONNECTE, false);
    }

    public void definirDeconnecte(boolean deconnecte) {
        preferences.edit().putBoolean(DECONNECTE, deconnecte).apply();
    }

    private static byte[] calculerEmpreinte(String motDePasse, byte[] sel) {
        try {
            PBEKeySpec cle = new PBEKeySpec(motDePasse.toCharArray(), sel, 120_000, 160);
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA1")
                    .generateSecret(cle).getEncoded();
        } catch (GeneralSecurityException exception) {
            throw new IllegalStateException(exception);
        }
    }
}
