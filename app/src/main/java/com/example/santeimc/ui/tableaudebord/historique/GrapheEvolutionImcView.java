package com.example.santeimc.ui.tableaudebord.historique;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.util.AttributeSet;
import android.view.View;

import com.example.santeimc.data.historique.MesureImc;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class GrapheEvolutionImcView extends View {

    private final List<MesureImc> points = new ArrayList<>();
    private final Paint paintAxe = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint paintZoneNormale = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint paintCourbe = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint paintPoint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint paintTexte = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final SimpleDateFormat fmtDate = new SimpleDateFormat("dd/MM", Locale.FRANCE);

    public GrapheEvolutionImcView(Context context, AttributeSet attrs) {
        super(context, attrs);
        float d = getResources().getDisplayMetrics().density;

        paintAxe.setColor(Color.parseColor("#CBD5E1"));
        paintAxe.setStrokeWidth(1.2f * d);

        paintZoneNormale.setColor(Color.parseColor("#1A16A34A"));
        paintZoneNormale.setStyle(Paint.Style.FILL);

        paintCourbe.setColor(Color.parseColor("#0F766E"));
        paintCourbe.setStrokeWidth(2.8f * d);
        paintCourbe.setStyle(Paint.Style.STROKE);

        paintPoint.setColor(Color.parseColor("#0F766E"));
        paintPoint.setStyle(Paint.Style.FILL);

        paintTexte.setColor(Color.parseColor("#334155"));
        paintTexte.setTextSize(11f * d);
    }

    public void definirMesures(List<MesureImc> mesuresDesc) {
        points.clear();
        if (mesuresDesc != null) {
            points.addAll(mesuresDesc);
            Collections.reverse(points);
        }
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (points.isEmpty()) return;

        float d = getResources().getDisplayMetrics().density;
        float left = 38f * d, right = getWidth() - 18f * d;
        float top = 22f * d, bottom = getHeight() - 26f * d;
        float w = right - left, h = bottom - top;
        if (w <= 0 || h <= 0) return;

        double minV = 15.0, maxV = 35.0;
        for (MesureImc m : points) {
            if (m.imc - 2 < minV) minV = Math.max(5.0, m.imc - 2);
            if (m.imc + 2 > maxV) maxV = m.imc + 2;
        }

        float yNormHaut = (float) (bottom - ((24.9 - minV) / (maxV - minV)) * h);
        float yNormBas = (float) (bottom - ((18.5 - minV) / (maxV - minV)) * h);
        canvas.drawRect(left, Math.max(top, yNormHaut), right, Math.min(bottom, yNormBas), paintZoneNormale);

        canvas.drawLine(left, top, left, bottom, paintAxe);
        canvas.drawLine(left, bottom, right, bottom, paintAxe);

        paintTexte.setTextAlign(Paint.Align.RIGHT);
        canvas.drawText(String.format(Locale.FRANCE, "%.0f", maxV), left - 6f * d, top + 8f * d, paintTexte);
        canvas.drawText("25", left - 6f * d, yNormHaut + 4f * d, paintTexte);
        canvas.drawText("18.5", left - 6f * d, yNormBas + 4f * d, paintTexte);
        canvas.drawText(String.format(Locale.FRANCE, "%.0f", minV), left - 6f * d, bottom, paintTexte);

        Path chemin = new Path();
        int n = points.size();
        for (int i = 0; i < n; i++) {
            MesureImc m = points.get(i);
            float x = n == 1 ? left + w / 2f : left + (w * i) / (n - 1);
            float y = (float) (bottom - ((m.imc - minV) / (maxV - minV)) * h);

            if (i == 0) chemin.moveTo(x, y);
            else chemin.lineTo(x, y);
        }
        canvas.drawPath(chemin, paintCourbe);

        paintTexte.setTextAlign(Paint.Align.CENTER);
        int pasLabel = Math.max(1, n / 4);
        for (int i = 0; i < n; i++) {
            MesureImc m = points.get(i);
            float x = n == 1 ? left + w / 2f : left + (w * i) / (n - 1);
            float y = (float) (bottom - ((m.imc - minV) / (maxV - minV)) * h);
            canvas.drawCircle(x, y, 4.2f * d, paintPoint);
            if (i == 0 || i == n - 1 || i % pasLabel == 0) {
                canvas.drawText(String.format(Locale.FRANCE, "%.1f", m.imc), x, y - 8f * d, paintTexte);
                canvas.drawText(fmtDate.format(new Date(m.date)), x, bottom + 15f * d, paintTexte);
            }
        }
    }
}
