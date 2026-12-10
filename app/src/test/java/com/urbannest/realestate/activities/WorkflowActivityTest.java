package com.urbannest.realestate.activities;

import android.content.Intent;
import android.os.Bundle;
import android.os.Looper;
import android.widget.CheckBox;
import android.widget.TextView;

import androidx.test.core.app.ApplicationProvider;

import com.urbannest.realestate.R;
import com.urbannest.realestate.UrbanNestApp;
import com.urbannest.realestate.database.ConsentRepository;
import com.urbannest.realestate.database.CustomerRepository;
import com.urbannest.realestate.database.DatabaseContract;
import com.urbannest.realestate.database.DatabaseHelper;
import com.urbannest.realestate.security.TestAesGcmCipher;
import com.urbannest.realestate.utils.DateSources;
import com.urbannest.realestate.utils.ExternalLinks;
import com.urbannest.realestate.utils.ExternalNavigator;
import com.urbannest.realestate.utils.IntentKeys;
import com.urbannest.realestate.utils.PrivacyPolicy;
import com.urbannest.realestate.utils.SystemDateProvider;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.shadows.ShadowToast;

import java.time.LocalDate;

import static org.robolectric.Shadows.shadowOf;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

@RunWith(RobolectricTestRunner.class)
public class WorkflowActivityTest {

    @Before
    public void setUp() {
        UrbanNestApp app = ApplicationProvider.getApplicationContext();
        DatabaseHelper.resetForTests();
        app.deleteDatabase(DatabaseContract.DB_NAME);
        app.setCipherForTests(new TestAesGcmCipher());
        app.clearSession();
        DateSources.useProvider(() -> LocalDate.of(2026, 12, 10));
    }

    @After
    public void tearDown() {
        DateSources.useProvider(new SystemDateProvider());
        DatabaseHelper.resetForTests();
        UrbanNestApp app = ApplicationProvider.getApplicationContext();
        app.deleteDatabase(DatabaseContract.DB_NAME);
        app.clearSession();
    }

    @Test
    public void privacyAcknowledgementIsRequired() {
        try (ActivityController<WelcomeActivity> controller = Robolectric.buildActivity(WelcomeActivity.class).setup()) {
            WelcomeActivity activity = controller.get();
            activity.findViewById(R.id.buttonStart).performClick();
            shadowOf(Looper.getMainLooper()).idle();
            assertNull(shadowOf(activity).getNextStartedActivity());
            TextView snack = activity.findViewById(com.google.android.material.R.id.snackbar_text);
            assertNotNull(snack);
            assertEquals(activity.getString(R.string.privacy_required), snack.getText().toString());
        }
    }

    @Test
    public void startPassesConsentExtrasAndNotPersonalFields() {
        try (ActivityController<WelcomeActivity> controller = Robolectric.buildActivity(WelcomeActivity.class).setup()) {
            WelcomeActivity activity = controller.get();
            ((CheckBox) activity.findViewById(R.id.privacyCheck)).setChecked(true);
            ((CheckBox) activity.findViewById(R.id.marketingCheck)).setChecked(true);
            activity.findViewById(R.id.buttonStart).performClick();
            Intent next = shadowOf(activity).getNextStartedActivity();
            assertNotNull(next);
            assertEquals(ProfileActivity.class.getName(), next.getComponent().getClassName());
            Bundle extras = next.getExtras();
            assertNotNull(extras);
            assertTrue(extras.getBoolean(IntentKeys.PRIVACY_ACK));
            assertTrue(extras.getBoolean(IntentKeys.MARKETING));
            assertFalse(extras.getBoolean(IntentKeys.RESEARCH));
            assertEquals(PrivacyPolicy.VERSION, extras.getString(IntentKeys.POLICY_VERSION));
            assertFalse(extras.containsKey("email"));
            assertFalse(extras.containsKey("phone"));
            assertFalse(extras.containsKey("licence_number"));
        }
    }

    @Test
    public void welcomeRestoresAcknowledgementAfterRecreation() {
        try (ActivityController<WelcomeActivity> controller = Robolectric.buildActivity(WelcomeActivity.class).setup()) {
            ((CheckBox) controller.get().findViewById(R.id.privacyCheck)).setChecked(true);
            ((CheckBox) controller.get().findViewById(R.id.researchCheck)).setChecked(true);
            Bundle state = new Bundle();
            controller.saveInstanceState(state).pause().stop().destroy();
            try (ActivityController<WelcomeActivity> recreated =
                         Robolectric.buildActivity(WelcomeActivity.class).setup(state)) {
                assertTrue(((CheckBox) recreated.get().findViewById(R.id.privacyCheck)).isChecked());
                assertTrue(((CheckBox) recreated.get().findViewById(R.id.researchCheck)).isChecked());
                assertFalse(((CheckBox) recreated.get().findViewById(R.id.marketingCheck)).isChecked());
            }
        }
    }

    @Test
    public void invalidProfileDoesNotAdvance() {
        Intent launch = profileIntent();
        try (ActivityController<ProfileActivity> controller =
                     Robolectric.buildActivity(ProfileActivity.class, launch).setup()) {
            ProfileActivity activity = controller.get();
            activity.findViewById(R.id.nameInput).setTag(null);
            ((TextView) activity.findViewById(R.id.nameInput)).setText("Alex Morgan");
            ((TextView) activity.findViewById(R.id.phoneInput)).setText("12345");
            ((TextView) activity.findViewById(R.id.emailInput)).setText("not-an-email");
            activity.findViewById(R.id.buttonNext).performClick();
            assertNull(shadowOf(activity).getNextStartedActivity());
        }
    }

