package com.android.launcher.hy300;

import android.content.res.ColorStateList;
import android.graphics.*;
import android.graphics.drawable.Drawable;

/** Inicial dentro de un marco, para las apps sin icono de linea propio. */
final class Letra extends Drawable {
    private final Paint p = new Paint(1); private final String l; private ColorStateList t;
    Letra(String nombre) { l = nombre.isEmpty() ? "?" : nombre.substring(0, 1).toUpperCase(); p.setColor(-1); p.setTextAlign(Paint.Align.CENTER); p.setStrokeJoin(Paint.Join.ROUND); }
    @Override public void draw(Canvas c) {
        Rect b = getBounds(); float k = b.width() / 24f; c.save(); c.translate(b.left, b.top); c.scale(k, k);
        p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(1.8f); c.drawRoundRect(3, 3, 21, 21, 5, 5, p); p.setStyle(Paint.Style.FILL); p.setTextSize(14); c.drawText(l, 12, 17, p); c.restore();
    }
    @Override public void setTintList(ColorStateList x) { t = x; onStateChange(getState()); invalidateSelf(); }
    @Override public boolean isStateful() { return true; }
    @Override protected boolean onStateChange(int[] s) { if (t == null) return false; p.setColor(t.getColorForState(s, t.getDefaultColor())); invalidateSelf(); return true; }
    @Override public void setAlpha(int a) { p.setAlpha(a); }
    @Override public void setColorFilter(ColorFilter f) { p.setColorFilter(f); }
    @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
}
