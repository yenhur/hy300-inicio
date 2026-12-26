package com.android.launcher.hy300;

import android.bluetooth.BluetoothAdapter;
import android.content.*;
import android.media.AudioManager;
import android.net.Uri;
import android.net.wifi.WifiManager;
import android.provider.Settings;
import android.view.*;
import android.widget.*;
import java.io.*;
import java.util.*;

/** Menu lateral. Vive en la ventana del servicio o, si no esta activo, dentro del inicio. */
final class Panel extends LinearLayout {
    static final String FAB = "com.chiptrip.settings.pro";
    final Runnable cerrar; final Inicio ini; final String app; String sec; String icono; int boton = -1; private int pulsada = -1; private boolean quieto;
    final LinearLayout riel, ops; final ScrollView rollo;

    /** ini: pantalla de inicio si esta delante. app: paquete en pantalla, o null. */
    Panel(Context c, Inicio ini, String app, String seccion, Runnable cerrar) {
        super(c); this.ini = ini; this.app = app; this.cerrar = cerrar;
        if (ini != null) { if (ini.todas) icono = ini.item; else boton = ini.boton; }
        riel = U.caja(c, true); riel.setPadding(U.u(12), U.u(36), U.u(12), 0); addView(riel, U.lp(U.u(180), -1, 0));
        rollo = new ScrollView(c); rollo.setVerticalScrollBarEnabled(false); rollo.setFocusable(false); ops = U.caja(c, true); ops.setPadding(U.u(20), U.u(36), U.u(20), U.u(36)); rollo.addView(ops); addView(rollo, U.lp(0, -1, 1));
        armar(); sec = seccion != null ? seccion : (String) riel.getChildAt(0).getTag(); pintar(0);
    }
    private void armar() {
        setBackgroundColor(U.fondo); riel.setBackgroundColor(U.capa); riel.removeAllViews();
        if (boton >= 0) sec("esta", "Botón " + (boton + 1)); else if (icono != null || app != null) sec("esta", "Esta app");
        sec("apps", "Apps"); sec("conexion", "Conexión"); sec("proyector", "Proyector"); sec("estado", "Estado"); sec("diseno", "Diseño"); sec("general", "General");
    }
    private void sec(String k, String n) {
        FrameLayout f = U.foco(new FrameLayout(getContext()), 0, () -> { ir(k); primero(); }); f.setTag(k); f.setTag(R.id.riel, k); f.setPadding(U.u(14), U.u(15), U.u(6), U.u(15)); f.addView(U.t(getContext(), n, 24, U.suave));
        f.setOnFocusChangeListener((v, si) -> { if (si && !quieto && !k.equals(sec)) ir(k); }); riel.addView(f, U.lp(-1, -2, 0));
    }
    private void ir(String k) { sec = k; pintar(-1); }
    private View activo() { return riel.findViewWithTag(sec); }
    void primero() { for (int i = 0; i < ops.getChildCount(); i++) if (ops.getChildAt(i).isFocusable()) { ops.getChildAt(i).requestFocus(); return; } }
    private int indice() { View f = ops.getFocusedChild(); return f == null ? -1 : ops.indexOfChild(f); }
    /** foco: posicion a enfocar tras repintar; -1 no toca el foco. */
    private void pintar(int foco) {
        quieto = true; // al vaciar la lista el foco pasa un instante por el riel: no debe cambiar de seccion
        for (int i = 0; i < riel.getChildCount(); i++) { FrameLayout f = (FrameLayout) riel.getChildAt(i); ((TextView) f.getChildAt(0)).setTextColor(U.color(f.getTag().equals(sec) ? U.texto : U.suave)); }
        ops.removeAllViews(); rollo.scrollTo(0, 0);
        switch (sec) { case "esta": esta(); break; case "apps": apps(); break; case "conexion": conexion(); break; case "proyector": proyector(); break; case "estado": estado(); break; case "diseno": diseno(); break; default: general(); }
        if (foco >= 0) { View v = ops.getChildAt(Math.min(foco, ops.getChildCount() - 1)); if (v != null && v.isFocusable()) v.requestFocus(); else primero(); }
        quieto = false;
    }
    private void op(String n, String v, Runnable r) { ops.addView(U.op(getContext(), null, n, v, r), U.lp(-1, -2, 0)); }
    private void cambia(String n, String v, Runnable r) { op(n, v, () -> { int i = indice(); r.run(); pintar(Math.max(0, i)); }); }
    private void barra(String n, int v, int min, U.Cambio c) { ops.addView(new U.Barra(getContext(), n, v, min, c), U.lp(-1, -2, 0)); }
    private void titulo(String s) { TextView t = U.t(getContext(), s, 32, U.texto); t.setPadding(U.u(16), 0, U.u(16), U.u(16)); ops.addView(t); }
    private void nota(String s) { TextView t = U.t(getContext(), s, 20, U.suave); t.setPadding(U.u(16), U.u(12), U.u(16), 0); ops.addView(t); }
    private static String si(boolean b) { return b ? "Sí" : "No"; }