    @Test
    public void validProfileSavesEncryptedCustomerAndPassesOnlyTheId() {
        Intent launch = profileIntent();
        try (ActivityController<ProfileActivity> controller =
                     Robolectric.buildActivity(ProfileActivity.class, launch).setup()) {
            ProfileActivity activity = controller.get();
            ((TextView) activity.findViewById(R.id.nameInput)).setText("Alex Morgan");
            ((TextView) activity.findViewById(R.id.phoneInput)).setText("0412 345 678");
            ((TextView) activity.findViewById(R.id.addressInput)).setText("10 Example Street, Sydney");
            ((TextView) activity.findViewById(R.id.emailInput)).setText("alex@example.com");
            ((TextView) activity.findViewById(R.id.licenceInput)).setText("NSW12345");
            ((TextView) activity.findViewById(R.id.stateInput)).setText("NSW");
            activity.applyDateOfBirth(LocalDate.of(1990, 5, 15));
            activity.findViewById(R.id.buttonNext).performClick();

            Intent next = shadowOf(activity).getNextStartedActivity();
            assertNotNull(next);
            assertEquals(CategoryActivity.class.getName(), next.getComponent().getClassName());
            Bundle extras = next.getExtras();
            assertNotNull(extras);
            long customerId = extras.getLong(IntentKeys.CUSTOMER_ID);
            assertTrue(customerId > 0);
            assertFalse(extras.containsKey(IntentKeys.PRIVACY_ACK) && extras.containsKey("email"));
            assertFalse(extras.containsKey("email"));

            UrbanNestApp app = ApplicationProvider.getApplicationContext();
            CustomerRepository repository = new CustomerRepository(app, app.cipher());
            assertEquals("Alex Morgan", repository.findById(customerId).getFullName());
            assertEquals("2026-12-10", repository.findById(customerId).getRegistrationDate());
            assertFalse(repository.rawStoredFullName(customerId).contains("Alex"));
            ConsentRepository records = new ConsentRepository(app);
            assertTrue(records.latestForCustomer(customerId).isResearchConsent());
            assertFalse(records.latestForCustomer(customerId).isMarketingConsent());
            assertEquals(36, com.urbannest.realestate.utils.AgeCalculator.ageYears(
                    repository.findById(customerId).getDateOfBirth(), DateSources.today()));
        }
    }

    @Test
    public void categoryIsRequiredAndIsPassedForward() {
        try (ActivityController<CategoryActivity> controller = Robolectric.buildActivity(CategoryActivity.class).setup()) {
            CategoryActivity activity = controller.get();
            activity.findViewById(R.id.buttonNext).performClick();
            assertNull(shadowOf(activity).getNextStartedActivity());
            activity.findViewById(R.id.cardSell).performClick();
            activity.findViewById(R.id.buttonNext).performClick();
            Intent next = shadowOf(activity).getNextStartedActivity();
            assertNotNull(next);
            assertEquals(CriteriaActivity.class.getName(), next.getComponent().getClassName());
            assertEquals("Sell", next.getStringExtra(IntentKeys.CATEGORY));
        }
    }

    @Test
    public void backFromCategoryReturnsWithoutStartingAnotherScreen() {
        try (ActivityController<CategoryActivity> controller = Robolectric.buildActivity(CategoryActivity.class).setup()) {
            controller.get().findViewById(R.id.buttonBack).performClick();
            assertTrue(controller.get().isFinishing());
        }
    }

    @Test
    public void externalLinksUseImplicitIntentsWithoutPersonalData() {
        try (ActivityController<WelcomeActivity> controller = Robolectric.buildActivity(WelcomeActivity.class).setup()) {
            WelcomeActivity activity = controller.get();
            assertTrue(ExternalNavigator.openWebsite(activity, ExternalLinks.SERVICE_NSW));
            Intent website = shadowOf(activity).getNextStartedActivity();
            assertEquals(Intent.ACTION_VIEW, website.getAction());
            assertEquals(ExternalLinks.SERVICE_NSW, website.getData().toString());

            Intent email = ExternalNavigator.emailIntent();
            assertEquals(Intent.ACTION_SENDTO, email.getAction());
            assertEquals("mailto", email.getData().getScheme());
            assertTrue(email.getData().toString().contains(ExternalLinks.ENQUIRY_EMAIL));
            assertNull(email.getStringExtra(Intent.EXTRA_TEXT));
            assertNull(email.getStringExtra(Intent.EXTRA_EMAIL));
        }
    }

    @Test
    public void missingExternalAppShowsAMessage() {
        try (ActivityController<ThrowingActivity> controller = Robolectric.buildActivity(ThrowingActivity.class).setup()) {
            boolean opened = ExternalNavigator.openWebsite(controller.get(), ExternalLinks.AUSTRAC);
            assertFalse(opened);
            assertNotNull(ShadowToast.getLatestToast());
        }
    }

    private static Intent profileIntent() {
        Intent intent = new Intent(ApplicationProvider.getApplicationContext(), ProfileActivity.class);
        intent.putExtra(IntentKeys.PRIVACY_ACK, true);
        intent.putExtra(IntentKeys.MARKETING, false);
        intent.putExtra(IntentKeys.RESEARCH, true);
        intent.putExtra(IntentKeys.CONSENT_TIMESTAMP, "2026-12-10T10:00:00+11:00");
        intent.putExtra(IntentKeys.POLICY_VERSION, PrivacyPolicy.VERSION);
        return intent;
    }

    public static class ThrowingActivity extends android.app.Activity {
        @Override
        public void startActivity(Intent intent, Bundle options) {
            throw new android.content.ActivityNotFoundException("missing");
        }
    }
}
