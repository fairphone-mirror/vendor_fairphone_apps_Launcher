package com.fairphone.fplauncher3;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/**
 * Empty {@link BroadcastReceiver} to indicate that customization of the launcher
 * is provided in resources.
 */
class PartnerCustomizationReceiver extends BroadcastReceiver {
    private static String TAG = "FairphonePartnerCustomization";

    public PartnerCustomizationReceiver() {
    }

    @Override
    public void onReceive(Context context, Intent intent) {
    }
}
