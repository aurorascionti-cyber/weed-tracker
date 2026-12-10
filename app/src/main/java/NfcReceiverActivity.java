
package com.weedtracker.app;

import android.app.Activity;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Intent;
import android.content.SharedPreferences;
import android.nfc.NfcAdapter;
import android.nfc.Tag;
import android.os.Build;
import android.os.Bundle;

import org.json.JSONArray;
import org.json.JSONObject;

public class NfcReceiverActivity extends Activity {

    private static final String CHANNEL_ID = "weed_tracker_channel";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        try {
            registraNfc(getIntent());
        } finally {
            finish();
        }
    }

    private void registraNfc(Intent intent) {

        if (intent == null ||
            !NfcAdapter.ACTION_TECH_DISCOVERED.equals(intent.getAction())) {
            return;
        }

        Tag tag = intent.getParcelableExtra(NfcAdapter.EXTRA_TAG);
        if (tag == null) return;

        StringBuilder uid = new StringBuilder();
        for (byte b : tag.getId()) {
            uid.append(String.format("%02X", b & 0xFF));
        }

        String currentUid = uid.toString();

        SharedPreferences prefs =
            getSharedPreferences("WEED_TRACKER", MODE_PRIVATE);

        // Associazione della prima schedina
        String associatedUid = prefs.getString("associated_uid", "");

        if (associatedUid.isEmpty()) {
            boolean associated = prefs.edit()
                .putString("associated_uid", currentUid)
                .commit();

            if (!associated) return;

        } else if (!associatedUid.equals(currentUid)) {
            // Schedina diversa: non registrare
            return;
        }

        long now = System.currentTimeMillis();
        long last = prefs.getLong("last_event_time", 0);

        if (now - last < 3000) return;

        JSONArray events;
        try {
            events = new JSONArray(prefs.getString("events", "[]"));

            JSONObject event = new JSONObject();
            event.put("uid", currentUid);
            event.put("timestamp", now);
            events.put(event);

        } catch (Exception e) {
            return;
        }

        boolean saved = prefs.edit()
            .putString("events", events.toString())
            .putLong("last_event_time", now)
            .commit();

        if (saved) {
            mostraNotifica();
        }
    }

    private void mostraNotifica() {

        NotificationManager manager =
            getSystemService(NotificationManager.class);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                CHANNEL_ID,
                "Registrazioni NFC",
                NotificationManager.IMPORTANCE_DEFAULT
            );
            manager.createNotificationChannel(channel);
        }

        Intent openIntent = new Intent(this, MainActivity.class);
        openIntent.setFlags(
            Intent.FLAG_ACTIVITY_NEW_TASK |
            Intent.FLAG_ACTIVITY_CLEAR_TOP
        );

        PendingIntent openPendingIntent = PendingIntent.getActivity(
            this, 1, openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT |
            PendingIntent.FLAG_IMMUTABLE
        );

        Notification.Builder builder;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            builder = new Notification.Builder(this, CHANNEL_ID);
        } else {
            builder = new Notification.Builder(this);
        }

        builder.setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Weed Tracker")
            .setContentText("Prelievo registrato correttamente")
            .setAutoCancel(true)
            .setContentIntent(openPendingIntent)
            .addAction(
                android.R.drawable.ic_menu_view,
                "APRI WEED TRACKER",
                openPendingIntent
            );

        manager.notify(1001, builder.build());
    }
}
