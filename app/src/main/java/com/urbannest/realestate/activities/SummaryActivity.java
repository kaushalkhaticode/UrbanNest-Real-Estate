package com.urbannest.realestate.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.google.android.material.checkbox.MaterialCheckBox;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.urbannest.realestate.R;
import com.urbannest.realestate.database.ConsentRepository;
import com.urbannest.realestate.database.CustomerRepository;
import com.urbannest.realestate.database.PropertyRepository;
import com.urbannest.realestate.database.RequestRepository;
import com.urbannest.realestate.databinding.ActivitySummaryBinding;
import com.urbannest.realestate.models.ConsentRecord;
import com.urbannest.realestate.models.Customer;
import com.urbannest.realestate.models.FormDraft;
import com.urbannest.realestate.models.Property;
import com.urbannest.realestate.models.PropertyRequest;
import com.urbannest.realestate.utils.AgeCalculator;
import com.urbannest.realestate.utils.Categories;
import com.urbannest.realestate.utils.ConfirmationStore;
import com.urbannest.realestate.utils.DateSources;
import com.urbannest.realestate.utils.ExternalLinks;
import com.urbannest.realestate.utils.ExternalNavigator;
import com.urbannest.realestate.utils.FormatUtils;
import com.urbannest.realestate.utils.ImageResolver;
import com.urbannest.realestate.utils.IntentExtras;
import com.urbannest.realestate.utils.IntentKeys;
import com.urbannest.realestate.utils.PrivacyPolicy;

/** Screen 6. Reviews the request and provides access, correction, deletion and consent controls. */
public class SummaryActivity extends BaseActivity {

