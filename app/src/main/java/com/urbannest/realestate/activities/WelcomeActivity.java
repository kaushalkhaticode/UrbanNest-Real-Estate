package com.urbannest.realestate.activities;

import android.content.Intent;
import android.os.Bundle;

import com.urbannest.realestate.R;
import com.urbannest.realestate.databinding.ActivityWelcomeBinding;
import com.urbannest.realestate.models.FormDraft;
import com.urbannest.realestate.utils.DateSources;
import com.urbannest.realestate.utils.IntentKeys;
import com.urbannest.realestate.utils.PrivacyPolicy;
import com.urbannest.realestate.utils.WorkflowRules;

/** Screen 1. Compulsory privacy acknowledgement, with optional marketing and research consent. */
public class WelcomeActivity extends BaseActivity {

    private ActivityWelcomeBinding binding;
    private boolean captureDraft = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityWelcomeBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        setupToolbar(binding.toolbar, R.string.app_name);
        bindProgress(binding.progressHeader, 1, R.string.step_welcome);
        binding.policyVersion.setText(getString(R.string.policy_version_label, PrivacyPolicy.VERSION));
        if (savedInstanceState == null) {
            restoreDraft();
        }
        binding.buttonStart.setOnClickListener(v -> continueFromWelcome());
    }

    @Override
    protected void onResume() {
        super.onResume();
        binding.buttonStart.setEnabled(true);
        captureDraft = true;
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (captureDraft) {
            writeDraft();
        }
    }

    private void restoreDraft() {
        FormDraft draft = app().draft();
        if (!draft.hasConsent) {
            return;
        }
        binding.privacyCheck.setChecked(draft.privacyAcknowledged);
        binding.marketingCheck.setChecked(draft.marketingConsent);
        binding.researchCheck.setChecked(draft.researchConsent);
    }

    private void writeDraft() {
        FormDraft draft = app().draft();
        draft.hasConsent = true;
        draft.privacyAcknowledged = binding.privacyCheck.isChecked();
        draft.marketingConsent = binding.marketingCheck.isChecked();
        draft.researchConsent = binding.researchCheck.isChecked();
    }

    private void continueFromWelcome() {
        binding.buttonStart.setEnabled(false);
        boolean acknowledged = binding.privacyCheck.isChecked();
        if (!WorkflowRules.canLeaveWelcome(acknowledged)) {
            binding.buttonStart.setEnabled(true);
            showMessage(binding.getRoot(), R.string.privacy_required);
            return;
        }
        boolean marketing = binding.marketingCheck.isChecked();
        boolean research = binding.researchCheck.isChecked();
        String timestamp = DateSources.nowTimestamp();
        FormDraft draft = app().draft();
        draft.hasConsent = true;
        draft.privacyAcknowledged = true;
        draft.marketingConsent = marketing;
        draft.researchConsent = research;
        draft.consentTimestamp = timestamp;

        // Intent data passing: consent choices only. Personal details are not collected yet.
        Intent intent = new Intent(this, ProfileActivity.class);
        intent.putExtra(IntentKeys.PRIVACY_ACK, true);
        intent.putExtra(IntentKeys.MARKETING, marketing);
        intent.putExtra(IntentKeys.RESEARCH, research);
        intent.putExtra(IntentKeys.CONSENT_TIMESTAMP, timestamp);
        intent.putExtra(IntentKeys.POLICY_VERSION, PrivacyPolicy.VERSION);
        intent.putExtra(IntentKeys.CUSTOMER_ID, draft.customerId);
        intent.putExtra(IntentKeys.REQUEST_ID, draft.requestId);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(intent);
    }
}
