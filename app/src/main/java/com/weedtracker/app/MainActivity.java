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

import java.util.Map;
import java.util.TreeMap;

public class MainActivity extends Activity {

    private SharedPreferences prefs;
    private CryptoHelper crypto;
    private LinearLayout history;
    private TextView counter;
    private TextView status;
    private LinearLayout purchaseHistory;
    private LinearLayout dailyHistory;
    private LinearLayout[] pages = new LinearLayout[4];
private LinearLayout content;
private LinearLayout bottomMenu;
private TextView[] navItems = new TextView[4];


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        OpenTagPackageReceiver.aggiornaRicevitore(this);
        chiediPermessoNotifiche();

        prefs = getSharedPreferences("WEED_TRACKER", MODE_PRIVATE);
        crypto = new CryptoHelper(this);

        createScreen();
        refreshScreen();
        refreshPurchaseHistory();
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
        content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);

        root.addView(content, new LinearLayout.LayoutParams(
         -1, 0, 1
        ));
        pages[0] = new LinearLayout(this);
        pages[0].setOrientation(LinearLayout.VERTICAL);

        content.addView(pages[0], new LinearLayout.LayoutParams(
            -1, -1
        ));
        pages[1] = new LinearLayout(this);
        pages[1].setOrientation(LinearLayout.VERTICAL);
        pages[1].setVisibility(android.view.View.GONE);

        content.addView(pages[1], new LinearLayout.LayoutParams(
            -1, -1
        ));
        pages[2] = new LinearLayout(this);
        pages[2].setOrientation(LinearLayout.VERTICAL);
        pages[2].setVisibility(android.view.View.GONE);

        content.addView(pages[2], new LinearLayout.LayoutParams(
           -1, -1
        ));
        pages[3] = new LinearLayout(this);
        pages[3].setOrientation(LinearLayout.VERTICAL);
        pages[3].setVisibility(android.view.View.GONE);

        content.addView(pages[3], new LinearLayout.LayoutParams(
          -1, -1
        ));

        TextView title = new TextView(this);
        title.setText("KONTAKANNE");
        title.setTextSize(55);
        title.setTextColor(Color.GREEN);
        //title.setTypeface(null, Typeface.BOLD);
        Typeface cannabisFont = Typeface.createFromAsset(getAssets(), "fonts/Cannabis.ttf");
        title.setTypeface(cannabisFont);
        title.setGravity(Gravity.CENTER);

        ImageView mascot = new ImageView(this);
mascot.setImageResource(R.drawable.kontakanne_mascotte);
mascot.setScaleType(ImageView.ScaleType.FIT_CENTER);
mascot.setAdjustViewBounds(true);

LinearLayout.LayoutParams mascotParams =
    new LinearLayout.LayoutParams(220, 220);

mascotParams.gravity = Gravity.CENTER;
mascotParams.bottomMargin = 5;

pages[0].addView(mascot, mascotParams);

pages[0].addView(title);

        TextView label = new TextView(this);
        label.setText("CANNONI DI OGGI");
        label.setTextColor(Color.LTGRAY);
        label.setTextSize(28);
        Typeface permanentMarkerFont = Typeface.createFromAsset(getAssets(), "fonts/PermanentMarker-Regular.ttf");
        label.setTypeface(permanentMarkerFont);
        label.setGravity(Gravity.CENTER);
        label.setPadding(0, 40, 0, 5);
        pages[0].addView(label);

        counter = new TextView(this);
        counter.setTextSize(76);
        counter.setTextColor(Color.rgb(126, 207, 142));
        counter.setTypeface(null, Typeface.BOLD);
        counter.setGravity(Gravity.CENTER);
        pages[0].addView(counter);

        status = new TextView(this);
        status.setText("Avvicina il telefono alla schedina NFC, se vuoi tenere traccia di quanto sei tossico!");
        status.setTextColor(Color.LTGRAY);
        Typeface comicNeueFont = Typeface.createFromAsset(getAssets(),
         "fonts/ComicNeue-BoldItalic.ttf");
        status.setTypeface(comicNeueFont);
        status.setGravity(Gravity.CENTER);
        status.setPadding(0, 10, 0, 30);
        pages[0].addView(status);

        Button purchaseButton = new Button(this);
        purchaseButton.setText("SEGNATI CHE HAI CHIAMATO AL BRASILIANO!");
        purchaseButton.setTypeface(comicNeueFont);
        purchaseButton.setOnClickListener(v -> {
        registerPurchase();
        refreshPurchaseHistory();
        });


