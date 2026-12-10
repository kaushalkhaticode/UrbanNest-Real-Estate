package com.urbannest.realestate;

import android.app.Application;

import com.urbannest.realestate.models.FormDraft;
import com.urbannest.realestate.security.CryptoManager;
import com.urbannest.realestate.security.SecretCipher;

/**
 * Application entry point. Holds the session draft and the encryption implementation.
 * Identifiers kept here are not a substitute for Intent extras; activities still pass
 * customer, request and property ids explicitly.
 */
public class UrbanNestApp extends Application {

    private SecretCipher cipher;
    private FormDraft draft;

    public SecretCipher cipher() {
        if (cipher == null) {
            cipher = new CryptoManager();
        }
        return cipher;
    }

    /**
     * Test seam. Production code never calls this; the Keystore cipher is created on first use.
     */
    public void setCipherForTests(SecretCipher replacement) {
        this.cipher = replacement;
    }

    public FormDraft draft() {
        if (draft == null) {
            draft = new FormDraft();
        }
        return draft;
    }

    public void clearSession() {
        if (draft != null) {
            draft.clearAll();
        }
        draft = new FormDraft();
    }
}
