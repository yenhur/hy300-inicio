package com.android.launcher.hy300;

import android.app.Activity;
import android.content.*;
import android.os.*;
import android.view.*;
import android.widget.*;
import java.text.SimpleDateFormat;
import java.util.*;

/** Pantalla de inicio (8 botones) y vista de todas las apps. */
public final class Inicio extends Activity {
    static Inicio delante;
    boolean todas, fondos; String item; int boton; private int eligiendo = -1; private String moviendo; private List<String> antes, vis; private boolean largo;
    private FrameLayout raiz; private Panel panel; private TextView hora, fecha, titular, detalle; private final Handler h = new Handler();
    private final Runnable tic = new Runnable() { public void run() { servicio(); reloj(); h.postDelayed(this, Servicio.yo == null ? 3000 : 10000); } };

    @Override protected void onCreate(Bundle b) { super.onCreate(b); raiz = new FrameLayout(this); setContentView(raiz); boton = 0; leer(getIntent()); }
    @Override protected void onNewIntent(Intent i) { super.onNewIntent(i); leer(i); pintar(); }
    private void leer(Intent i) { eligiendo = -1; if (moviendo != null) soltar(true); todas = "todas".equals(i.getStringExtra("ver")); fondos = "fondos".equals(i.getStringExtra("ver")); noRecibir(); if (fondos) buscarFotos(); if (fondos && !puedeLeer()) requestPermissions(new String[]{android.Manifest.permission.READ_EXTERNAL_STORAGE}, 1); }
    private boolean puedeLeer() { return checkSelfPermission(android.Manifest.permission.READ_EXTERNAL_STORAGE) == android.content.pm.PackageManager.PERMISSION_GRANTED; }
    @Override public void onRequestPermissionsResult(int n, String[] p, int[] r) { if (fondos) buscarFotos(); }
    @Override protected void onResume() { super.onResume(); delante = this; Servicio.actual = null; U.tema(this); servicio(); pintar(); h.post(tic); if (Servicio.yo != null) Servicio.yo.filtro(); }
    @Override protected void onPause() { super.onPause(); noRecibir(); if (delante == this) delante = null; h.removeCallbacks(tic); cerrarPanel(); }
    /** Vuelve a activar nuestro servicio si el sistema lo quito, sin tocar los demas.
     *  com.chiptrip.assist/.MyService solo hace una cosa: borrar cada pocos segundos cualquier servicio de accesibilidad
     *  que no sea el suyo. Se detiene; su servicio de flechas sigue activo. Vuelve al reiniciar, por eso se repite aqui. */
    private int sinServicio;
    private void servicio() {
        try { stopService(new Intent().setClassName("com.chiptrip.assist", "com.chiptrip.assist.MyService")); } catch (Exception e) { }
        if (Servicio.yo != null) return; String s = getPackageName() + "/" + Servicio.class.getName(), k = android.provider.Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES;
        try { ContentResolver r = getContentResolver(); String a = android.provider.Settings.Secure.getString(r, k); if (a == null) a = ""; if (a.contains(getPackageName() + "/")) {
            // En la lista pero sin conectar (el proceso murio): quitarlo y volver a ponerlo obliga a Android a reconectarlo.
            if (++sinServicio < 2) return; sinServicio = 0; List<String> l = new ArrayList<>(Arrays.asList(a.split(":"))); l.removeIf(x -> x.startsWith(getPackageName() + "/")); android.provider.Settings.Secure.putString(r, k, String.join(":", l)); h.postDelayed(this::servicio, 1500); return; }
            sinServicio = 0; android.provider.Settings.Secure.putString(r, k, a.isEmpty() ? s : a + ":" + s); android.provider.Settings.Secure.putInt(r, "accessibility_enabled", 1); } catch (SecurityException e) { }
    }
    boolean ocupado() { return fondos || eligiendo >= 0 || moviendo != null; }

    void reloj() {
        if (hora == null) return; Date d = new Date(); Locale es = new Locale("es");
        hora.setText(new SimpleDateFormat(D.n(this, "h12", 0) == 1 ? "h:mm a" : "H:mm", es).format(d)); fecha.setText(new SimpleDateFormat("EEEE, d 'de' MMMM", es).format(d));
    }
    void pintar() { raiz.removeAllViews(); hora = null; raiz.setBackgroundColor(U.fondo); if (fondos && rec != null) vRecibir(); else if (fondos) vFondos(); else if (todas) vTodas(); else { ponerFondo(); vInicio(); } if (panel != null) ponerPanel(); }

