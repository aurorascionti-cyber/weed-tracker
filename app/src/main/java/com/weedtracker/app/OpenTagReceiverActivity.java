package com.weedtracker.app;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;

import org.json.JSONObject;

public class OpenTagReceiverActivity extends Activity {

    public static final String ACTION_REGISTER =
        "com.weedtracker.app.action.REGISTER_NFC_EVENT";

    public static final String EXTRA_UID =
        "com.weedtracker.app.extra.NFC_UID";

    private static final String ACTION_EXECUTE =
        "org.opentag.action.EXECUTE_AUTOMATION";

    private static final String EXTRA_EVENT =
        "org.opentag.extra.EVENT";

    private static final String ACTION_ID =
        "register_nfc_event";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        try {
            Intent intent = getIntent();
            if (intent == null) return;

            String uid = null;

            // Protocollo universale OpenTag v1
            if (ACTION_EXECUTE.equals(intent.getAction())) {
                String json = intent.getStringExtra(EXTRA_EVENT);
                if (json == null) return;

                JSONObject event = new JSONObject(json);

                if (!"org.opentag".equals(event.optString("protocol"))
                        || event.optInt("version") != 1
                        || !"com.weedtracker.app".equals(
                            event.optString("applicationId"))
                        || !ACTION_ID.equals(event.optString("actionId"))) {
                    return;
                }

                uid = event.optString("hardwareUid", null);

            // Compatibilità con il vecchio protocollo
            } else if (ACTION_REGISTER.equals(intent.getAction())) {
                uid = intent.getStringExtra(EXTRA_UID);
            } else {
                return;
            }

            NfcEventRegistrar.Result result =
                NfcEventRegistrar.register(this, uid);

            if (result == NfcEventRegistrar.Result.REGISTERED) {
                new NfcNotification(this).show();
            }

        } catch (Exception e) {
            android.util.Log.e("WEED_TRACKER_OPENTAG",
                "Errore ricezione evento", e);
        } finally {
            finish();
        }
    }
}