TextView purchaseHistoryTitle = new TextView(this);
purchaseHistoryTitle.setText("STORICO AQUISTI");
purchaseHistoryTitle.setTextColor(Color.GREEN);
purchaseHistoryTitle.setTextSize(17);
purchaseHistoryTitle.setTypeface(permanentMarkerFont);
purchaseHistoryTitle.setPadding(0, 20, 0, 10);
pages[1].addView(purchaseHistoryTitle);

purchaseHistory = new LinearLayout(this);
purchaseHistory.setOrientation(LinearLayout.VERTICAL);
purchaseHistory.setTag("purchase_history");

pages[1].addView(purchaseHistory);


pages[1].addView(purchaseButton);

TextView dailyTitle = new TextView(this);
dailyTitle.setText("CANNONI FATTI AL GIORNO");
dailyTitle.setTextColor(Color.GREEN);
dailyTitle.setTextSize(17);
dailyTitle.setTypeface(permanentMarkerFont);
dailyTitle.setPadding(0, 20, 0, 10);
pages[2].addView(dailyTitle);

dailyHistory = new LinearLayout(this);
dailyHistory.setOrientation(LinearLayout.VERTICAL);
pages[2].addView(dailyHistory);

        TextView historyTitle = new TextView(this);
        historyTitle.setText("GIORNOPERGIORNO");
        historyTitle.setTextColor(Color.GREEN);
        historyTitle.setTextSize(17);
        historyTitle.setTypeface(permanentMarkerFont);
        historyTitle.setPadding(0, 15, 0, 12);
        pages[3].addView(historyTitle);

        ScrollView scroll = new ScrollView(this);

        history = new LinearLayout(this);
        history.setOrientation(LinearLayout.VERTICAL);

        scroll.addView(history);

        pages[3].addView(scroll, new LinearLayout.LayoutParams(
            -1, 0, 1
        ));

        Button undo = new Button(this);
        undo.setText("ANNULLA ULTIMO PRELIEVO");
        undo.setTypeface(comicNeueFont);
        undo.setOnClickListener(v -> undoLastEvent());

        pages[0].addView(undo);


        bottomMenu = new LinearLayout(this);
bottomMenu.setOrientation(LinearLayout.HORIZONTAL);
bottomMenu.setGravity(Gravity.CENTER);
bottomMenu.setBackgroundColor(Color.GREEN);

/* String[] labels = {
    "HOME",
    "ACQUISTI",
    "GIORNI",
    "STORICO"
}; */

int[] icons = {
    R.drawable.ic_home,
    R.drawable.ic_acquisti,
    R.drawable.ic_giorni,
    R.drawable.ic_storico
};

for (int i = 0; i < 4; i++) {
    final int index = i;

    LinearLayout item = new LinearLayout(this);
    item.setOrientation(LinearLayout.VERTICAL);
    item.setGravity(Gravity.CENTER);

    ImageView icon = new ImageView(this);
    icon.setImageResource(icons[i]);
    icon.setScaleType(ImageView.ScaleType.FIT_XY);

    LinearLayout.LayoutParams iconParams =
    new LinearLayout.LayoutParams(
        -1, -1
    );

//iconParams.setMargins(3, 2, 3, 0);
item.addView(icon, iconParams);

    // navItems[i] = new TextView(this);
    // navItems[i].setText(labels[i]);
    // navItems[i].setTextColor(Color.LTGRAY);
    // navItems[i].setTextSize(12);
    // navItems[i].setGravity(Gravity.CENTER);

    // item.addView(navItems[i]);

    bottomMenu.addView(item,
        new LinearLayout.LayoutParams(0, -1, 1));

    item.setOnClickListener(v -> showSection(index));
}

    root.addView(bottomMenu, new LinearLayout.LayoutParams(
    -1, 250
    ));

    showSection(0);

        setContentView(root);
    }

   private void showSection(int selected) {
    for (int i = 0; i < 4; i++) {
        pages[i].setVisibility(
            i == selected
                ? android.view.View.VISIBLE
                : android.view.View.GONE
        );
    }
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
            String json = crypto.decrypt(prefs.getString("events", "[]"));
            return new JSONArray(json);
        } catch (Exception e) {
            return new JSONArray();
        }
    }