    /** Imagen del inicio. Atenuar siempre oscurece; nunca aclara la foto. */
    void ponerFondo() {
        if (todas || fondos) return; View v = raiz.findViewWithTag("fondo"); if (v != null) raiz.removeView(v); android.graphics.drawable.Drawable d = Fondo.actual(this); if (d == null) return;
        ImageView i = new ImageView(this); i.setTag("fondo"); i.setScaleType(ImageView.ScaleType.CENTER_CROP); i.setImageDrawable(d); int a = Math.round(U.velo(this) * 2.55f); i.setForeground(new android.graphics.drawable.ColorDrawable(a << 24)); raiz.addView(i, 0, new FrameLayout.LayoutParams(-1, -1));
    }
    private List<android.net.Uri> fotos; private int fsel = -1; private Recibir rec;
    private void buscarFotos() { fotos = null; fsel = -1; Fondo.buscar(this, puedeLeer(), l -> { fotos = l; if (fondos && rec == null) pintar(); }); }
    private void usar(android.net.Uri u) { Fondo.guardar(this, u, () -> { fondos = false; pintar(); }, () -> U.avisar(this, "No se pudo leer esa imagen")); }
    private void vFondos() {
        LinearLayout l = U.caja(this, true); l.setPadding(U.u(64), U.u(44), U.u(64), 0); TextView t = U.t(this, "Elige el fondo del inicio", 40, U.texto); t.setPadding(0, U.u(8), 0, U.u(18)); l.addView(t);
        ScrollView s = new ScrollView(this); s.setVerticalScrollBarEnabled(false); s.setFocusable(false); LinearLayout r = U.caja(this, true); r.setPadding(0, 0, 0, U.u(40)); s.addView(r); l.addView(s, U.lp(-1, 0, 1));
        List<android.net.Uri> im = fotos == null ? new ArrayList<>() : fotos; int nf = im.size(), tot = 1 + nf + U.FONDOS.length; LinearLayout fila = null; View foco = null; boolean hayRec = false;
        // Primero enviar una foto, luego las fotos propias y al final los fondos incluidos
        for (int i = 0; i < tot; i++) {
            if (i % 4 == 0) { fila = U.caja(this, false); r.addView(fila, U.lp(-1, -2, 0)); }
            final int pos = i, n = i - 1 - nf; final android.net.Uri u = i > 0 && n < 0 ? im.get(i - 1) : null;
            FrameLayout c = U.foco(new FrameLayout(this), U.capa, () -> { if (pos == 0) recibir(); else if (u != null) usar(u); else { D.n(this, "fondo", n, true); fondos = false; pintar(); } });
            c.setPadding(U.u(6), U.u(6), U.u(6), U.u(6)); c.setOnFocusChangeListener((v, si) -> { if (si) fsel = pos; });
            if (i == 0) {
                LinearLayout e = U.caja(this, true); e.setGravity(Gravity.CENTER); e.setDuplicateParentStateEnabled(true); e.addView(U.icono(this, "*conexion", 56)); TextView x = U.t(this, "Enviar una foto", 22, U.texto); x.setPadding(0, U.u(12), 0, 0); e.addView(x, U.lp(-2, -2, 0)); c.addView(e, new FrameLayout.LayoutParams(-1, -1));
            } else {
                ImageView v = new ImageView(this); v.setScaleType(ImageView.ScaleType.CENTER_CROP); c.addView(v, new FrameLayout.LayoutParams(-1, -1));
                if (u != null) { c.setContentDescription("Foto " + i); Fondo.miniatura(v, u); if (Fondo.esRecibida(this, u)) { hayRec = true; c.setOnLongClickListener(w -> { new java.io.File(u.getPath()).delete(); U.avisar(this, "Foto borrada"); buscarFotos(); return true; }); } }
                else { v.setImageDrawable(U.incluido(n)); TextView x = U.t(this, U.FONDOS[n], 21, 0); x.setDuplicateParentStateEnabled(false); x.setTextColor(n == 0 ? U.texto : 0xffffffff); x.setPadding(U.u(12), 0, 0, U.u(10)); c.addView(x, new FrameLayout.LayoutParams(-2, -2, Gravity.BOTTOM)); }
            }
            LinearLayout.LayoutParams p = U.lp(0, U.u(166), 1); p.setMargins(U.u(7), U.u(7), U.u(7), U.u(7)); fila.addView(c, p); if (i == Math.max(0, Math.min(fsel, tot - 1))) foco = c;
        }
        for (int i = fila.getChildCount(); i < 4; i++) { LinearLayout.LayoutParams p = U.lp(0, 1, 1); p.setMargins(U.u(7), 0, U.u(7), 0); fila.addView(new Space(this), p); }
        if (fotos != null && (nf == 0 || hayRec)) { TextView x = U.t(this, hayRec ? "Mantén pulsado OK sobre una foto enviada para borrarla." : "Aquí también aparecen las fotos del proyector y de una memoria USB conectada.", 22, U.suave); x.setPadding(U.u(7), U.u(16), 0, 0); r.addView(x); }
        raiz.addView(l); final View f = foco; f.requestFocus(); f.post(() -> { if (f.isAttachedToWindow()) f.requestFocus(); });
    }
    private void recibir() {
        if (Recibir.ip() == null) { U.avisar(this, "Conecta el proyector al Wi-Fi primero"); return; }
        noRecibir(); rec = new Recibir(this, f -> { noRecibir(); usar(android.net.Uri.fromFile(f)); }, () -> { noRecibir(); U.avisar(this, "Se cerró la recepción. Vuelve a abrirla."); if (fondos) pintar(); }); rec.start(); pintar();
    }
    private void noRecibir() { if (rec != null) { rec.cerrar(); rec = null; } raiz.setKeepScreenOn(false); }
    private void vRecibir() {
        raiz.setKeepScreenOn(true); LinearLayout l = U.caja(this, true); l.setPadding(U.u(64), U.u(52), U.u(64), U.u(40));
        l.addView(U.t(this, "Enviar una foto", 40, U.texto)); String[] p = {"1. Conecta el celular o el PC a la misma red Wi-Fi y abre esta dirección en el navegador:", "http://" + Recibir.ip() + ":" + Recibir.PUERTO, "2. Elige la foto y escribe este código:", rec.codigo};
        for (int i = 0; i < 4; i++) { TextView t = U.t(this, p[i], i % 2 == 0 ? 26 : i == 1 ? 56 : 96, i % 2 == 0 ? U.suave : U.texto); if (i == 3) t.setLetterSpacing(.15f); t.setPadding(0, U.u(i % 2 == 0 ? 36 : 12), 0, 0); l.addView(t); } // sin estado de foco: todo es texto fijo
        l.addView(new Space(this), U.lp(1, 0, 1)); l.addView(U.t(this, "La foto se pondrá sola. Pulsa Volver para cancelar.", 24, U.suave)); for (int i = 0; i < l.getChildCount(); i++) l.getChildAt(i).setDuplicateParentStateEnabled(false);
        l.setFocusable(true); l.setDefaultFocusHighlightEnabled(false); raiz.addView(l); l.requestFocus();
    }

