package com.urbannest.realestate.utils;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Remembers which request the customer confirmed. Only the request id is stored.
 * The file is excluded from backup with the rest of the app's private data.
 */
public class ConfirmationStore {

    private static final String PREFS = "urbannest_request_flags";
    private static final String KEY_CONFIRMED = "confirmed_request_id";

    private final SharedPreferences preferences;

    public ConfirmationStore(Context context) {
        preferences = context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public void confirm(long requestId) {
        preferences.edit().putLong(KEY_CONFIRMED, requestId).apply();
    }

    public boolean isConfirmed(long requestId) {
        return requestId > 0 && preferences.getLong(KEY_CONFIRMED, -1L) == requestId;
    }

    public void clearIfMatches(long requestId) {
        if (isConfirmed(requestId)) {
            clear();
        }
    }

    public void clear() {
        preferences.edit().clear().apply();
    }
}
