package com.jajali.business;

import android.Manifest;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.provider.ContactsContract;
import android.telecom.Call;
import android.telecom.CallScreeningService;

import org.json.JSONArray;
import org.json.JSONObject;

/** Incoming call: spam ho to auto-reject, warna naam (app customer / phone contact) notification mein dikhao */
public class CallerIdService extends CallScreeningService {
    @Override
    public void onScreenCall(Call.Details d) {
        CallResponse.Builder r = new CallResponse.Builder();
        try {
            if (d.getCallDirection() == Call.Details.DIRECTION_INCOMING && d.getHandle() != null) {
                String num = d.getHandle().getSchemeSpecificPart();
                String digits = num == null ? "" : num.replaceAll("\\D", "");
                String p = digits.length() > 10 ? digits.substring(digits.length() - 10) : digits;
                JSONObject db = new JSONObject(getSharedPreferences("callerdb", MODE_PRIVATE).getString("db", "{}"));
                boolean blocked = false;
                JSONArray b = db.optJSONArray("blocked");
                for (int i = 0; b != null && i < b.length(); i++) if (p.equals(b.optString(i))) blocked = true;
                String name = db.optJSONObject("names") == null ? "" : db.optJSONObject("names").optString(p, "");
                if (name.isEmpty()) name = contactName(num);
                if (blocked) {
                    r.setDisallowCall(true).setRejectCall(true).setSkipNotification(true);
                    show("Spam call block hui", num, true);
                } else if (!name.isEmpty()) {
                    show(name, num, false);
                } else {
                    show("Unknown number", num, false);
                }
            }
        } catch (Exception ignored) {
        }
        respondToCall(d, r.build());
    }

    private String contactName(String num) {
        if (checkSelfPermission(Manifest.permission.READ_CONTACTS) != PackageManager.PERMISSION_GRANTED) return "";
        try (Cursor c = getContentResolver().query(
                Uri.withAppendedPath(ContactsContract.PhoneLookup.CONTENT_FILTER_URI, Uri.encode(num)),
                new String[]{ContactsContract.PhoneLookup.DISPLAY_NAME}, null, null, null)) {
            if (c != null && c.moveToFirst()) return c.getString(0);
        } catch (Exception ignored) {
        }
        return "";
    }

    private void show(String title, String num, boolean spam) {
        if (CallerOverlay.show(this, title, num, spam)) return;
        try {
            NotificationManager nm = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
            nm.createNotificationChannel(new NotificationChannel("callerid", "Caller ID", NotificationManager.IMPORTANCE_HIGH));
            nm.notify(7, new Notification.Builder(this, "callerid")
                    .setSmallIcon(android.R.drawable.sym_call_incoming)
                    .setContentTitle(title).setContentText(num)
                    .setTimeoutAfter(30000).build());
        } catch (Exception ignored) {
        }
    }
}