    void lanzar(Intent i) {
        try { getContext().startActivity(i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)); cerrar.run(); } catch (Exception e) { U.avisar(getContext(), "Este proyector no permite abrir esa pantalla"); }
    }
    private void abrir(String pkg) { Intent i = D.abrir(getContext(), pkg); if (i != null) lanzar(i); }
    private void fab(String accion) { lanzar(new Intent("android.chiptrip.settings." + accion).setPackage(FAB)); }
    private void inicio(String extra, String valor) { lanzar(new Intent(getContext(), Inicio.class).putExtra(extra, valor)); }

    private void esta() {
        Context c = getContext();
        if (boton >= 0) {
            List<String> b = D.botones(c); String k = b.get(boton); titulo(D.nombre(c, k));
            op(k.isEmpty() ? "Elegir app o función" : "Cambiar por otra", null, () -> { cerrar.run(); ini.elegir(boton); });
            if (boton > 0) op("Mover a la izquierda", null, () -> correr(-1)); if (boton < 7) op("Mover a la derecha", null, () -> correr(1));
            if (!k.isEmpty()) op("Quitar del inicio", null, () -> { b.set(boton, ""); D.lista(c, "botones", b); cerrar.run(); ini.pintar(); });
        } else if (icono != null) {
            final String k = icono; List<String> b = D.botones(c); int en = b.indexOf(k); titulo(D.nombre(c, k));
            op("Abrir", null, () -> abrir(k)); op("Mover de lugar", null, () -> { cerrar.run(); ini.mover(k); });
            if (en >= 0) cambia("Quitar del inicio", "Botón " + (en + 1), () -> { b.set(en, ""); D.lista(c, "botones", b); });
            else cambia("Poner en el inicio", null, () -> { int v = b.indexOf(""); if (v < 0) U.avisar(c, "Los 8 botones están ocupados. Quita uno primero."); else { b.set(v, k); D.lista(c, "botones", b); } });
            op("Ocultar", null, () -> { List<String> o = D.lista(c, "ocultas"); o.add(k); D.lista(c, "ocultas", o); cerrar.run(); ini.item = null; ini.pintar(); U.avisar(c, "Oculta. Puedes recuperarla en General."); });
            op("Información y desinstalar", null, () -> lanzar(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:" + k))));
        } else if (app != null) {
            final String k = "brillo:" + app; final boolean propio = D.p(c).contains(k); titulo(D.nombre(c, app));
            cambia("Brillo propio", si(propio), () -> { if (propio) D.p(c).edit().remove(k).apply(); else D.n(c, k, D.n(c, "brillo", 100), true); luz(); });
            if (propio) barra("Brillo en esta app", D.n(c, k, 100), 10, v -> { D.n(c, k, v, true); luz(); });
            op("Información de la app", null, () -> lanzar(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:" + app))));
            op("Cerrar e ir al inicio", null, () -> inicio("ver", "inicio"));
        }
    }
    private void correr(int d) { Context c = getContext(); List<String> b = D.botones(c); Collections.swap(b, boton, boton + d); D.lista(c, "botones", b); boton += d; ini.boton = boton; ini.pintar(); ((TextView) ((FrameLayout) riel.getChildAt(0)).getChildAt(0)).setText("Botón " + (boton + 1)); int i = indice(); pintar(Math.max(1, i)); }
    private void apps() {
        Context c = getContext(); ops.addView(U.op(c, "*todas", "Ver todas", null, () -> inicio("ver", "todas")), U.lp(-1, -2, 0));
        Set<String> l = new LinkedHashSet<>(Servicio.recientes); List<String> hay = D.apps(c, false); l.retainAll(hay); int rec = l.size(); l.addAll(hay); int n = 0;
        for (String k : l) { ops.addView(U.op(c, k, D.nombre(c, k), k.equals(app) ? "En pantalla" : n < rec ? "Reciente" : null, () -> abrir(k)), U.lp(-1, -2, 0)); n++; }
    }
    private void conexion() {
        Context c = getContext(); WifiManager w = (WifiManager) c.getApplicationContext().getSystemService(Context.WIFI_SERVICE); BluetoothAdapter b = BluetoothAdapter.getDefaultAdapter();
        op("Wi-Fi", w.isWifiEnabled() ? "Encendido" : "Apagado", () -> fab("WIFI_SETTINGS")); op("Bluetooth", b != null && b.isEnabled() ? "Encendido" : "Apagado", () -> fab("BLUETOOTH"));
        if (D.abrir(c, "com.zeasn.tv.cast") != null) op("Recibir pantalla del celular", null, () -> abrir("com.zeasn.tv.cast"));
        final boolean dns = "hostname".equals(Settings.Global.getString(c.getContentResolver(), "private_dns_mode"));
        cambia("Bloquear anuncios", si(dns), () -> { try { ContentResolver r = c.getContentResolver(); if (!dns) Settings.Global.putString(r, "private_dns_specifier", "dns.adguard-dns.com"); Settings.Global.putString(r, "private_dns_mode", dns ? "opportunistic" : "hostname"); } catch (SecurityException e) { U.avisar(c, "Falta el permiso, se concede desde el PC"); } });
        final boolean pc = "5555".equals(cmd("/system/bin/getprop", "service.adb.tcp.port"));
        cambia("Conexión con el PC", pc ? "Abierta" : "Cerrada", () -> { cmd("/system/bin/setprop", "service.adb.tcp.port", pc ? "0" : "5555"); cmd("/system/bin/setprop", "ctl.restart", "adbd"); });
        nota("Deja cerrada la conexión con el PC cuando no la uses: abierta, cualquiera en tu Wi-Fi podría entrar.");
    }
    static String cmd(String... a) {
        try { Process p = new ProcessBuilder(a).redirectErrorStream(true).start(); p.getOutputStream().close(); String s = new BufferedReader(new InputStreamReader(p.getInputStream())).readLine(); p.waitFor(); return s == null ? "" : s.trim(); } catch (Exception e) { return ""; }
    }
    private void luz() { if (Servicio.yo != null) Servicio.yo.filtro(); }
    private void proyector() {
        Context c = getContext(); final AudioManager a = (AudioManager) c.getSystemService(Context.AUDIO_SERVICE); final int m = a.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
        barra("Brillo de imagen", D.n(c, "brillo", 100), 10, v -> { D.n(c, "brillo", v, true); luz(); }); barra("Tono cálido", D.n(c, "calido", 0), 0, v -> { D.n(c, "calido", v, true); luz(); });
        barra("Volumen", Math.round(a.getStreamVolume(AudioManager.STREAM_MUSIC) * 100f / m), 0, v -> a.setStreamVolume(AudioManager.STREAM_MUSIC, Math.round(v * m / 100f), 0));
        op("Enderezar, enfocar y posición", null, () -> lanzar(new Intent().setClassName("com.cptp.console", "com.cptp.console.MainActivity"))); op("Sonido", null, () -> lanzar(new Intent().setClassName(FAB, "com.chiptrip.settings.home.SettingsActivity")));
        if (Servicio.yo == null) nota("El brillo y el tono necesitan el servicio de accesibilidad «Inicio».");
    }
    private final List<TextView> datos = new ArrayList<>();
    private void dato(String n) { LinearLayout l = U.op(getContext(), null, n, "", () -> {}); l.setFocusable(false); l.setClickable(false); ops.addView(l, U.lp(-1, -2, 0)); datos.add((TextView) l.getChildAt(1)); }
    private final Runnable vivo = new Runnable() { public void run() {
        if (!sec.equals("estado") || !isAttachedToWindow() || datos.size() < 5) return; Context c = getContext(); Salud.leer(c);
        String[] v = {Salud.temp() + (Salud.grados < 0 ? "" : ", " + Salud.nivel().toLowerCase()), Salud.pct(Salud.cpu), Salud.pct(Salud.ram), Salud.tiempo(Salud.encendido()), Salud.tiempo(D.n(c, "minutos", 0))};
        for (int i = 0; i < 5; i++) datos.get(i).setText(v[i]); postDelayed(this, 2000); } };
    private void estado() {
        Context c = getContext(); final int l = D.n(c, "widgetLugar", 0); final boolean w = D.n(c, "widget", 0) == 1, m = D.n(c, "widgetMas", 0) == 1, a = D.n(c, "avisoCalor", 1) == 1; datos.clear();
        cambia("Mostrar widget", si(w), () -> { D.n(c, "widget", w ? 0 : 1, true); widget(); });
        if (w) { cambia("Posición", Servicio.LUGAR[l], () -> { D.n(c, "widgetLugar", (l + 1) % 4, true); widget(); }); cambia("Contenido", m ? "Completo" : "Breve", () -> { D.n(c, "widgetMas", m ? 0 : 1, true); widget(); }); }
        cambia("Avisar si se calienta", si(a), () -> D.n(c, "avisoCalor", a ? 0 : 1, true));
        dato("Procesador"); dato("Uso de CPU"); dato("Memoria usada"); dato("Encendido hace"); dato("Uso acumulado");
        nota("La lámpara no tiene sensor: lo que más la cuida es apagarla cuando no la uses y no tapar las rejillas. El uso acumulado cuenta desde esta versión.");
        removeCallbacks(vivo); post(vivo);
    }
    private void widget() { if (Servicio.yo != null) Servicio.yo.widget(); else U.avisar(getContext(), "El servicio se está iniciando, espera unos segundos"); }
    /** Cambios con vista previa en vivo: el inicio se repinta detras del menu. */
    private void diseno() {
        Context c = getContext(); int t = Math.min(D.n(c, "tema", D.n(c, "dia", 0)), U.TEMAS.length - 1), s = D.n(c, "sel", 0), f = D.n(c, "fondo", 0);
        ciclo("Tema", "tema", U.TEMAS, t); ciclo("Color de selección", "sel", U.SEL, s);
        ciclo("Iconos", "iconos", new String[]{"De línea", "Originales"}, D.n(c, "iconos", 0));
        op("Imagen de fondo", Fondo.nombre(c), () -> inicio("ver", "fondos"));
        if (f != 0) { barra("Atenuar el fondo", U.velo(c), 0, v -> { D.n(c, "atenuar", v, true); if (ini != null) ini.ponerFondo(); }); cambia("Quitar el fondo", null, () -> { D.n(c, "fondo", 0, true); if (ini != null) ini.pintar(); }); }
        cambia("Volver al diseño original", null, () -> { D.p(c).edit().remove("tema").remove("dia").remove("sel").remove("iconos").remove("fondo").remove("velo").remove("atenuar").apply(); revestir(); });
        nota("OK cambia al siguiente. Los cambios se ven al momento en el inicio.");
    }
    private void ciclo(String n, String k, String[] v, int i) { cambia(n, v[i], () -> { D.n(getContext(), k, (i + 1) % v.length, true); revestir(); }); }
    private void revestir() { U.tema(getContext()); armar(); if (ini != null) ini.pintar(); }
    private void general() {
        Context c = getContext(); final int ap = Servicio.minutos;
        cambia("Reloj", D.n(c, "h12", 0) == 1 ? "12 horas" : "24 horas", () -> { D.n(c, "h12", 1 - D.n(c, "h12", 0), true); if (ini != null) ini.reloj(); });
        cambia("Apagar pantalla solo", ap == 0 ? "No" : "En " + ap + " min", () -> { if (Servicio.yo != null) Servicio.yo.temporizar(ap == 0 ? 30 : ap == 30 ? 60 : ap == 60 ? 90 : 0); });
        final int o = D.lista(c, "ocultas").size(); cambia("Mostrar apps ocultas", o == 0 ? "Ninguna" : "" + o, () -> { D.lista(c, "ocultas", new ArrayList<>()); if (ini != null) ini.pintar(); });
        cambia("Restaurar botones", null, () -> { D.restaurar(c); if (ini != null) ini.pintar(); U.avisar(c, "Botones restaurados"); });
        op("Idioma y teclado", null, () -> fab("LANGUAGE")); op("Fecha", null, () -> fab("DATE")); op("Hora", null, () -> fab("TIME")); op("Acerca de", null, () -> fab("ABOUT"));
        op("Ajustes del fabricante", null, () -> lanzar(new Intent().setClassName(FAB, "com.chiptrip.settings.home.SettingsActivity")));
    }
    @Override public boolean dispatchKeyEvent(KeyEvent e) {
        int k = e.getKeyCode(); boolean baja = e.getAction() == KeyEvent.ACTION_DOWN; View f = findFocus(); boolean enRiel = f != null && f.getTag(R.id.riel) != null;
        if (baja && e.getRepeatCount() == 0) pulsada = k;
        if (k == KeyEvent.KEYCODE_BACK || k == KeyEvent.KEYCODE_ESCAPE) { if (!baja && pulsada == k) { if (f != null && !enRiel) activo().requestFocus(); else cerrar.run(); } return true; }
        if (k == KeyEvent.KEYCODE_MENU) { if (!baja && pulsada == k) cerrar.run(); return true; }
        if (baja && f != null) {
            if (enRiel) { if (k == KeyEvent.KEYCODE_DPAD_RIGHT) { primero(); return true; } if (k == KeyEvent.KEYCODE_DPAD_LEFT) { cerrar.run(); return true; } }
            else if ((k == KeyEvent.KEYCODE_DPAD_LEFT && !(f instanceof U.Barra)) || (k == KeyEvent.KEYCODE_DPAD_UP && f.focusSearch(FOCUS_UP) != null && !dentro(f.focusSearch(FOCUS_UP)))) { activo().requestFocus(); return true; }
        }
        return super.dispatchKeyEvent(e);
    }
    private boolean dentro(View v) { return v.getParent() == ops; }
    @Override public boolean onTouchEvent(MotionEvent e) { if (e.getAction() == MotionEvent.ACTION_OUTSIDE) cerrar.run(); return true; }
}
