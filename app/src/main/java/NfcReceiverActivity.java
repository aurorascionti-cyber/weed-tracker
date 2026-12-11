package com.weedtracker.app;

import android.app.Activity;
import android.content.Intent;
import android.nfc.NfcAdapter;
import android.nfc.Tag;
import android.os.Bundle;

public class NfcReceiverActivity extends Activity {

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

        NfcEventRegistrar.Result result =
            NfcEventRegistrar.register(this, uid.toString());

        if (result == NfcEventRegistrar.Result.REGISTERED) {
            new NfcNotification(this).show();
        }
    }
}