    private void vInicio() {
        LinearLayout l = U.caja(this, true); l.setPadding(U.u(64), U.u(56), U.u(64), U.u(56));
        LinearLayout e = U.caja(this, false); e.setGravity(Gravity.CENTER_VERTICAL); e.addView(hora = U.t(this, "", 44, U.texto), U.lp(0, -2, 1)); e.addView(fecha = U.t(this, "", 24, U.suave)); l.addView(e);
        l.addView(new Space(this), U.lp(1, 0, 1)); titular = U.t(this, "", 112, U.texto); titular.setSingleLine(); titular.setEllipsize(android.text.TextUtils.TruncateAt.END); l.addView(titular);
        detalle = U.t(this, "", 24, U.suave); detalle.setPadding(0, U.u(14), 0, U.u(44)); l.addView(detalle);
        LinearLayout f = U.caja(this, false); List<String> b = D.botones(this);
        for (int i = 0; i < 8; i++) {
            final int n = i; final String k = b.get(i); FrameLayout t = U.foco(new FrameLayout(this), k.isEmpty() ? 0 : U.capa, () -> pulsar(n, k)); t.setContentDescription(D.nombre(this, k));
            t.addView(U.icono(this, k, 60), new FrameLayout.LayoutParams(U.u(60), U.u(60), Gravity.CENTER)); t.setOnLongClickListener(v -> { menu(null); return true; });
            t.setOnFocusChangeListener((v, si) -> { if (si) { boton = n; titular.setText(D.nombre(this, k)); detalle.setText(D.detalle(k)); } });
            LinearLayout.LayoutParams p = U.lp(U.u(130), U.u(130), 0); p.rightMargin = U.u(16); f.addView(t, p);
        }
        l.addView(f); raiz.addView(l); reloj();
        // Sobre una imagen, el texto secundario necesita mas contraste
        if (raiz.findViewWithTag("fondo") != null) for (TextView x : new TextView[]{hora, fecha, titular, detalle}) { x.setTextColor(0xfff4f7f6); x.setShadowLayer(U.u(7), 0, U.u(1), 0xe6000000); } f.getChildAt(boton).requestFocus();
        titular.setText(D.nombre(this, b.get(boton))); detalle.setText(D.detalle(b.get(boton)));
    }
    private void pulsar(int n, String k) {
        if (k.isEmpty()) elegir(n); else if (k.equals("*todas")) { todas = true; pintar(); } else if (D.funcion(k)) menu(k.substring(1)); else abrir(k);
    }
    private void abrir(String k) { Intent i = D.abrir(this, k); try { startActivity(i); } catch (Exception e) { U.avisar(this, "No se pudo abrir"); } }
    void elegir(int n) { eligiendo = n; todas = true; item = D.botones(this).get(n); pintar(); }
    void mover(String k) { antes = D.apps(this, true); D.lista(this, "orden", antes); D.n(this, "az", 0, true); moviendo = item = k; todas = true; pintar(); }
    private void soltar(boolean deshacer) { if (deshacer) D.lista(this, "orden", antes); moviendo = null; }

