package com.android.launcher.hy300;

import android.app.ActivityManager;
import android.content.Context;
import android.os.SystemClock;
import java.io.*;
import java.util.Locale;

/** Lecturas del equipo. Este proyector no tiene sensor en la lampara: solo se mide el procesador. -1 = sin dato. */
final class Salud {
    static final int ALTA = 85, MUY_ALTA = 100; // el chip se protege desde 70 y 85, y se apaga a 115
    static int grados = -1, cpu = -1, ram = -1, freno = -1; private static long cuando, total, libre; private static String zona, frenoRuta; private static boolean buscado;
    private static String linea(String f) { try (BufferedReader r = new BufferedReader(new FileReader(f))) { String s = r.readLine(); return s == null ? "" : s.trim(); } catch (IOException e) { return ""; } }
    private static void buscar() {
        buscado = true; String b = "/sys/class/thermal/";
        for (int i = 0; i < 20 && zona == null; i++) { String t = linea(b + "thermal_zone" + i + "/type").toLowerCase(Locale.ROOT); if (t.contains("soc") || t.contains("cpu")) zona = b + "thermal_zone" + i + "/temp"; }
        for (int i = 0; i < 20 && frenoRuta == null; i++) if (linea(b + "cooling_device" + i + "/type").contains("cpufreq")) frenoRuta = b + "cooling_device" + i + "/cur_state";
    }
    private static int entero(String f) { try { return Integer.parseInt(linea(f)); } catch (NumberFormatException e) { return -1; } }
    static void leer(Context c) {
        long ya = SystemClock.elapsedRealtime(); if (cuando != 0 && ya - cuando < 1500) return; cuando = ya; if (!buscado) buscar();
        int g = zona == null ? -1 : entero(zona); grados = g > 1000 ? Math.round(g / 1000f) : g; freno = frenoRuta == null ? -1 : entero(frenoRuta);
        String[] p = linea("/proc/stat").split("\\s+");
        if (p.length > 7 && p[0].equals("cpu")) try { long t = 0; for (int i = 1; i <= 7; i++) t += Long.parseLong(p[i]); long l = Long.parseLong(p[4]) + Long.parseLong(p[5]); if (total > 0 && t > total) cpu = (int) Math.max(0, Math.min(100, 100 - 100 * (l - libre) / (t - total))); total = t; libre = l; } catch (NumberFormatException e) { cpu = -1; }
        ActivityManager.MemoryInfo m = new ActivityManager.MemoryInfo(); ((ActivityManager) c.getSystemService(Context.ACTIVITY_SERVICE)).getMemoryInfo(m); ram = (int) (100 - 100 * m.availMem / m.totalMem);
    }
    static String nivel() { return grados < 0 ? "Sin dato" : grados >= MUY_ALTA ? "Muy alta" : grados >= ALTA ? "Alta" : "Normal"; }
    static String temp() { return grados < 0 ? "Sin sensor" : grados + " °C"; }
    static String pct(int v) { return v < 0 ? "-" : v + " %"; }
    static String tiempo(long min) { return min < 60 ? min + " min" : min / 60 + " h " + min % 60 + " min"; }
    static long encendido() { return SystemClock.elapsedRealtime() / 60000; }
}
