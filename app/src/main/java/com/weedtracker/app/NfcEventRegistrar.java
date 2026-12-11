package com.weedtracker.app;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.Locale;

public class NfcEventRegistrar {

    public enum Result {
        REGISTERED,
        DUPLICATE,
        WRONG_TAG,
        ERROR
    }

    public static Result register(Context context, String uid) {

        if (uid == null || uid.trim().isEmpty()) {
            return Result.ERROR;
        }

        String currentUid = uid
            .replace(":", "")
            .replace("-", "")
            .replace(" ", "")
            .toUpperCase(Locale.ROOT);

        SharedPreferences prefs =
            context.getSharedPreferences("WEED_TRACKER", Context.MODE_PRIVATE);

        String associatedUid = prefs.getString("associated_uid", "");

        if (associatedUid.isEmpty()) {
            if (!prefs.edit()
                .putString("associated_uid", currentUid)
                .commit()) {
                return Result.ERROR;
            }
        } else if (!associatedUid.equals(currentUid)) {
            return Result.WRONG_TAG;
        }

        long now = System.currentTimeMillis();
        long last = prefs.getLong("last_event_time", 0);

        if (now - last < 3000) {
            return Result.DUPLICATE;
        }

        try {
            JSONArray events =
                new JSONArray(prefs.getString("events", "[]"));

            JSONObject event = new JSONObject();
            event.put("uid", currentUid);
            event.put("timestamp", now);
            events.put(event);

            boolean saved = prefs.edit()
                .putString("events", events.toString())
                .putLong("last_event_time", now)
                .commit();

            return saved ? Result.REGISTERED : Result.ERROR;

        } catch (Exception e) {
            return Result.ERROR;
        }
    }
}
