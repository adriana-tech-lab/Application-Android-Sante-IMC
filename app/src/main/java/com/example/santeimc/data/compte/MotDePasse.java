package com.example.santeimc.data.compte;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/** Empreinte salée des mots de passe : ils ne sont jamais enregistrés en clair. */
public final class MotDePasse {

    public static final int LONGUEUR_MIN = 6;

    private MotDePasse() {
    }

    /** Ce qui manque au mot de passe, ou null s'il respecte toutes les règles. */
    public static String erreur(String motDePasse) {
        StringBuilder manque = new StringBuilder();
        if (motDePasse.length() < LONGUEUR_MIN) {
            manque.append(", ").append(LONGUEUR_MIN).append(" caractères");
        }
        if (!motDePasse.matches("(?s).*\\p{Lu}.*")) {
            manque.append(", une majuscule");
        }
        if (!motDePasse.matches("(?s).*\\p{Ll}.*")) {
            manque.append(", une minuscule");
        }
        if (!motDePasse.matches("(?s).*[0-9].*")) {
            manque.append(", un chiffre");
        }
        if (!motDePasse.matches("(?s).*[^\\p{L}0-9\\s].*")) {
            manque.append(", un caractère spécial");
        }
        return manque.length() == 0 ? null : "Il manque : " + manque.substring(2) + ".";
    }

    public static byte[] nouveauSel() {
        byte[] sel = new byte[16];
        new SecureRandom().nextBytes(sel);
        return sel;
    }

    public static byte[] empreinte(String motDePasse, byte[] sel) {
        try {
            PBEKeySpec cle = new PBEKeySpec(motDePasse.toCharArray(), sel, 120_000, 160);
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA1")
                    .generateSecret(cle).getEncoded();
        } catch (GeneralSecurityException exception) {
            throw new IllegalStateException(exception);
        }
    }

    public static boolean correspond(String motDePasse, byte[] sel, byte[] attendue) {
        return MessageDigest.isEqual(attendue, empreinte(motDePasse, sel));
    }
}
