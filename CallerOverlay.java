package com.jajali.business;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.telephony.TelephonyManager;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Incoming call par upar card: naam, number, SPAM ho to laal. Tap karne par band. */
public class CallerOverlay {
    private static View view;
    private static BroadcastReceiver rcv;
    private static final Handler H = new Handler(Looper.getMainLooper());

    public static boolean show(Context c, String title, String num, boolean spam) {
        if (!Settings.canDrawOverlays(c)) return false;
        H.post(() -> {
            try {
                dismiss(c);
                float d = c.getResources().getDisplayMetrics().density;
                LinearLayout box = new LinearLayout(c);
                box.setOrientation(LinearLayout.VERTICAL);
                int pad = (int) (16 * d);
                box.setPadding(pad, pad, pad, pad);
                GradientDrawable bg = new GradientDrawable();
                bg.setColor(Color.parseColor(spam ? "#B71C1C" : "#0B7A4B"));
                bg.setCornerRadius(16 * d);
                box.setBackground(bg);
                TextView t = new TextView(c);
                t.setText((spam ? "\u26A0 SPAM: " : "") + title);
                t.setTextColor(Color.WHITE);
                t.setTextSize(22);
                t.setTypeface(null, android.graphics.Typeface.BOLD);
                TextView n = new TextView(c);
                n.setText(num + "   (tap = band)");
                n.setTextColor(Color.parseColor("#E0E0E0"));
                n.setTextSize(14);
                box.addView(t);
                box.addView(n);
                WindowManager.LayoutParams p = new WindowManager.LayoutParams(
                        WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT,
                        WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                        PixelFormat.TRANSLUCENT);
                p.gravity = Gravity.TOP;
                p.x = 0;
                p.y = (int) (48 * d);
                p.horizontalMargin = 0.03f;
                WindowManager wm = (WindowManager) c.getSystemService(Context.WINDOW_SERVICE);
                box.setOnClickListener(v -> dismiss(c));
                wm.addView(box, p);
                view = box;
                // call utha li / kat gayi / khatam: popup hata do
                rcv = new BroadcastReceiver() {
                    @Override
                    public void onReceive(Context cx, Intent i) {
                        String s = i.getStringExtra(TelephonyManager.EXTRA_STATE);
                        if (!TelephonyManager.EXTRA_STATE_RINGING.equals(s)) dismiss(c);
                    }
                };
                try {
                    IntentFilter f = new IntentFilter(TelephonyManager.ACTION_PHONE_STATE_CHANGED);
                    if (android.os.Build.VERSION.SDK_INT >= 33)
                        c.getApplicationContext().registerReceiver(rcv, f, Context.RECEIVER_EXPORTED);
                    else
                        c.getApplicationContext().registerReceiver(rcv, f);
                } catch (Exception ignored) {
                    rcv = null;
                }
                H.postDelayed(() -> dismiss(c), 45000);
            } catch (Exception ignored) {
            }
        });
        return true;
    }

    public static void dismiss(Context c) {
        try {
            if (view != null) ((WindowManager) c.getSystemService(Context.WINDOW_SERVICE)).removeView(view);
        } catch (Exception ignored) {
        }
        view = null;
        try {
            if (rcv != null) c.getApplicationContext().unregisterReceiver(rcv);
        } catch (Exception ignored) {
        }
        rcv = null;
    }
}