    private ActivitySummaryBinding binding;
    private CustomerRepository customers;
    private RequestRepository requests;
    private PropertyRepository properties;
    private ConsentRepository consentRepository;
    private ConfirmationStore confirmations;
    private long customerId = -1L;
    private long requestId = -1L;
    private Customer customer;
    private PropertyRequest request;
    private Property property;
    private ConsentRecord consent;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySummaryBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        customers = new CustomerRepository(this, app().cipher());
        requests = new RequestRepository(this);
        properties = new PropertyRepository(this);
        consentRepository = new ConsentRepository(this);
        confirmations = new ConfirmationStore(this);
        setupToolbar(binding.toolbar, R.string.step_summary);
        bindProgress(binding.progressHeader, 6, R.string.step_summary);
        readIds();
        binding.navButtons.buttonBack.setOnClickListener(v -> finish());
        binding.navButtons.buttonNext.setText(R.string.confirm);
        binding.navButtons.buttonNext.setOnClickListener(v -> confirmRequest());
        binding.editProfile.setOnClickListener(v -> editProfile());
        binding.editCategory.setOnClickListener(v -> editCategory());
        binding.editCriteria.setOnClickListener(v -> editCriteria());
        binding.editProperty.setOnClickListener(v -> editProperty());
        binding.viewData.setOnClickListener(v -> viewData());
        binding.updateData.setOnClickListener(v -> editProfile());
        binding.deleteData.setOnClickListener(v -> confirmDelete());
        binding.manageConsent.setOnClickListener(v -> manageConsent());
        binding.withdrawConsent.setOnClickListener(v -> withdrawOptional());
        binding.newRequest.setOnClickListener(v -> confirmNewRequest());
        binding.emailFab.setOnClickListener(v -> ExternalNavigator.composeEnquiry(this));
        binding.linkServiceNsw.setOnClickListener(v -> ExternalNavigator.openWebsite(this, ExternalLinks.SERVICE_NSW));
        binding.linkNswGov.setOnClickListener(v -> ExternalNavigator.openWebsite(this, ExternalLinks.NSW_GOV));
        binding.linkFairTrading.setOnClickListener(v -> ExternalNavigator.openWebsite(this, ExternalLinks.FAIR_TRADING));
        binding.linkAustrac.setOnClickListener(v -> ExternalNavigator.openWebsite(this, ExternalLinks.AUSTRAC));
        binding.linkSes.setOnClickListener(v -> ExternalNavigator.openWebsite(this, ExternalLinks.SES_NSW));
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        readIds();
    }

    @Override
    protected void onResume() {
        super.onResume();
        binding.navButtons.buttonNext.setEnabled(true);
        loadSummary();
    }

    @Override
    protected void onDestroy() {
        if (customer != null) {
            customer.clearSensitive();
            customer = null;
        }
        super.onDestroy();
    }

    private void readIds() {
        Bundle extras = getIntent().getExtras();
        long extraCustomer = IntentExtras.customerId(extras);
        long extraRequest = IntentExtras.requestId(extras);
        if (extraCustomer > 0) {
            customerId = extraCustomer;
        }
        if (extraRequest > 0) {
            requestId = extraRequest;
        }
        if (customerId <= 0) {
            customerId = app().draft().customerId;
        }
        if (requestId <= 0) {
            requestId = app().draft().requestId;
        }
    }

    private void loadSummary() {
        customer = customerId > 0 ? customers.findById(customerId) : null;
        request = requestId > 0 ? requests.findById(requestId) : null;
        if (request == null && customerId > 0) {
            request = requests.latestForCustomer(customerId);
            if (request != null) {
                requestId = request.getId();
            }
        }
        property = request != null && request.getPropertyId() > 0
                ? properties.findById(request.getPropertyId()) : null;
        consent = customerId > 0 ? consentRepository.latestForCustomer(customerId) : null;
        bindProfile();
        bindRequest();
        bindConsent();
        bindChart();
        boolean confirmed = confirmations.isConfirmed(requestId);
        binding.confirmedBanner.setVisibility(confirmed ? View.VISIBLE : View.GONE);
    }

    private void bindProfile() {
        if (customer == null) {
            binding.profileSummary.setText(R.string.missing_profile);
            return;
        }
        StringBuilder text = new StringBuilder();
        text.append(getString(R.string.summary_line_name, customer.getFullName())).append('\n');
        text.append(getString(R.string.summary_line_phone, customer.getPhone())).append('\n');
        text.append(getString(R.string.summary_line_address, customer.getAddress())).append('\n');
        text.append(getString(R.string.summary_line_email, customer.getEmail())).append('\n');
        text.append(getString(R.string.summary_line_licence, customer.getLicenceNumber())).append('\n');
        text.append(getString(R.string.summary_line_state, customer.getRegistrationState())).append('\n');
        text.append(getString(R.string.summary_line_dob, FormatUtils.displayDate(customer.getDateOfBirth()))).append('\n');
        try {
            int age = AgeCalculator.ageYears(customer.getDateOfBirth(), DateSources.today());
            text.append(getString(R.string.summary_line_age, age)).append('\n');
        } catch (RuntimeException ex) {
            text.append(getString(R.string.age_pending)).append('\n');
        }
        text.append(getString(R.string.summary_line_registered, FormatUtils.displayDate(customer.getRegistrationDate())));
        binding.profileSummary.setText(text.toString());
    }

    private void bindRequest() {
        if (request == null) {
            binding.categorySummary.setText(R.string.error_category);
            binding.criteriaSummary.setText(R.string.blank_number);
            binding.notesSummary.setText(R.string.no_notes);
            showProperty(null);
            return;
        }
        binding.categorySummary.setText(request.getCategory());
        StringBuilder criteria = new StringBuilder();
        criteria.append(getString(R.string.summary_type, request.getPropertyType())).append('\n');
        criteria.append(getString(R.string.summary_suburb, request.getSuburb())).append('\n');
        String min = FormatUtils.price(request.getCategory(), request.getMinPrice());
        String max = FormatUtils.price(request.getCategory(), request.getMaxPrice());
        int priceLabel = Categories.weeklyPricing(request.getCategory())
                ? R.string.summary_prices_rent : R.string.summary_prices_sale;
        criteria.append(getString(priceLabel, min, max)).append('\n');
        String bedrooms = request.getBedrooms() == null || Categories.isLand(request.getPropertyType())
                ? (Categories.isLand(request.getPropertyType()) ? getString(R.string.not_applicable) : getString(R.string.any))
                : Integer.toString(request.getBedrooms());
        criteria.append(getString(R.string.summary_bedrooms, bedrooms)).append('\n');
        String year = request.getYearBuilt() == null || Categories.isLand(request.getPropertyType())
                ? (Categories.isLand(request.getPropertyType()) ? getString(R.string.not_applicable) : getString(R.string.any))
                : Integer.toString(request.getYearBuilt());
        criteria.append(getString(R.string.summary_year, year)).append('\n');
        String area = request.getArea() == null ? getString(R.string.any) : request.getArea() + " m²";
        criteria.append(getString(R.string.summary_area, area));
        binding.criteriaSummary.setText(criteria.toString());
        String notes = request.getNotes();
        binding.notesSummary.setText(notes == null || notes.isEmpty() ? getString(R.string.no_notes) : notes);
        showProperty(property);
    }

    private void showProperty(Property selected) {
        if (selected == null) {
            binding.propertyImage.setVisibility(View.GONE);
            binding.propertySummary.setText("");
            binding.propertyMissing.setVisibility(View.VISIBLE);
            return;
        }
        binding.propertyMissing.setVisibility(View.GONE);
        binding.propertyImage.setVisibility(View.VISIBLE);
        binding.propertyImage.setImageResource(ImageResolver.drawableId(this, selected.getImageResource()));
        binding.propertyImage.setContentDescription(getString(R.string.property_image_description, selected.getPropertyName()));
        StringBuilder text = new StringBuilder();
        text.append(selected.getPropertyName()).append('\n');
        text.append(selected.getCategory()).append(" · ").append(selected.getPropertyType()).append('\n');
        text.append(selected.getSuburb()).append('\n');
        text.append(FormatUtils.price(selected.getCategory(), selected.getPrice())).append('\n');
        if (Categories.isLand(selected.getPropertyType()) || selected.getBedrooms() <= 0) {
            text.append(getString(R.string.bedrooms_na)).append('\n');
        } else {
            text.append(getString(R.string.bedrooms_value, selected.getBedrooms())).append('\n');
        }
        if (Categories.isLand(selected.getPropertyType()) || selected.getYearBuilt() <= 0) {
            text.append(getString(R.string.year_na)).append('\n');
        } else {
            text.append(getString(R.string.year_value, selected.getYearBuilt())).append('\n');
        }
        text.append(getString(R.string.area_value, selected.getArea())).append('\n');
        text.append(selected.getDescription());
        binding.propertySummary.setText(text.toString());
    }

    private void bindConsent() {
        if (consent == null) {
            binding.consentSummary.setText(R.string.privacy_required);
            return;
        }
        StringBuilder text = new StringBuilder();
        text.append(getString(R.string.consent_ack_yes)).append('\n');
        text.append(getString(consent.isMarketingConsent()
                ? R.string.consent_marketing_on : R.string.consent_marketing_off)).append('\n');
        text.append(getString(consent.isResearchConsent()
                ? R.string.consent_research_on : R.string.consent_research_off)).append('\n');
        text.append(getString(R.string.consent_when, consent.getTimestamp())).append('\n');
        text.append(getString(R.string.consent_version, consent.getPolicyVersion()));
        binding.consentSummary.setText(text.toString());
    }

    private void bindChart() {
        int score = 0;
        if (consent != null && consent.isPrivacyAcknowledged()) {
            score++;
        }
        if (customer != null && customer.getFullName() != null && !customer.getFullName().isEmpty()) {
            score++;
        }
        if (request != null && Categories.isCategory(request.getCategory())) {
            score++;
        }
        if (request != null && Categories.isPropertyType(request.getPropertyType()) && request.getMaxPrice() >= 1) {
            score++;
        }
        if (property != null) {
            score++;
        }
        binding.completionChart.setCompleted(score, 5);
        binding.completionLabel.setText(getString(R.string.completion_caption, score, 5));
    }

    private void confirmRequest() {
        if (property == null || request == null) {
            showMessage(binding.getRoot(), R.string.error_property);
            return;
        }
        confirmations.confirm(requestId);
        binding.confirmedBanner.setVisibility(View.VISIBLE);
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.confirmed_title)
                .setMessage(R.string.confirmed_message)
                .setPositiveButton(R.string.ok, null)
                .show();
    }

    private void editProfile() {
        Intent intent = new Intent(this, ProfileActivity.class);
        intent.putExtra(IntentKeys.CUSTOMER_ID, customerId);
        intent.putExtra(IntentKeys.REQUEST_ID, requestId);
        intent.putExtra(IntentKeys.EDIT_MODE, true);
        startActivity(intent);
    }

    private void editCategory() {
        Intent intent = new Intent(this, CategoryActivity.class);
        intent.putExtra(IntentKeys.CUSTOMER_ID, customerId);
        intent.putExtra(IntentKeys.REQUEST_ID, requestId);
        intent.putExtra(IntentKeys.EDIT_MODE, true);
        if (request != null) {
            intent.putExtra(IntentKeys.CATEGORY, request.getCategory());
        }
        startActivity(intent);
    }

    private void editCriteria() {
        Intent intent = new Intent(this, CriteriaActivity.class);
        intent.putExtra(IntentKeys.CUSTOMER_ID, customerId);
        intent.putExtra(IntentKeys.REQUEST_ID, requestId);
        intent.putExtra(IntentKeys.EDIT_MODE, true);
        if (request != null) {
            intent.putExtra(IntentKeys.CATEGORY, request.getCategory());
            IntentExtras.putCriteria(intent, request.toCriteria());
        }
        startActivity(intent);
    }

    private void editProperty() {
        Intent intent = new Intent(this, ListingsActivity.class);
        intent.putExtra(IntentKeys.CUSTOMER_ID, customerId);
        intent.putExtra(IntentKeys.REQUEST_ID, requestId);
        intent.putExtra(IntentKeys.EDIT_MODE, true);
        if (request != null) {
            intent.putExtra(IntentKeys.PROPERTY_ID, request.getPropertyId());
            IntentExtras.putCriteria(intent, request.toCriteria());
        }
        startActivity(intent);
    }

    private void viewData() {
        loadSummary();
        StringBuilder body = new StringBuilder();
        body.append(getString(R.string.view_data_intro)).append("\n\n");
        if (customer != null) {
            body.append(binding.profileSummary.getText()).append("\n\n");
        }
        if (request != null) {
            body.append(request.getCategory()).append('\n');
            body.append(binding.criteriaSummary.getText()).append("\n\n");
            body.append(binding.notesSummary.getText()).append("\n\n");
        }
        if (property != null) {
            body.append(property.getPropertyName()).append("\n\n");
        }
        if (consent != null) {
            body.append(binding.consentSummary.getText()).append("\n\n");
        }
        body.append(getString(R.string.view_data_requests, requests.countForCustomer(customerId)));
        ScrollView scroll = new ScrollView(this);
        TextView text = new TextView(this);
        int pad = dp(20);
        text.setPadding(pad, pad, pad, pad);
        text.setText(body.toString());
        text.setTextIsSelectable(true);
        text.setTextColor(getColor(R.color.text_primary));
        scroll.addView(text);
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.view_data_title)
                .setView(scroll)
                .setPositiveButton(R.string.ok, null)
                .show();
    }

    private void manageConsent() {
        if (consent == null || customerId <= 0) {
            showMessage(binding.getRoot(), R.string.missing_profile);
            return;
        }
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        int pad = dp(20);
        layout.setPadding(pad, pad, pad, pad);
        TextView explanation = new TextView(this);
        explanation.setText(R.string.manage_consent_body);
        explanation.setTextColor(getColor(R.color.text_secondary));
        MaterialCheckBox acknowledgement = new MaterialCheckBox(this);
        acknowledgement.setText(R.string.ack_locked);
        acknowledgement.setChecked(true);
        acknowledgement.setEnabled(false);
        MaterialCheckBox marketingBox = new MaterialCheckBox(this);
        marketingBox.setText(R.string.marketing_label);
        marketingBox.setChecked(consent.isMarketingConsent());
        MaterialCheckBox researchBox = new MaterialCheckBox(this);
        researchBox.setText(R.string.research_label);
        researchBox.setChecked(consent.isResearchConsent());
        layout.addView(explanation);
        layout.addView(acknowledgement);
        layout.addView(marketingBox);
        layout.addView(researchBox);
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.manage_consent_title)
                .setView(layout)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.save, (dialog, which) -> {
                    if (saveConsent(marketingBox.isChecked(), researchBox.isChecked())) {
                        showMessage(binding.getRoot(), R.string.consent_saved);
                    }
                })
                .show();
    }

    private void withdrawOptional() {
        if (consent == null) {
            showMessage(binding.getRoot(), R.string.missing_profile);
            return;
        }
        if (!consent.isMarketingConsent() && !consent.isResearchConsent()) {
            showMessage(binding.getRoot(), R.string.withdraw_none);
            return;
        }
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.withdraw_title)
                .setMessage(R.string.withdraw_message)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.withdraw_optional, (dialog, which) -> {
                    if (saveConsent(false, false)) {
                        showMessage(binding.getRoot(), R.string.withdraw_done);
                    }
                })
                .show();
    }

    private boolean saveConsent(boolean marketing, boolean research) {
        ConsentRecord updated = new ConsentRecord();
        updated.setCustomerId(customerId);
        updated.setPrivacyAcknowledged(true);
        updated.setMarketingConsent(marketing);
        updated.setResearchConsent(research);
        updated.setTimestamp(DateSources.nowTimestamp());
        updated.setPolicyVersion(consent != null && !consent.getPolicyVersion().isEmpty()
                ? consent.getPolicyVersion() : PrivacyPolicy.VERSION);
        try {
            consentRepository.insert(updated);
            loadSummary();
            return true;
        } catch (RuntimeException ex) {
            showMessage(binding.getRoot(), R.string.error_save);
            return false;
        }
    }

    private void confirmDelete() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.delete_title)
                .setMessage(R.string.delete_message)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.delete_confirm, (dialog, which) -> deleteData())
                .show();
    }

    private void deleteData() {
        try {
            if (customerId > 0) {
                customers.deleteCustomer(customerId);
            }
        } catch (RuntimeException ex) {
            showMessage(binding.getRoot(), R.string.error_save);
            return;
        }
        confirmations.clear();
        app().clearSession();
        if (customer != null) {
            customer.clearSensitive();
            customer = null;
        }
        request = null;
        property = null;
        consent = null;
        binding.profileSummary.setText("");
        binding.criteriaSummary.setText("");
        binding.notesSummary.setText("");
        binding.consentSummary.setText("");
        binding.propertySummary.setText("");
        Intent intent = new Intent(this, WelcomeActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
    }

    private void confirmNewRequest() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.new_request_title)
                .setMessage(R.string.new_request_message)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.new_request_confirm, (dialog, which) -> startNewRequest())
                .show();
    }

    private void startNewRequest() {
        FormDraft draft = app().draft();
        draft.customerId = customerId;
        draft.requestId = -1L;
        draft.propertyId = -1L;
        draft.hasCategory = false;
        draft.category = "";
        draft.clearCriteriaFields();
        Intent intent = new Intent(this, CategoryActivity.class);
        intent.putExtra(IntentKeys.CUSTOMER_ID, customerId);
        intent.putExtra(IntentKeys.REQUEST_ID, -1L);
        intent.putExtra(IntentKeys.EDIT_MODE, false);
        startActivity(intent);
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
