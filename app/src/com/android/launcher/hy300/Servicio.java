package com.android.launcher.hy300;

import android.accessibilityservice.AccessibilityService;
import android.content.*;
import android.graphics.*;
import android.os.Handler;
import android.view.*;
import android.view.accessibility.AccessibilityEvent;
import java.util.*;

/** Boton de menu en cualquier app, menu lateral flotante y filtro de imagen. */
public final class Servicio extends AccessibilityService {
    static Servicio yo; static int minutos; static String actual; static final LinkedList<String> recientes = new LinkedList<>();
    private WindowManager wm; private Panel panel; private View filtro; private int color; private final Handler h = new Handler();
    private final Runnable apagar = () -> { minutos = 0; performGlobalAction(GLOBAL_ACTION_LOCK_SCREEN); };

    private final Runnable otra = () -> { if (yo == this) filtro(); };
    private void quitar(View v) { try { wm.removeView(v); } catch (RuntimeException e) { } }

    @Override protected void onServiceConnected() { yo = this; wm = (WindowManager) getSystemService(WINDOW_SERVICE); U.tema(this); filtro(); }
    @Override public boolean onUnbind(Intent i) { cerrar(); quitarFiltro(); h.removeCallbacksAndMessages(null); minutos = 0; yo = null; return false; }
    @Override public void onInterrupt() {}
    @Override public void onAccessibilityEvent(AccessibilityEvent e) {
        if (e.getPackageName() == null || Inicio.delante != null) return; String k = e.getPackageName().toString();
        if (k.equals(getPackageName()) || k.equals(actual) || D.abrir(this, k) == null) return;
        actual = k; recientes.remove(k); recientes.addFirst(k); if (recientes.size() > 6) recientes.removeLast(); filtro();
    }
    @Override protected boolean onKeyEvent(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.KEYCODE_HOME) { if (e.getAction() == KeyEvent.ACTION_DOWN) h.post(this::cerrar); return false; }
        if (e.getKeyCode() != KeyEvent.KEYCODE_MENU) return false;
        if (e.getAction() == KeyEvent.ACTION_DOWN && e.getRepeatCount() == 0) h.post(() -> { if (panel != null) cerrar(); else abrir(null); });
        return true;
    }
    void abrir(String seccion) {
        cerrar(); Inicio i = Inicio.delante; if (i != null && i.ocupado()) return;
        U.tema(this); panel = new Panel(this, i, i == null ? actual : null, seccion, this::cerrar);
        WindowManager.LayoutParams p = new WindowManager.LayoutParams(U.u(640), -1, WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY, WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN | WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL | WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH | WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED, PixelFormat.OPAQUE);
        p.gravity = Gravity.RIGHT | Gravity.TOP; p.setTitle("Inicio: menu"); try { wm.addView(panel, p); } catch (RuntimeException e) { panel = null; return; } panel.post(() -> { if (panel != null && panel.findFocus() == null) panel.primero(); }); int c = color; quitarFiltro(); color = c; filtro();
    }
    void cerrar() { if (panel != null) { Panel p = panel; panel = null; quitar(p); } }
    void temporizar(int m) { h.removeCallbacks(apagar); minutos = m; if (m > 0) h.postDelayed(apagar, m * 60000L); }
    private void quitarFiltro() { if (filtro != null) { quitar(filtro); filtro = null; } color = 0; }
    /** Solo oscurece o entibia la imagen: la lampara no cambia. Sin ajustes activos no hay ventana que cueste GPU. */
    void filtro() {
        int g = D.n(this, "brillo", 100), b = Inicio.delante == null && actual != null ? D.n(this, "brillo:" + actual, g) : g, t = D.n(this, "calido", 0);
        float n = (100 - b) / 100f * .92f, w = t / 100f * .45f, a = 1 - (1 - n) * (1 - w); float k = a == 0 ? 0 : w * (1 - n) / a;
        int c = Color.argb(Math.round(a * 255), Math.round(150 * k), Math.round(60 * k), 0); if (a == 0) { quitarFiltro(); return; }
        if (filtro == null) {
            filtro = new View(this); WindowManager.LayoutParams p = new WindowManager.LayoutParams(-1, -1, WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY, WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN | WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS, PixelFormat.TRANSLUCENT); p.setTitle("Inicio: filtro");
            // Si Android aun no acepta la ventana del servicio, se reintenta: un cierre aqui haria perder el inicio predeterminado.
            try { wm.addView(filtro, p); } catch (RuntimeException e) { filtro = null; color = 0; h.removeCallbacks(otra); h.postDelayed(otra, 2000); return; }
        }
        color = c; filtro.setBackgroundColor(c);
    }
}
