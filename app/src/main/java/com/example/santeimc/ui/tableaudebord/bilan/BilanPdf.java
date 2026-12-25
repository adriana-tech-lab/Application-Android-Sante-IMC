package com.example.santeimc.ui.tableaudebord.bilan;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.pdf.PdfDocument;
import android.view.View;

import com.example.santeimc.data.historique.MesureImc;
import com.example.santeimc.domain.historique.HistoriqueStatistiques;

import java.io.IOException;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/** Bilan santé à montrer au médecin : graphe, statistiques et dernières mesures. */
public final class BilanPdf {

    private static final int LARGEUR = 595;  // page A4 en points
    private static final int HAUTEUR = 842;
    private static final int MARGE = 40;
    private static final int MESURES_MAX = 20;

    private BilanPdf() {
    }

    /** {@code mesures} : de la plus récente à la plus ancienne. */
    public static void ecrire(OutputStream sortie, String nom, List<MesureImc> mesures,
                              View graphe) throws IOException {
        PdfDocument document = new PdfDocument();
        try {
            PdfDocument.Page page = document.startPage(
                    new PdfDocument.PageInfo.Builder(LARGEUR, HAUTEUR, 1).create());
            dessiner(page.getCanvas(), nom, mesures, graphe);
            document.finishPage(page);
            document.writeTo(sortie);
        } finally {
            document.close();
        }
    }

    private static void dessiner(Canvas page, String nom, List<MesureImc> mesures, View graphe) {
        SimpleDateFormat date = new SimpleDateFormat("dd/MM/yyyy", Locale.FRANCE);
        Paint titre = new Paint(Paint.ANTI_ALIAS_FLAG);
        titre.setTextSize(20);
        titre.setTypeface(Typeface.DEFAULT_BOLD);
        titre.setColor(0xFF1976D2);
        Paint texte = new Paint(Paint.ANTI_ALIAS_FLAG);
        texte.setTextSize(11);

        float y = MARGE + 20;
        page.drawText("Bilan santé IMC", MARGE, y, titre);
        y += 22;
        page.drawText(nom + " · établi le " + date.format(new Date()), MARGE, y, texte);

        HistoriqueStatistiques stats = HistoriqueStatistiques.calculer(mesures);
        y += 18;
        page.drawText(String.format(Locale.FRANCE,
                "%d mesure(s) · IMC moyen %.1f (min %.1f, max %.1f)",
                stats.nombre, stats.imcMoyen, stats.imcMin, stats.imcMax), MARGE, y, texte);

        y += 12;
        if (graphe.getWidth() > 0 && graphe.getHeight() > 0) {
            float echelle = (LARGEUR - 2f * MARGE) / graphe.getWidth();
            page.save();
            page.translate(MARGE, y);
            page.scale(echelle, echelle);
            graphe.draw(page);
            page.restore();
            y += Math.min(graphe.getHeight() * echelle, 300);
        }

        y += 24;
        page.drawText("Dernières mesures", MARGE, y, titre);
        for (int i = 0; i < Math.min(mesures.size(), MESURES_MAX); i++) {
            MesureImc m = mesures.get(i);
            y += 16;
            page.drawText(String.format(Locale.FRANCE, "%s    IMC %.1f    %.2f kg    %.2f m",
                    date.format(new Date(m.date)), m.imc, m.poidsKg, m.tailleCm / 100.0),
                    MARGE, y, texte);
        }

        page.drawText("L'IMC est un indicateur de dépistage, pas un diagnostic médical.",
                MARGE, HAUTEUR - MARGE, texte);
    }
}
