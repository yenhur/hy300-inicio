package com.android.launcher.hy300;

import android.content.Context;
import android.net.Uri;
import android.os.*;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.*;

/** Pagina web minima para enviar una foto por Wi-Fi. Solo existe mientras se ve la pantalla de recibir, y pide un codigo. */
final class Recibir extends Thread {
    interface Llega { void foto(File f); }
    static final int PUERTO = 8080; private static final long MAX = 40L << 20;
    final String codigo = String.format(Locale.ROOT, "%04d", new SecureRandom().nextInt(10000));
    private final Context c; private final Llega al; private final Runnable fin; private volatile ServerSocket s; private volatile boolean cerrado; private int fallos; private final Handler h = new Handler(Looper.getMainLooper());
    Recibir(Context c, Llega al, Runnable fin) { this.c = c.getApplicationContext(); this.al = al; this.fin = fin; setDaemon(true); }
    void cerrar() { cerrado = true; try { if (s != null) s.close(); } catch (IOException e) { } }
    static String ip() {
        try { for (NetworkInterface n : Collections.list(NetworkInterface.getNetworkInterfaces())) if (n.isUp() && !n.isLoopback()) for (InetAddress a : Collections.list(n.getInetAddresses())) if (a instanceof Inet4Address && a.isSiteLocalAddress()) return a.getHostAddress(); } catch (Exception e) { }
        return null;
    }
    @Override public void run() {
        try { ServerSocket x = new ServerSocket(); x.setReuseAddress(true); x.bind(new InetSocketAddress(PUERTO)); s = x; if (cerrado) x.close(); while (!cerrado) try (Socket k = x.accept()) { k.setSoTimeout(20000); atender(k); } catch (IOException e) { } }
        catch (IOException e) { if (!cerrado) h.post(fin); }
    }
    private void atender(Socket k) throws IOException {
        InputStream in = new BufferedInputStream(k.getInputStream()); StringBuilder b = new StringBuilder(); int x;
        while (b.length() < 16384 && (x = in.read()) >= 0) { b.append((char) x); if (x == 10 && b.length() > 3 && b.substring(b.length() - 4).equals("\r\n\r\n")) break; }
        String[] l = b.toString().split("\r\n"), p = l[0].split(" "); if (p.length < 2) return; long largo = -1;
        for (String v : l) if (v.toLowerCase(Locale.ROOT).startsWith("content-length:")) try { largo = Long.parseLong(v.substring(15).trim()); } catch (NumberFormatException e) { }
        if (p[0].equals("GET")) { responder(k, p[1].equals("/") ? 200 : 404, p[1].equals("/") ? PAGINA : ""); return; }
        if (!p[0].equals("POST")) { responder(k, 405, ""); return; }
        if (!p[1].equals("/" + codigo)) { responder(k, 403, "El código no coincide con el de la pantalla"); if (++fallos >= 8) { cerrar(); h.post(fin); } return; }
        if (largo <= 0 || largo > MAX) { responder(k, 413, "La foto es demasiado grande"); return; }
        File f = new File(c.getCacheDir(), "recibida"); byte[] t = new byte[65536]; long q = largo;
        try (OutputStream o = new FileOutputStream(f)) { while (q > 0 && (x = in.read(t, 0, (int) Math.min(t.length, q))) > 0) { o.write(t, 0, x); q -= x; } }
        if (q > 0) { f.delete(); return; }
        File g = Fondo.recibida(c, f); f.delete(); if (g == null) { responder(k, 415, "Ese archivo no es una imagen compatible"); return; }
        responder(k, 200, "Listo, ya está en el proyector"); h.post(() -> { if (!cerrado) al.foto(g); });
    }
    private static void responder(Socket k, int n, String s) throws IOException {
        byte[] d = s.getBytes(StandardCharsets.UTF_8); OutputStream o = k.getOutputStream();
        o.write(("HTTP/1.1 " + n + " X\r\nContent-Type: text/html; charset=utf-8\r\nContent-Length: " + d.length + "\r\nCache-Control: no-store\r\nConnection: close\r\n\r\n").getBytes(StandardCharsets.UTF_8)); o.write(d); o.flush();
    }
    private static final String PAGINA = "<!doctype html><html lang=es><meta charset=utf-8><meta name=viewport content='width=device-width,initial-scale=1'><title>Fondo del proyector</title><style>body{font:18px system-ui,sans-serif;background:#0f1b1c;color:#e6eeea;margin:0;padding:32px 24px;max-width:420px}h1{font-weight:400;font-size:28px}label{display:block;margin:24px 0 8px}input,button{font:inherit;box-sizing:border-box;width:100%;padding:14px;border-radius:10px;border:0;background:#182829;color:inherit}button{background:#fff;color:#0f1b1c;margin-top:28px}img{width:100%;border-radius:10px;margin-top:16px}</style>"
        + "<h1>Fondo del proyector</h1><form id=f><label for=a>Foto</label><input id=a type=file accept='image/*' required><img id=v hidden alt=''><label for=c>Código que ves en la pantalla</label><input id=c inputmode=numeric maxlength=4 pattern='[0-9]{4}' autocomplete=off required><button id=b>Enviar</button></form><p id=m role=status></p>"
        + "<script>var g=function(i){return document.getElementById(i)};g('a').onchange=function(){if(this.files[0]){g('v').src=URL.createObjectURL(this.files[0]);g('v').hidden=false}};g('f').onsubmit=function(e){e.preventDefault();g('b').disabled=true;g('m').textContent='Enviando...';fetch('/'+g('c').value,{method:'POST',body:g('a').files[0]}).then(function(r){return r.text()}).then(function(t){g('m').textContent=t}).catch(function(){g('m').textContent='No se pudo enviar. Comprueba que la pantalla de recibir siga abierta.'}).then(function(){g('b').disabled=false})}</script></html>";
}
