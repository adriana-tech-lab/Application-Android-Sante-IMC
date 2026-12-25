package com.example.santeimc.ui.commun;

import android.app.Activity;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;

/** Garde la largeur d'un téléphone, même sur un grand écran ou un émulateur. */
public final class CadreTelephone {

    private static final int LARGEUR_DP = 400;
    private static final int COULEUR_AUTOUR = 0xFF0D1B2A;

    private CadreTelephone() {
    }

    /** À appeler juste après setContentView. */
    public static void appliquer(Activity activite) {
        ViewGroup racine = activite.findViewById(android.R.id.content);
        View ecran = racine.getChildAt(0);
        DisplayMetrics mesures = activite.getResources().getDisplayMetrics();

        FrameLayout.LayoutParams params = (FrameLayout.LayoutParams) ecran.getLayoutParams();
        params.width = Math.min(Math.round(LARGEUR_DP * mesures.density), mesures.widthPixels);
        params.gravity = Gravity.CENTER_HORIZONTAL;
        ecran.setLayoutParams(params);

        TypedValue fond = new TypedValue();
        activite.getTheme().resolveAttribute(android.R.attr.colorBackground, fond, true);
        ecran.setBackgroundColor(fond.data);
        racine.setBackgroundColor(COULEUR_AUTOUR);
    }
}
