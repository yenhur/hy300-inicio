package com.android.launcher.hy300;

import android.content.*;
import android.content.pm.*;
import android.graphics.drawable.Drawable;
import java.text.Collator;
import java.util.*;

/** Datos guardados y catalogo de apps. */
final class D {
    static final String[] FUNC = {"*todas", "*proyector", "*conexion", "*general"};
    static final String YT = "com.google.android.youtube.tv", NF = "com.netflix.mediaclient", MC = "com.rockchips.mediacenter", CH = "com.android.chrome", HD = "com.android.rockchip.camera2", TX = "com.termux", PS = "com.android.vending", TC = "com.zeasn.tv.cast", MB = "dev.midnightbeam", KS = "com.cptp.console";
    static boolean linea(Context c, String k) { return k.isEmpty() || funcion(k) || n(c, "iconos", 0) == 0; }
    private static int dibujo(String k) {
        switch (k) { case YT: return R.drawable.l_youtube; case NF: return R.drawable.l_netflix; case MC: return R.drawable.l_archivos; case CH: return R.drawable.l_navegador; case HD: return R.drawable.l_hdmi; case TX: return R.drawable.l_termux; case PS: return R.drawable.l_tienda; case TC: return R.drawable.l_transmitir; case MB: return R.drawable.l_luna; case KS: return R.drawable.l_esquinas;
            case "de.szalkowski.activitylauncher": return R.drawable.l_cohete; case "com.android.tv.settings": return R.drawable.l_tuerca; case "com.chiptrip.settings.pro": return R.drawable.l_proyec; case "com.vsoontech.mos.market": return R.drawable.l_mercado;
            case "com.chiptrip.clearmemory": return R.drawable.l_escoba; case "com.jami.tool.hiddensetting": return R.drawable.l_oculto; case "com.maazm7d.termuxhub": return R.drawable.l_libro; case "com.termux.boot": return R.drawable.l_encendido; }
        return 0;
    }
    private static SharedPreferences p;
    private static final Map<String, Drawable> iconos = new HashMap<>();
    static SharedPreferences p(Context c) { if (p == null) p = c.getApplicationContext().getSharedPreferences("inicio", 0); return p; }
    static int n(Context c, String k, int d) { return p(c).getInt(k, d); }
    static void n(Context c, String k, int v, boolean x) { p(c).edit().putInt(k, v).apply(); }

    static List<String> lista(Context c, String k) { String s = p(c).getString(k, ""); return s.isEmpty() ? new ArrayList<>() : new ArrayList<>(Arrays.asList(s.split("\\|", -1))); }
    static void lista(Context c, String k, List<String> l) { p(c).edit().putString(k, String.join("|", l)).apply(); }

    static Intent abrir(Context c, String pkg) {
        PackageManager m = c.getPackageManager(); Intent i = m.getLeanbackLaunchIntentForPackage(pkg);
        if (i == null) i = m.getLaunchIntentForPackage(pkg);
        return i == null ? null : i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
    }
    static boolean funcion(String k) { return k.startsWith("*"); }
    static String nombre(Context c, String k) {
        switch (k) { case "": return "Botón vacío"; case "*todas": return "Todas las apps"; case "*proyector": return "Proyector"; case "*conexion": return "Conexión"; case "*general": return "Ajustes"; case "com.chiptrip.settings.pro": return "Ajustes del proyector"; case "com.android.tv.settings": return "Ajustes de Android"; case MC: return "Archivos"; case CH: return "Navegador"; case TC: return "Transmitir"; case PS: return "Play Store"; }
        try { PackageManager m = c.getPackageManager(); return m.getApplicationLabel(m.getApplicationInfo(k, 0)).toString(); } catch (Exception e) { return k; }
    }
    static String detalle(String k) {
        switch (k) { case "": return "Pulsa OK para elegir qué poner aquí"; case "*todas": return "Ver, ordenar y organizar"; case "*proyector": return "Brillo, volumen e imagen"; case "*conexion": return "Wi-Fi, Bluetooth y celular"; case "*general": return "Aspecto, hora y botones";
            case YT: return "Videos y canales"; case NF: return "Series y películas"; case MC: return "Videos y fotos guardados o en USB"; case CH: return "Páginas web"; case HD: return "Consola, PC o decodificador"; case TX: return "Terminal y conexión SSH"; case PS: return "Instalar y actualizar apps"; case TC: return "Ver la pantalla del celular"; case MB: return "Atenuar y dar tono cálido"; case KS: return "Enderezar y enfocar la imagen"; }
        return "Pulsa ☰ para más opciones";
    }
    static Drawable icono(Context c, String k) {
        switch (k) { case "": return c.getDrawable(R.drawable.mas); case "*todas": return c.getDrawable(R.drawable.todas); case "*proyector": return c.getDrawable(R.drawable.proyector); case "*conexion": return c.getDrawable(R.drawable.conexion); case "*general": return c.getDrawable(R.drawable.general); }
        if (linea(c, k)) { int r = dibujo(k); return r != 0 ? c.getDrawable(r) : new Letra(nombre(c, k)); }
        Drawable d = iconos.get(k);
        if (d == null) { try { d = c.getPackageManager().getApplicationIcon(k); } catch (Exception e) { d = c.getDrawable(R.drawable.mas); } iconos.put(k, d); }
        return d.getConstantState() == null ? d : d.getConstantState().newDrawable(c.getResources());
    }
    /** Apps que se pueden abrir, en el orden elegido. */
    static List<String> apps(Context c, boolean conOcultas) {
        Set<String> hay = new LinkedHashSet<>();
        for (String cat : new String[]{Intent.CATEGORY_LEANBACK_LAUNCHER, Intent.CATEGORY_LAUNCHER})
            for (ResolveInfo r : c.getPackageManager().queryIntentActivities(new Intent(Intent.ACTION_MAIN).addCategory(cat), 0)) hay.add(r.activityInfo.packageName);
        hay.remove(c.getPackageName());
        final Map<String, String> nom = new HashMap<>(); for (String k : hay) nom.put(k, nombre(c, k));
        final Collator col = Collator.getInstance(new Locale("es"));
        List<String> az = new ArrayList<>(hay); Collections.sort(az, (a, b) -> col.compare(nom.get(a), nom.get(b)));
        List<String> r = new ArrayList<>();
        if (n(c, "az", 0) == 0) for (String k : lista(c, "orden")) if (hay.contains(k) && !r.contains(k)) r.add(k);
        for (String k : az) if (!r.contains(k)) r.add(k);
        if (!conOcultas) r.removeAll(lista(c, "ocultas"));
        return r;
    }
    static List<String> botones(Context c) {
        if (!p(c).contains("botones") || n(c, "version", 0) < 3) { restaurar(c); n(c, "version", 3, true); }
        List<String> l = lista(c, "botones"); while (l.size() < 8) l.add("");
        for (int i = 0; i < 8; i++) if (!l.get(i).isEmpty() && !funcion(l.get(i)) && abrir(c, l.get(i)) == null) l.set(i, "");
        return l;
    }
    static void restaurar(Context c) {
        List<String> l = new ArrayList<>();
        for (String k : new String[]{YT, NF, MC, CH, HD, TX}) l.add(abrir(c, k) != null ? k : "");
        l.add("*todas"); l.add("*proyector"); lista(c, "botones", l);
    }
}
