package com.weedtracker.app;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.content.SharedPreferences;
import android.nfc.NfcAdapter;
import android.nfc.Tag;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.widget.*;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Build;

public class MainActivity extends Activity {

    private SharedPreferences prefs;
    private LinearLayout history;
    private TextView counter;
    private TextView status;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        chiediPermessoNotifiche();

        prefs = getSharedPreferences("WEED_TRACKER", MODE_PRIVATE);

        createScreen();
        refreshScreen();
        handleNfcIntent(getIntent());
    }

    private void chiediPermessoNotifiche() {
    if (Build.VERSION.SDK_INT >= 33 &&
        checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED) {

        requestPermissions(
            new String[]{Manifest.permission.POST_NOTIFICATIONS},
            100
        );
    }
}

    private void createScreen() {

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(28, 40, 28, 24);
        root.setBackgroundColor(Color.rgb(20, 29, 24));

        TextView title = new TextView(this);
        title.setText("WEED TRACKER");
        title.setTextSize(25);
        title.setTextColor(Color.WHITE);
        title.setTypeface(null, Typeface.BOLD);
        title.setGravity(Gravity.CENTER);

        root.addView(title);

        TextView label = new TextView(this);
        label.setText("PRELIEVI DI OGGI");
        label.setTextColor(Color.LTGRAY);
        label.setTextSize(14);
        label.setGravity(Gravity.CENTER);
        label.setPadding(0, 40, 0, 5);
        root.addView(label);

        counter = new TextView(this);
        counter.setTextSize(76);
        counter.setTextColor(Color.rgb(126, 207, 142));
        counter.setTypeface(null, Typeface.BOLD);
        counter.setGravity(Gravity.CENTER);
        root.addView(counter);

        status = new TextView(this);
        status.setText("Avvicina il telefono alla schedina NFC");
        status.setTextColor(Color.LTGRAY);
        status.setGravity(Gravity.CENTER);
        status.setPadding(0, 10, 0, 30);
        root.addView(status);

        TextView historyTitle = new TextView(this);
        historyTitle.setText("CRONOLOGIA");
        historyTitle.setTextColor(Color.WHITE);
        historyTitle.setTextSize(17);
        historyTitle.setTypeface(null, Typeface.BOLD);
        historyTitle.setPadding(0, 15, 0, 12);
        root.addView(historyTitle);

        ScrollView scroll = new ScrollView(this);

        history = new LinearLayout(this);
        history.setOrientation(LinearLayout.VERTICAL);

        scroll.addView(history);

        root.addView(scroll, new LinearLayout.LayoutParams(
            -1, 0, 1
        ));

        Button undo = new Button(this);
        undo.setText("ANNULLA ULTIMO PRELIEVO");
        undo.setOnClickListener(v -> undoLastEvent());

        root.addView(undo);

        setContentView(root);
    }

    private void handleNfcIntent(Intent intent) {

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

String associatedUid = prefs.getString("associated_uid", "");

if (associatedUid.isEmpty()) {
    boolean associated = prefs.edit()
        .putString("associated_uid", currentUid)
        .commit();

    if (!associated) {
        status.setText("Errore di associazione");
        return;
    }

} else if (!associatedUid.equals(currentUid)) {
    status.setText("Schedina non associata a questo dispositivo");
    return;
}

        long now = System.currentTimeMillis();

        long last = prefs.getLong("last_event_time", 0);

        if (now - last < 3000) {
            status.setText("Lettura duplicata ignorata");
            return;
        }

        JSONArray events = getEvents();

        try {
            JSONObject event = new JSONObject();
            event.put("uid", uid.toString());
            event.put("timestamp", now);
            events.put(event);

        } catch (Exception e) {
            status.setText("Errore di registrazione");
            return;
        }

        boolean saved = prefs.edit()
            .putString("events", events.toString())
            .putLong("last_event_time", now)
            .commit();

        if (saved) {
            status.setText("Prelievo registrato!");
            refreshScreen();
        } else {
            status.setText("Errore durante il salvataggio");
        }
    }

    private JSONArray getEvents() {
        try {
            return new JSONArray(prefs.getString("events", "[]"));
        } catch (Exception e) {
            return new JSONArray();
        }
    }

    private void refreshScreen() {

        JSONArray events = getEvents();

        String today = new SimpleDateFormat(
            "yyyy-MM-dd", Locale.getDefault()
        ).format(new Date());

        int count = 0;

        history.removeAllViews();

        for (int i = events.length() - 1; i >= 0; i--) {
            try {
                JSONObject event = events.getJSONObject(i);
                long timestamp = event.getLong("timestamp");

                String day = new SimpleDateFormat(
                    "yyyy-MM-dd", Locale.getDefault()
                ).format(new Date(timestamp));

                String dateTime = new SimpleDateFormat(
                    "dd/MM/yyyy  HH:mm", Locale.getDefault()
                ).format(new Date(timestamp));

                if (day.equals(today)) count++;

                TextView item = new TextView(this);
                item.setText("•  " + dateTime);
                item.setTextColor(Color.WHITE);
                item.setTextSize(16);
                item.setPadding(4, 10, 4, 10);

                history.addView(item);

            } catch (Exception ignored) {}
        }

        counter.setText(String.valueOf(count));

        if (events.length() == 0) {
            TextView empty = new TextView(this);
            empty.setText("Nessun prelievo registrato");
            empty.setTextColor(Color.LTGRAY);
            empty.setPadding(4, 12, 4, 12);
            history.addView(empty);
        }
    }

    private void undoLastEvent() {

        JSONArray events = getEvents();

        if (events.length() == 0) {
            status.setText("Nessun prelievo da annullare");
            return;
        }

        events.remove(events.length() - 1);

        long lastTimestamp = 0;

        if (events.length() > 0) {
            try {
                lastTimestamp = events
                    .getJSONObject(events.length() - 1)
                    .getLong("timestamp");
            } catch (Exception ignored) {}
        }

        prefs.edit()
            .putString("events", events.toString())
            .putLong("last_event_time", lastTimestamp)
            .commit();

        status.setText("Ultimo prelievo annullato");
        refreshScreen();
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        handleNfcIntent(intent);
    }
}
