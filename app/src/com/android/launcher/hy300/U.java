package com.android.launcher.hy300;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.*;
import android.graphics.drawable.*;
import android.view.*;
import android.widget.*;

/** Piezas visuales. Lo enfocado es lo iluminado: no hay color de acento. */
final class U {
    static int fondo, capa, linea, texto, suave, luz, sobre;
    static float e = .8f;
    /** Cada tema: nombre y fondo, capa, linea, texto, suave, seleccion, texto sobre la seleccion. */
    static final String[] TEMAS = {"Noche", "Día", "Negro", "Océano", "Vino", "Violeta", "Café"};
    private static final int[][] T = {
        {0xff0f1b1c, 0xff182829, 0xff2c4041, 0xffe6eeea, 0xff9db0ab, 0xffffffff, 0xff0f1b1c}, {0xffdce5e1, 0xffeef3f0, 0xffb3c3bd, 0xff13211f, 0xff4a5e59, 0xff13211f, 0xffffffff},
        {0xff000000, 0xff1a1a1a, 0xff333333, 0xfff2f2f2, 0xffa8a8a8, 0xffffffff, 0xff000000}, {0xff0a1a2e, 0xff142a45, 0xff27456b, 0xffe8f1fb, 0xff9db5d0, 0xff8fd0ff, 0xff0a1a2e},
        {0xff260d14, 0xff3a1720, 0xff5c2a36, 0xfffbeaec, 0xffcfa5ad, 0xffffb3bd, 0xff260d14}, {0xff1a1230, 0xff2a1f49, 0xff453672, 0xfff0ebfb, 0xffb5a8d6, 0xffd0b8ff, 0xff1a1230},
        {0xff1f1610, 0xff33261c, 0xff54402f, 0xfff8efe4, 0xffc6b09a, 0xffffc98a, 0xff1f1610}};
    static final String[] SEL = {"Del tema", "Amarillo", "Naranja", "Coral", "Rosa", "Violeta", "Celeste", "Turquesa", "Verde"};
    private static final int[] SC = {0, 0xffffd84d, 0xffffa64d, 0xffff8a75, 0xffff9ecb, 0xffc4a8ff, 0xff7fc8ff, 0xff5fe0d0, 0xff8fe07a};
    /** Fondos incluidos: "1" en adelante. "0" es color liso y "img" la imagen elegida. */
    static final String[] FONDOS = {"Color liso", "Amanecer", "Mar profundo", "Aurora", "Atardecer", "Bosque"};
    private static final int[][] G = {null, {0xff2b1b4d, 0xffb0507a, 0xfff2a65a}, {0xff03142b, 0xff0b4a6f, 0xff1f9aa8}, {0xff071a2b, 0xff14705f, 0xff6a3fa0}, {0xff3a0f2e, 0xffb13a3a, 0xfff09a3e}, {0xff0a1f14, 0xff1f5a38, 0xff9bbf5a}};
    static Drawable incluido(int i) { return i <= 0 || i >= G.length ? new ColorDrawable(fondo) : new GradientDrawable(GradientDrawable.Orientation.BL_TR, G[i]); }
    /** Atenuacion opcional del fondo: parte de 0, la foto se ve tal cual. */
    static int velo(Context c) { return D.n(c, "atenuar", 0); }
    static void tema(Context c) {
        e = c.getResources().getDisplayMetrics().widthPixels / 1280f;
        int[] t = T[Math.min(D.n(c, "tema", D.n(c, "dia", 0)), T.length - 1)]; fondo = t[0]; capa = t[1]; linea = t[2]; texto = t[3]; suave = t[4]; luz = t[5]; sobre = t[6];
        int s = D.n(c, "sel", 0); if (s > 0 && s < SC.length) { luz = SC[s]; sobre = 0xff10181a; }
    }
    static int u(float v) { return Math.round(v * e); }
    static ColorStateList color(int normal) { return new ColorStateList(new int[][]{{android.R.attr.state_focused}, {}}, new int[]{sobre, normal}); }
    static Drawable forma(int color, float r) { GradientDrawable g = new GradientDrawable(); g.setColor(color); g.setCornerRadius(u(r)); return g; }
    static Drawable fondo(int normal) { StateListDrawable s = new StateListDrawable(); s.addState(new int[]{android.R.attr.state_focused}, forma(luz, 10)); s.addState(new int[]{}, forma(normal, 10)); return s; }
    static TextView t(Context c, CharSequence s, float tam, int color) {
        TextView v = new TextView(c); v.setText(s); v.setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX, u(tam)); v.setTextColor(color(color)); v.setDuplicateParentStateEnabled(true); v.setIncludeFontPadding(false); return v;
    }
    static <V extends View> V foco(V v, int normal, Runnable r) {
        v.setFocusable(true); v.setClickable(true); v.setBackground(fondo(normal)); v.setDefaultFocusHighlightEnabled(false);
        v.setOnClickListener(x -> r.run()); v.setOnHoverListener((x, ev) -> { if (ev.getAction() == MotionEvent.ACTION_HOVER_ENTER && x.getTag(R.id.riel) == null) x.requestFocus(); return false; });
        return v;
    }
    static ImageView icono(Context c, String k, int tam) {
        ImageView i = new ImageView(c); i.setImageDrawable(D.icono(c, k)); i.setDuplicateParentStateEnabled(true);
        if (D.linea(c, k)) i.setImageTintList(color(texto)); i.setLayoutParams(new LinearLayout.LayoutParams(u(tam), u(tam))); return i;
    }
    static LinearLayout caja(Context c, boolean vertical) { LinearLayout l = new LinearLayout(c); l.setOrientation(vertical ? 1 : 0); return l; }
    static LinearLayout.LayoutParams lp(int w, int h, float peso) { return new LinearLayout.LayoutParams(w, h, peso); }
    static void avisar(Context c, String s) { Toast.makeText(c, s, Toast.LENGTH_LONG).show(); }

    /** Fila de opcion con valor a la derecha. */
    static LinearLayout op(Context c, String pkg, String izq, String der, Runnable r) {
        LinearLayout l = foco(caja(c, false), 0, r); l.setGravity(Gravity.CENTER_VERTICAL); l.setMinimumHeight(u(58)); l.setPadding(u(16), u(9), u(16), u(9));
        if (pkg != null) { ImageView i = icono(c, pkg, 34); ((LinearLayout.LayoutParams) i.getLayoutParams()).rightMargin = u(16); l.addView(i); }
        TextView a = t(c, izq, 24, texto); a.setMaxLines(2); l.addView(a, lp(0, -2, 1)); if (der != null) l.addView(t(c, der, 24, suave)); return l;
    }
    interface Cambio { void a(int v); }
    static final class Barra extends LinearLayout {
        int v; final int min; final Cambio al; final TextView num; final Paint pin = new Paint(1);
        Barra(Context c, String n, int valor, int min, Cambio al) {
            super(c); this.v = valor; this.min = min; this.al = al; foco(this, 0, () -> {}); setPadding(u(16), u(12), u(16), u(28)); setWillNotDraw(false);
            addView(t(c, n, 24, texto), lp(0, -2, 1)); addView(num = t(c, "" + v, 24, texto));
        }
        void pon(int x) { v = Math.max(min, Math.min(100, x)); num.setText("" + v); al.a(v); invalidate(); }
        @Override public boolean onKeyDown(int k, KeyEvent ev) {
            if (k == KeyEvent.KEYCODE_DPAD_LEFT) { pon(v - 5); return true; } if (k == KeyEvent.KEYCODE_DPAD_RIGHT) { pon(v + 5); return true; } return super.onKeyDown(k, ev);
        }
        @Override public boolean onTouchEvent(MotionEvent ev) { float a = u(16), w = getWidth() - 2 * a; pon(Math.round((ev.getX() - a) / w * 20) * 5); return true; }
        @Override protected void onFocusChanged(boolean g, int d, Rect r) { super.onFocusChanged(g, d, r); invalidate(); }
        @Override protected void onDraw(Canvas k) {
            float a = u(16), w = getWidth() - 2 * a, y = getHeight() - u(18), h = u(8); pin.setColor(isFocused() ? sobre : texto); pin.setAlpha(64);
            k.drawRoundRect(a, y, a + w, y + h, h / 2, h / 2, pin); pin.setAlpha(255); k.drawRoundRect(a, y, a + w * v / 100f, y + h, h / 2, h / 2, pin);
        }
    }
}