    private void vTodas() {
        final boolean lista = D.n(this, "lista", 0) == 1, el = eligiendo >= 0; vis = new ArrayList<>(); if (el) vis.addAll(Arrays.asList(D.FUNC)); vis.addAll(D.apps(this, false));
        LinearLayout l = U.caja(this, true); l.setPadding(U.u(64), U.u(44), U.u(64), 0); LinearLayout e = U.caja(this, false); e.setGravity(Gravity.CENTER_VERTICAL); e.setMinimumHeight(U.u(60));
        TextView t = U.t(this, moviendo != null ? "Mueve " + D.nombre(this, moviendo) + " con las flechas y pulsa OK" : el ? "Elige qué poner en el botón " + (eligiendo + 1) : "Todas las apps", 40, U.texto); t.setSingleLine(); e.addView(t, U.lp(0, -2, 1));
        if (moviendo == null) {
            if (el) arriba(e, "Dejar vacío", () -> poner("")); else arriba(e, D.n(this, "az", 0) == 1 ? "Orden: A-Z" : "Orden: el mío", () -> { D.n(this, "az", 1 - D.n(this, "az", 0), true); pintar(); });
            arriba(e, lista ? "Ver en iconos" : "Ver en lista", () -> { D.n(this, "lista", lista ? 0 : 1, true); pintar(); });
        }
        l.addView(e); ScrollView s = new ScrollView(this); s.setVerticalScrollBarEnabled(false); s.setFocusable(false); LinearLayout r = U.caja(this, true); r.setPadding(0, U.u(18), 0, U.u(40)); s.addView(r); l.addView(s, U.lp(-1, 0, 1));
        List<String> b = D.botones(this); LinearLayout fila = null; View foco = null;
        for (int i = 0; i < vis.size(); i++) {
            final String k = vis.get(i); LinearLayout c; int en = b.indexOf(k); Runnable al = () -> { if (moviendo != null) return; if (el) poner(k); else abrir(k); };
            if (lista) { c = U.op(this, k, D.nombre(this, k), en >= 0 ? "En el botón " + (en + 1) : null, al); r.addView(c, U.lp(-1, -2, 0)); }
            else {
                if (i % 6 == 0) { fila = U.caja(this, false); r.addView(fila, U.lp(-1, -2, 0)); }
                c = U.foco(U.caja(this, true), U.capa, al); c.setGravity(Gravity.CENTER); c.addView(U.icono(this, k, 60)); TextView n = U.t(this, D.nombre(this, k), 21, U.texto); n.setGravity(Gravity.CENTER); n.setMaxLines(2); n.setEllipsize(android.text.TextUtils.TruncateAt.END); n.setPadding(U.u(6), U.u(12), U.u(6), 0); c.addView(n);
                LinearLayout.LayoutParams p = U.lp(0, U.u(150), 1); p.setMargins(U.u(7), U.u(7), U.u(7), U.u(7)); fila.addView(c, p);
            }
            if (k.equals(moviendo)) { android.graphics.drawable.GradientDrawable g = new android.graphics.drawable.GradientDrawable(); g.setCornerRadius(U.u(10)); g.setColor(U.luz); g.setStroke(U.u(5), U.suave, U.u(14), U.u(8)); c.setBackground(g); }
            c.setOnLongClickListener(v -> { if (!ocupado()) menu(null); return true; }); c.setOnFocusChangeListener((v, si) -> { if (si) item = k; }); if (i == 0 || k.equals(item)) foco = c;
        }
        if (fila != null) for (int i = fila.getChildCount(); i < 6; i++) { LinearLayout.LayoutParams p = U.lp(0, 1, 1); p.setMargins(U.u(7), 0, U.u(7), 0); fila.addView(new Space(this), p); }
        raiz.addView(l); if (foco != null) { final View v = foco; v.requestFocus(); v.post(() -> { if (panel == null && v.isAttachedToWindow()) v.requestFocus(); }); }
    }
    private void arriba(LinearLayout e, String s, Runnable r) { FrameLayout f = U.foco(new FrameLayout(this), 0, r); f.setPadding(U.u(16), U.u(12), U.u(16), U.u(12)); f.addView(U.t(this, s, 24, U.texto)); e.addView(f); }
    private void poner(String k) {
        List<String> b = D.botones(this); int ya = k.isEmpty() ? -1 : b.indexOf(k); if (ya >= 0 && ya != eligiendo) b.set(ya, b.get(eligiendo)); b.set(eligiendo, k); D.lista(this, "botones", b); boton = eligiendo; eligiendo = -1; todas = false; pintar();
    }

