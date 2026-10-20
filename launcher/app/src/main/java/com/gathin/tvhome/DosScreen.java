package com.gathin.tvhome;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.view.KeyEvent;
import android.view.View;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/** MS-DOS style home screen (design "option E"), drawn in 1920x1080 design pixels and scaled to the view. */
public class DosScreen extends View {
    static final String[] ITEMS = {"1. NETFLIX", "2. HULU", "3. PRIME VIDEO", "4. YOUTUBE", "5. INPUTS", "6. WI-FI", "7. SETTINGS"};
    private static final int WHITE = 0xFFFFFFFF, GRAY = 0xFFE0E0E0;
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final List<String> art = new ArrayList<>();
    private final Runnable[] actions;
    private int sel = 0;

    public DosScreen(Context c, Typeface tf, Runnable[] actions) {
        super(c);
        this.actions = actions;
        p.setTypeface(tf);
        setBackgroundColor(Color.BLACK);
        setFocusable(true);
        setFocusableInTouchMode(true);
        try (BufferedReader r = new BufferedReader(new InputStreamReader(
                c.getResources().openRawResource(R.raw.tvart), "UTF-8"))) {
            String l;
            while ((l = r.readLine()) != null) art.add(l);
        } catch (Exception ignored) { }
    }

    private static String rep(char ch, int n) {
        StringBuilder b = new StringBuilder();
        for (int i = 0; i < n; i++) b.append(ch);
        return b.toString();
    }

    private static String ljust(String s, int w) {
        return s.length() >= w ? s : s + rep(' ', w - s.length());
    }

    /** Same as PIL's d.text((x, y), s): y is the top of the ascender (ascent = 0.75 em for Px437). */
    private void t(Canvas cv, float x, float y, String s, float size, int color) {
        p.setTextSize(size);
        p.setColor(color);
        cv.drawText(s, x, y + size * 0.75f, p);
    }

    private float len(String s, float size) {
        p.setTextSize(size);
        return p.measureText(s);
    }

    @Override
    protected void onDraw(Canvas cv) {
        super.onDraw(cv);
        cv.save();
        cv.scale(getWidth() / 1920f, getHeight() / 1080f);
        // Outer frame
        float SF = 16, scw = SF / 2, X0 = 66, X1 = 1862, YT = 79, YR = 980, YS = 1009, YB = 1037, TF = 24;
        String title = "C:\\TVHOME";
        t(cv, X0, YT, "+=", SF, WHITE);
        float tx = X0 + 3 * scw;
        t(cv, tx, YT + SF / 2 - TF / 2, title, TF, WHITE);
        float s = tx + len(title, TF) + scw;
        int n = (int) ((X1 - s) / scw);
        t(cv, X1 + scw - n * scw - scw, YT, rep('=', n - 1) + "+", SF, WHITE);
        for (float y = YT + SF * 1.5f; y < YR - SF; y += SF * 1.5f) {
            t(cv, X0, y, "|", SF, WHITE);
            t(cv, X1, y, "|", SF, WHITE);
        }
        String rule = "+" + rep('-', (int) ((X1 - X0) / scw - 1)) + "+";
        t(cv, X0, YR, rule, SF, WHITE);
        t(cv, X0, YS, "|", SF, WHITE);
        t(cv, X1, YS, "|", SF, WHITE);
        t(cv, X0, YB, rule, SF, WHITE);
        String ds = new SimpleDateFormat("EEE yyyy-MM-dd  HH:mm", Locale.US).format(new Date()).toUpperCase(Locale.US);
        t(cv, X1 - scw - len(ds, TF), YS + SF / 2 - TF / 2, ds, TF, WHITE);
        // Menu box
        float MF = 32, L = 40, mx = 290, my = 275;
        int inner = 36;
        String bar = "+" + rep('-', inner) + "+";
        t(cv, mx, my, bar, MF, GRAY);
        t(cv, mx, my + 1.1f * L, ljust("|   MAIN MENU", inner + 1) + "|", MF, WHITE);
        t(cv, mx, my + 2.1f * L, bar, MF, GRAY);
        for (int i = 0; i < ITEMS.length; i++) {
            String row = i == sel ? "|   [ " + ITEMS[i] + " ]" : "|     " + ITEMS[i];
            t(cv, mx, my + (3.1f + i) * L, ljust(row, inner + 1) + "|", MF, i == sel ? WHITE : GRAY);
        }
        t(cv, mx, my + 10.1f * L, bar, MF, GRAY);
        t(cv, mx, 760, "USE ARROWS OR 1-7, OK TO RUN.", MF, GRAY);
        // ASCII-art TV
        for (int j = 0; j < art.size(); j++) t(cv, 1097, 215 + j * 12, art.get(j), 12, WHITE);
        cv.restore();
    }

    private void run(int i) {
        sel = i;
        invalidate();
        actions[i].run();
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent e) {
        switch (keyCode) {
            case KeyEvent.KEYCODE_DPAD_UP:
                sel = (sel + ITEMS.length - 1) % ITEMS.length; invalidate(); return true;
            case KeyEvent.KEYCODE_DPAD_DOWN:
                sel = (sel + 1) % ITEMS.length; invalidate(); return true;
            case KeyEvent.KEYCODE_DPAD_CENTER:
            case KeyEvent.KEYCODE_ENTER:
            case KeyEvent.KEYCODE_NUMPAD_ENTER:
                if (e.getRepeatCount() == 0) run(sel);
                return true;
            case KeyEvent.KEYCODE_DPAD_LEFT:
            case KeyEvent.KEYCODE_DPAD_RIGHT:
                return true;
        }
        if (keyCode >= KeyEvent.KEYCODE_1 && keyCode <= KeyEvent.KEYCODE_7) {
            if (e.getRepeatCount() == 0) run(keyCode - KeyEvent.KEYCODE_1);
            return true;
        }
        return super.onKeyDown(keyCode, e);
    }
}
