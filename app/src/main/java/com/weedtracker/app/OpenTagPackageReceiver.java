package com.weedtracker.app;

import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;

public class OpenTagPackageReceiver extends BroadcastReceiver {

    private static final String OPENTAG_PACKAGE = "org.opentag";

    @Override
    public void onReceive(Context context, Intent intent) {

        if (intent == null || intent.getData() == null) return;

        String packageName = intent.getData().getSchemeSpecificPart();

        if (!OPENTAG_PACKAGE.equals(packageName)) return;

        // Ignora la rimozione temporanea durante un aggiornamento.
        if (intent.getBooleanExtra(Intent.EXTRA_REPLACING, false)) return;

        aggiornaRicevitore(context);
    }

    public static void aggiornaRicevitore(Context context) {

        boolean opentagPresent;

        try {
            context.getPackageManager().getPackageInfo(OPENTAG_PACKAGE, 0);
            opentagPresent = true;
        } catch (PackageManager.NameNotFoundException e) {
            opentagPresent = false;
        }

        ComponentName receiver = new ComponentName(
            context, NfcReceiverActivity.class
        );

        context.getPackageManager().setComponentEnabledSetting(
            receiver,
            opentagPresent
                ? PackageManager.COMPONENT_ENABLED_STATE_DISABLED
                : PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
            PackageManager.DONT_KILL_APP
        );
    }
}