    void menu(String seccion) { if (ocupado()) return; if (Servicio.yo != null) { Servicio.yo.abrir(seccion); return; } cerrarPanel(); panel = new Panel(this, this, null, seccion, this::cerrarPanel); ponerPanel(); panel.primero(); }
    private void ponerPanel() { raiz.addView(panel, new FrameLayout.LayoutParams(U.u(640), -1, Gravity.RIGHT)); }
    void cerrarPanel() { if (panel != null) { raiz.removeView(panel); panel = null; View f = raiz.findFocus(); if (f == null) pintar(); } }

    @Override public boolean dispatchKeyEvent(KeyEvent e) {
        int k = e.getKeyCode(); boolean baja = e.getAction() == KeyEvent.ACTION_DOWN; if (panel != null) return panel.dispatchKeyEvent(e) || super.dispatchKeyEvent(e);
        if (k == KeyEvent.KEYCODE_MENU) { if (baja && e.getRepeatCount() == 0) menu(null); return true; }
        if (moviendo != null) {
            boolean lista = D.n(this, "lista", 0) == 1; int d = k == KeyEvent.KEYCODE_DPAD_LEFT ? (lista ? 0 : -1) : k == KeyEvent.KEYCODE_DPAD_RIGHT ? (lista ? 0 : 1) : k == KeyEvent.KEYCODE_DPAD_UP ? (lista ? -1 : -6) : k == KeyEvent.KEYCODE_DPAD_DOWN ? (lista ? 1 : 6) : 0;
            if (baja && d != 0) { int i = vis.indexOf(moviendo), j = i + d; if (j >= 0 && j < vis.size()) { vis.remove(i); vis.add(j, moviendo); List<String> o = new ArrayList<>(vis); for (String x : D.lista(this, "ocultas")) o.add(x); D.lista(this, "orden", o); pintar(); } return true; }
            if (k == KeyEvent.KEYCODE_DPAD_CENTER || k == KeyEvent.KEYCODE_ENTER || k == KeyEvent.KEYCODE_BACK) { if (baja && e.getRepeatCount() == 0) largo = true; if (!baja && largo) { largo = false; soltar(k == KeyEvent.KEYCODE_BACK); pintar(); } return true; }
            return true;
        }
        if (baja && !todas && !fondos && k == KeyEvent.KEYCODE_DPAD_DOWN) { todas = true; pintar(); return true; }
        return super.dispatchKeyEvent(e);
    }
    @Override public void onBackPressed() { if (rec != null) { noRecibir(); pintar(); } else if (fondos) { fondos = false; pintar(); } else if (todas) { todas = false; eligiendo = -1; pintar(); } }
}
