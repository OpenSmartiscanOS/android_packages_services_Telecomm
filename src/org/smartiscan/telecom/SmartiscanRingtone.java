package org.smartiscan.telecom;

import android.content.Context;
import android.net.Uri;
import android.provider.Settings;
import android.telecom.PhoneAccountHandle;
import android.telephony.SubscriptionManager;
import android.telephony.TelephonyManager;
import android.text.TextUtils;

/**
 * Smartiscan (P2.1, HOOKS.md): default ringtone of the second SIM, as A11 TelecomSmartisan RingtoneFactory
 * (DEFAULT_RINGTONE_URI_2 for slot 1 while multi-SIM is on). The URI is Settings.System
 * smartiscan_ringtone_sim2, written by the Smartiscan sound settings; empty or unset = native (one default
 * ringtone). Only used when the contact has no ringtone of its own.
 */
public final class SmartiscanRingtone {
    public static final String KEY_SIM2 = "smartiscan_ringtone_sim2";

    private SmartiscanRingtone() {}

    /** The second SIM ringtone for a call through [account], or null to keep the native default. */
    public static Uri sim2Ringtone(Context context, PhoneAccountHandle account) {
        if (context == null || account == null) return null;
        try {
            String value = Settings.System.getString(context.getContentResolver(), KEY_SIM2);
            if (TextUtils.isEmpty(value)) return null;
            TelephonyManager tm = context.getSystemService(TelephonyManager.class);
            if (tm == null || tm.getActiveModemCount() < 2) return null;
            int subId = tm.getSubscriptionId(account);
            if (!SubscriptionManager.isValidSubscriptionId(subId)) return null;
            return SubscriptionManager.getSlotIndex(subId) == 1 ? Uri.parse(value) : null;
        } catch (RuntimeException e) {
            return null;
        }
    }
}