private JSONArray getPurchases() {
    try {
        String json = crypto.decrypt(prefs.getString("purchases", "[]"));
        return new JSONArray(json);
    } catch (Exception e) {
        return new JSONArray();
    }
}

private void registerPurchase() {

    JSONArray purchases = getPurchases();

    try {
        JSONObject purchase = new JSONObject();
        purchase.put("timestamp", System.currentTimeMillis());

        purchases.put(purchase);

        String encrypted = crypto.encrypt(purchases.toString());
        boolean saved = prefs.edit()
            .putString("purchases", encrypted)
            .commit();

        if (saved) {
            status.setText("Acquisto registrato!");
        } else {
            status.setText("Errore nel salvataggio dell'acquisto");
        }

    } catch (Exception e) {
        status.setText("Errore nella registrazione");
    }
}


    private void refreshScreen() {

        JSONArray events = getEvents();

        String today = new SimpleDateFormat(
            "yyyy-MM-dd", Locale.getDefault()
        ).format(new Date());

        int count = 0;

        Map<String, Integer> dailyCounts = new TreeMap<>();

for (int i = 0; i < events.length(); i++) {
    try {
        long timestamp = events.getJSONObject(i)
            .getLong("timestamp");

        String day = new SimpleDateFormat(
            "yyyy-MM-dd", Locale.getDefault()
        ).format(new Date(timestamp));

        dailyCounts.put(
            day,
            dailyCounts.containsKey(day)
                ? dailyCounts.get(day) + 1
                : 1
        );

    } catch (Exception ignored) {}
}

dailyHistory.removeAllViews();

if (dailyCounts.isEmpty()) {
    TextView empty = new TextView(this);
    empty.setText("Nessun consumo registrato");
    empty.setTextColor(Color.LTGRAY);
    dailyHistory.addView(empty);
} else {
    for (Map.Entry<String, Integer> entry :
            ((TreeMap<String, Integer>) dailyCounts).descendingMap().entrySet()) {

       String day = entry.getKey();
String date = day.substring(8, 10) + "/" +
              day.substring(5, 7) + "/" +
              day.substring(0, 4);

        TextView item = new TextView(this);
        item.setText(date + "     " + entry.getValue() + " canne");
        item.setTextColor(Color.WHITE);
        item.setTextSize(16);
        item.setPadding(4, 8, 4, 8);

        dailyHistory.addView(item);
    }
}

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



private void refreshPurchaseHistory() {

    purchaseHistory.removeAllViews();

    JSONArray purchases = getPurchases();

    if (purchases.length() == 0) {
        TextView empty = new TextView(this);
        empty.setText("Nessun acquisto registrato");
        empty.setTextColor(Color.LTGRAY);
        purchaseHistory.addView(empty);
        return;
    }

    for (int i = purchases.length() - 1; i >= 0; i--) {
        try {
            long timestamp = purchases
                .getJSONObject(i)
                .getLong("timestamp");

            String dateTime = new SimpleDateFormat(
                "dd/MM/yyyy  HH:mm",
                Locale.getDefault()
            ).format(new Date(timestamp));

            TextView item = new TextView(this);
            item.setText("• Pacchetto aperto: " + dateTime);
            item.setTextColor(Color.WHITE);
            item.setTextSize(15);
            item.setPadding(4, 8, 4, 8);

            purchaseHistory.addView(item);

        } catch (Exception ignored) {}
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
            .putString("events", crypto.encrypt(events.toString()))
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
