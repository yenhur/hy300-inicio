package com.android.launcher.hy300;

import android.content.*;
import android.database.Cursor;
import android.graphics.*;
import android.graphics.drawable.*;
import android.net.Uri;
import android.os.*;
import android.provider.MediaStore;
import android.widget.ImageView;
import java.io.*;
import java.util.*;
import java.util.concurrent.*;

/** Imagen de fondo del inicio. Se guarda una copia a la medida de la pantalla, asi no depende del USB. */
final class Fondo {
    private static final int W = 1024, H = 600; private static Bitmap img; private static final ExecutorService hilo = Executors.newSingleThreadExecutor(); private static final Handler h = new Handler(Looper.getMainLooper());
    private static File archivo(Context c) { return new File(c.getFilesDir(), "fondo.jpg"); }
    static boolean hayImagen(Context c) { return archivo(c).exists(); }
    static String nombre(Context c) { int f = D.n(c, "fondo", 0); return f < 0 ? "Mi imagen" : U.FONDOS[Math.min(f, U.FONDOS.length - 1)]; }
    /** Fondo elegido (-1: imagen propia), o null si es color liso. */
    static Drawable actual(Context c) {
        int f = D.n(c, "fondo", 0); if (f == 0) { img = null; return null; } if (f > 0) { img = null; return U.incluido(f); }
        if (img == null) img = BitmapFactory.decodeFile(archivo(c).getPath()); return img == null ? null : new BitmapDrawable(c.getResources(), img);
    }
    interface Lista { void a(List<Uri> l); }
    private static File carpeta(Context c) { File f = new File(c.getFilesDir(), "fotos"); f.mkdirs(); return f; }
    static boolean esRecibida(Context c, Uri u) { return "file".equals(u.getScheme()) && u.getPath().startsWith(carpeta(c).getPath() + "/"); }
    private static File[] recibidas(Context c) { File[] f = carpeta(c).listFiles((d, n) -> n.endsWith(".jpg")); if (f == null) f = new File[0]; Arrays.sort(f, (x, y) -> y.getName().compareTo(x.getName())); return f; }
    /** Guarda a la medida la foto recibida; conserva las 12 ultimas. Devuelve null si no es una imagen. */
    static File recibida(Context c, File o) {
        try { Bitmap b = leer(c, Uri.fromFile(o), W, H); File g = new File(carpeta(c), System.currentTimeMillis() + ".jpg"); try (OutputStream s = new FileOutputStream(g)) { b.compress(Bitmap.CompressFormat.JPEG, 92, s); }
            File[] f = recibidas(c); for (int i = 12; i < f.length; i++) f[i].delete(); return g; } catch (Throwable e) { return null; }
    }
    /** Fotos recibidas, galeria del proyector y memorias USB, en ese orden. */
    static void buscar(Context x, boolean permiso, Lista al) {
        Context c = x.getApplicationContext();
        hilo.execute(() -> {
            List<Uri> l = new ArrayList<>(); for (File f : recibidas(c)) l.add(Uri.fromFile(f));
            if (permiso) {
                Set<String> ya = new HashSet<>(); Uri b = MediaStore.Images.Media.EXTERNAL_CONTENT_URI;
                try (Cursor q = c.getContentResolver().query(b, new String[]{"_id", "_data"}, null, null, "date_added DESC")) { while (q != null && q.moveToNext() && l.size() < 72) { l.add(ContentUris.withAppendedId(b, q.getLong(0))); ya.add(q.getString(1)); } } catch (Exception e) { }
                File[] v = new File("/storage").listFiles(); if (v != null) for (File f : v) if (!f.getName().equals("emulated") && !f.getName().equals("self")) recorrer(f, 0, l, ya);
            }
            h.post(() -> al.a(l));
        });
    }
    private static void recorrer(File d, int n, List<Uri> l, Set<String> ya) {
        File[] f = d.listFiles(); if (f == null) return;
        for (File x : f) { if (l.size() >= 72) return; String s = x.getName().toLowerCase(Locale.ROOT); if (s.startsWith(".")) continue; if (x.isDirectory()) { if (n < 4) recorrer(x, n + 1, l, ya); } else if (s.matches(".*\\.(jpe?g|png|webp|heic|bmp)") && !ya.contains(x.getPath())) l.add(Uri.fromFile(x)); }
    }
    private static Bitmap leer(Context c, Uri u, int w, int h) throws IOException {
        Bitmap o = ImageDecoder.decodeBitmap(ImageDecoder.createSource(c.getContentResolver(), u), (d, i, s) -> {
            d.setAllocator(ImageDecoder.ALLOCATOR_SOFTWARE); float k = Math.max((float) w / i.getSize().getWidth(), (float) h / i.getSize().getHeight());
            if (k < 1) d.setTargetSize(Math.max(1, Math.round(i.getSize().getWidth() * k)), Math.max(1, Math.round(i.getSize().getHeight() * k)));
        });
        Bitmap r = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888); float k = Math.max((float) w / o.getWidth(), (float) h / o.getHeight()); Matrix m = new Matrix(); m.setScale(k, k); m.postTranslate((w - o.getWidth() * k) / 2, (h - o.getHeight() * k) / 2);
        new Canvas(r).drawBitmap(o, m, new Paint(Paint.FILTER_BITMAP_FLAG)); o.recycle(); return r;
    }
    static void miniatura(ImageView v, Uri u) {
        Context c = v.getContext().getApplicationContext();
        hilo.execute(() -> { if (!v.isAttachedToWindow() && v.getTag() != null) return; try { Bitmap b = leer(c, u, 256, 150); h.post(() -> v.setImageBitmap(b)); } catch (Throwable e) { } });
    }
    static void guardar(Context c, Uri u, Runnable bien, Runnable mal) {
        Context a = c.getApplicationContext();
        hilo.execute(() -> { try { Bitmap b = leer(a, u, W, H); File t = new File(a.getFilesDir(), "nuevo.jpg"); try (OutputStream s = new FileOutputStream(t)) { b.compress(Bitmap.CompressFormat.JPEG, 92, s); }
            if (!t.renameTo(archivo(a))) throw new IOException(); h.post(() -> { img = b; D.n(a, "fondo", -1, true); bien.run(); }); } catch (Throwable e) { h.post(mal); } });
    }
}
