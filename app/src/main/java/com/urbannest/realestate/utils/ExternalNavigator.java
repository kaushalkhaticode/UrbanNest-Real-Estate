package com.urbannest.realestate.utils;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.widget.Toast;

import com.urbannest.realestate.R;

/**
 * Implicit intents for public websites and a generic email enquiry.
 * Personal information is never added to the email body or the URI.
 */
public final class ExternalNavigator {

    private ExternalNavigator() {
    }

    public static Intent websiteIntent(String url) {
        return new Intent(Intent.ACTION_VIEW, Uri.parse(url));
    }

    public static Intent emailIntent() {
        String uri = "mailto:" + ExternalLinks.ENQUIRY_EMAIL
                + "?subject=" + Uri.encode(ExternalLinks.ENQUIRY_SUBJECT);
        return new Intent(Intent.ACTION_SENDTO, Uri.parse(uri));
    }

    public static boolean openWebsite(Activity activity, String url) {
        return launch(activity, websiteIntent(url), R.string.no_browser);
    }

    public static boolean composeEnquiry(Activity activity) {
        return launch(activity, emailIntent(), R.string.no_email_app);
    }

    private static boolean launch(Activity activity, Intent intent, int failureMessage) {
        try {
            activity.startActivity(intent);
            return true;
        } catch (ActivityNotFoundException ex) {
            Toast.makeText(activity, failureMessage, Toast.LENGTH_LONG).show();
            return false;
        }
    }
}
