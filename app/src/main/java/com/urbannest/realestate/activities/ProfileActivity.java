package com.urbannest.realestate.activities;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;

import com.urbannest.realestate.R;
import com.urbannest.realestate.database.CustomerRepository;
import com.urbannest.realestate.databinding.ActivityProfileBinding;
import com.urbannest.realestate.models.ConsentRecord;
import com.urbannest.realestate.models.Customer;
import com.urbannest.realestate.models.FormDraft;
import com.urbannest.realestate.utils.AgeCalculator;
import com.urbannest.realestate.utils.Categories;
import com.urbannest.realestate.utils.DateSources;
import com.urbannest.realestate.utils.FormatUtils;
import com.urbannest.realestate.utils.IntentExtras;
import com.urbannest.realestate.utils.IntentKeys;
import com.urbannest.realestate.utils.PrivacyPolicy;
import com.urbannest.realestate.utils.Validators;

import java.time.LocalDate;

/** Screen 2. Registers the customer and keeps sensitive values out of later intents. */
public class ProfileActivity extends BaseActivity {

    private static final String STATE_CUSTOMER = "state_customer";
    private static final String STATE_REQUEST = "state_request";
    private static final String STATE_DOB = "state_dob";
    private static final String STATE_REG = "state_reg";
    private static final String STATE_EDIT = "state_edit";
    private static final String STATE_ACK = "state_ack";
    private static final String STATE_MARKETING = "state_marketing";
    private static final String STATE_RESEARCH = "state_research";
    private static final String STATE_CONSENT_TIME = "state_consent_time";
    private static final String STATE_POLICY = "state_policy";

    private ActivityProfileBinding binding;
    private CustomerRepository customers;
    private long customerId = -1L;
    private long requestId = -1L;
    private boolean editMode;
    private boolean captureDraft = true;
    private boolean privacyAck;
    private boolean marketing;
    private boolean research;
    private String consentTimestamp = "";
    private String policyVersion = PrivacyPolicy.VERSION;
    private LocalDate dateOfBirth;
    private String registrationDate = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityProfileBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        customers = new CustomerRepository(this, app().cipher());
        setupToolbar(binding.toolbar, R.string.step_profile);
        bindProgress(binding.progressHeader, 2, R.string.step_profile);
        setupStateDropdown();
        binding.dobInput.setOnClickListener(v -> showDatePicker());
        binding.dobLayout.setOnClickListener(v -> showDatePicker());
        readIntent();
        if (savedInstanceState != null) {
            restoreState(savedInstanceState);
        } else {
            populate();
        }
        showRegistrationDate();
        binding.navButtons.buttonBack.setOnClickListener(v -> finish());
        binding.navButtons.buttonNext.setOnClickListener(v -> onNext());
        binding.navButtons.buttonNext.setText(editMode ? R.string.save : R.string.next);
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        readIntent();
    }

    @Override
    protected void onResume() {
        super.onResume();
        binding.navButtons.buttonNext.setEnabled(true);
        captureDraft = true;
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (captureDraft) {
            writeDraft();
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putLong(STATE_CUSTOMER, customerId);
        outState.putLong(STATE_REQUEST, requestId);
        outState.putBoolean(STATE_EDIT, editMode);
        outState.putString(STATE_DOB, dateOfBirth == null ? "" : dateOfBirth.toString());
        outState.putString(STATE_REG, registrationDate);
        outState.putBoolean(STATE_ACK, privacyAck);
        outState.putBoolean(STATE_MARKETING, marketing);
        outState.putBoolean(STATE_RESEARCH, research);
        outState.putString(STATE_CONSENT_TIME, consentTimestamp);
        outState.putString(STATE_POLICY, policyVersion);
    }

    /** Intent extras carry ids and consent flags, not the profile itself. */
    private void readIntent() {
        Bundle extras = getIntent().getExtras();
        long extraCustomer = IntentExtras.customerId(extras);
        if (extraCustomer > 0) {
            customerId = extraCustomer;
        } else if (customerId <= 0) {
            customerId = app().draft().customerId;
        }
        long extraRequest = IntentExtras.requestId(extras);
        if (extraRequest > 0) {
            requestId = extraRequest;
        }
        editMode = IntentExtras.editMode(extras);
        if (extras != null && extras.containsKey(IntentKeys.PRIVACY_ACK)) {
            privacyAck = extras.getBoolean(IntentKeys.PRIVACY_ACK);
            marketing = extras.getBoolean(IntentKeys.MARKETING);
            research = extras.getBoolean(IntentKeys.RESEARCH);
            consentTimestamp = extras.getString(IntentKeys.CONSENT_TIMESTAMP, "");
            policyVersion = extras.getString(IntentKeys.POLICY_VERSION, PrivacyPolicy.VERSION);
        } else if (app().draft().hasConsent) {
            privacyAck = app().draft().privacyAcknowledged;
            marketing = app().draft().marketingConsent;
            research = app().draft().researchConsent;
            consentTimestamp = app().draft().consentTimestamp;
        }
    }

    private void setupStateDropdown() {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_list_item_1, Categories.STATES);
        binding.stateInput.setAdapter(adapter);
        binding.stateInput.setKeyListener(null);
        binding.stateInput.setOnClickListener(v -> binding.stateInput.showDropDown());
        binding.stateInput.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) {
                binding.stateInput.showDropDown();
            }
        });
    }

    private void populate() {
        FormDraft draft = app().draft();
        if (draft.hasProfile) {
            binding.nameInput.setText(draft.fullName);
            binding.phoneInput.setText(draft.phone);
            binding.addressInput.setText(draft.address);
            binding.emailInput.setText(draft.email);
            binding.licenceInput.setText(draft.licenceNumber);
            binding.stateInput.setText(draft.registrationState, false);
            registrationDate = draft.registrationDate;
            if (!draft.dateOfBirth.isEmpty()) {
                applyDateOfBirth(LocalDate.parse(draft.dateOfBirth));
            }
            return;
        }
        if (customerId > 0) {
            Customer customer = customers.findById(customerId);
            if (customer != null) {
                fillCustomer(customer);
                return;
            }
        }
        registrationDate = DateSources.todayIso();
    }

    private void fillCustomer(Customer customer) {
        binding.nameInput.setText(customer.getFullName());
        binding.phoneInput.setText(customer.getPhone());
        binding.addressInput.setText(customer.getAddress());
        binding.emailInput.setText(customer.getEmail());
        binding.licenceInput.setText(customer.getLicenceNumber());
        binding.stateInput.setText(customer.getRegistrationState(), false);
        registrationDate = customer.getRegistrationDate();
        if (customer.getDateOfBirth() != null && !customer.getDateOfBirth().isEmpty()) {
            applyDateOfBirth(LocalDate.parse(customer.getDateOfBirth()));
        }
    }

    private void restoreState(Bundle state) {
        customerId = state.getLong(STATE_CUSTOMER, customerId);
        requestId = state.getLong(STATE_REQUEST, requestId);
        editMode = state.getBoolean(STATE_EDIT, editMode);
        registrationDate = state.getString(STATE_REG, registrationDate);
        privacyAck = state.getBoolean(STATE_ACK, privacyAck);
        marketing = state.getBoolean(STATE_MARKETING, marketing);
        research = state.getBoolean(STATE_RESEARCH, research);
        consentTimestamp = state.getString(STATE_CONSENT_TIME, consentTimestamp);
        policyVersion = state.getString(STATE_POLICY, policyVersion);
        String iso = state.getString(STATE_DOB, "");
        if (!iso.isEmpty()) {
            dateOfBirth = LocalDate.parse(iso);
            binding.ageValue.setText(getString(R.string.age_label,
                    AgeCalculator.ageYears(dateOfBirth, DateSources.today())));
        }
    }

    private void showDatePicker() {
        LocalDate initial = dateOfBirth != null ? dateOfBirth : DateSources.today().minusYears(30);
        DatePickerDialog dialog = new DatePickerDialog(this, (view, year, month, day) -> {
            LocalDate picked = LocalDate.of(year, month + 1, day);
            if (!Validators.isNotFuture(picked, DateSources.today())) {
                binding.dobLayout.setError(getString(R.string.error_future_dob));
                return;
            }
            applyDateOfBirth(picked);
        }, initial.getYear(), initial.getMonthValue() - 1, initial.getDayOfMonth());
        dialog.getDatePicker().setMaxDate(System.currentTimeMillis());
        dialog.show();
    }

    void applyDateOfBirth(LocalDate picked) {
        dateOfBirth = picked;
        binding.dobInput.setText(FormatUtils.displayDate(picked));
        binding.ageValue.setText(getString(R.string.age_label, AgeCalculator.ageYears(picked, DateSources.today())));
        binding.dobLayout.setError(null);
    }

    private void showRegistrationDate() {
        if (registrationDate == null || registrationDate.isEmpty()) {
            registrationDate = DateSources.todayIso();
        }
        binding.registrationValue.setText(getString(R.string.registration_date_label,
                FormatUtils.displayDate(registrationDate)));
    }

    private void onNext() {
        binding.navButtons.buttonNext.setEnabled(false);
        clearErrors();
        String name = text(binding.nameInput.getText());
        String phone = text(binding.phoneInput.getText());
        String address = text(binding.addressInput.getText());
        String email = text(binding.emailInput.getText());
        String licence = text(binding.licenceInput.getText());
        String state = text(binding.stateInput.getText());
        boolean valid = true;
        if (!Validators.isFullName(name)) {
            binding.nameLayout.setError(getString(R.string.error_name));
            valid = false;
        }
        if (!Validators.isAustralianPhone(phone)) {
            binding.phoneLayout.setError(getString(R.string.error_phone));
            valid = false;
        }
        if (!Validators.isAddress(address)) {
            binding.addressLayout.setError(getString(R.string.error_address));
            valid = false;
        }
        if (!Validators.isEmail(email)) {
            binding.emailLayout.setError(getString(R.string.error_email));
            valid = false;
        }
        if (!Validators.isLicenceNumber(licence)) {
            binding.licenceLayout.setError(getString(R.string.error_licence));
            valid = false;
        }
        if (!Validators.isState(state)) {
            binding.stateLayout.setError(getString(R.string.error_state));
            valid = false;
        }
        if (dateOfBirth == null) {
            binding.dobLayout.setError(getString(R.string.error_dob));
            valid = false;
        } else if (!Validators.isNotFuture(dateOfBirth, DateSources.today())) {
            binding.dobLayout.setError(getString(R.string.error_future_dob));
            valid = false;
        }
        if (!valid) {
            binding.navButtons.buttonNext.setEnabled(true);
            return;
        }
        if (registrationDate == null || registrationDate.isEmpty()) {
            registrationDate = DateSources.todayIso();
        }

        Customer customer = new Customer();
        customer.setId(customerId);
        customer.setFullName(name.trim());
        customer.setPhone(phone.trim());
        customer.setAddress(address.trim());
        customer.setEmail(email.trim());
        customer.setLicenceNumber(licence.trim());
        customer.setRegistrationState(state.trim());
        customer.setDateOfBirth(dateOfBirth.toString());
        customer.setRegistrationDate(registrationDate);

        try {
            Customer existing = customers.findByEmail(email.trim());
            if (existing != null && customerId > 0 && existing.getId() != customerId) {
                binding.emailLayout.setError(getString(R.string.error_duplicate_email));
                binding.navButtons.buttonNext.setEnabled(true);
                return;
            }
            if (existing != null && customerId <= 0) {
                customer.setId(existing.getId());
                customer.setRegistrationDate(existing.getRegistrationDate());
                showMessage(binding.getRoot(), R.string.error_duplicate_email);
            }
            if (editMode) {
                customers.updateCustomer(customer);
                customerId = customer.getId();
            } else {
                if (!privacyAck) {
                    showMessage(binding.getRoot(), R.string.privacy_required);
                    binding.navButtons.buttonNext.setEnabled(true);
                    return;
                }
                ConsentRecord consent = new ConsentRecord();
                consent.setPrivacyAcknowledged(true);
                consent.setMarketingConsent(marketing);
                consent.setResearchConsent(research);
                consent.setTimestamp(consentTimestamp == null || consentTimestamp.isEmpty()
                        ? DateSources.nowTimestamp() : consentTimestamp);
                consent.setPolicyVersion(policyVersion == null || policyVersion.isEmpty()
                        ? PrivacyPolicy.VERSION : policyVersion);
                customerId = customers.saveWithConsent(customer, consent);
            }
        } catch (RuntimeException ex) {
            binding.navButtons.buttonNext.setEnabled(true);
            showMessage(binding.getRoot(), R.string.error_save);
            return;
        }

        FormDraft draft = app().draft();
        draft.customerId = customerId;
        draft.requestId = requestId;
        captureDraft = false;
        draft.clearProfileFields();

        if (editMode) {
            finish();
            return;
        }
        Intent intent = new Intent(this, CategoryActivity.class);
        intent.putExtra(IntentKeys.CUSTOMER_ID, customerId);
        intent.putExtra(IntentKeys.REQUEST_ID, requestId);
        startActivity(intent);
    }

    private void writeDraft() {
        FormDraft draft = app().draft();
        draft.hasProfile = true;
        draft.customerId = customerId;
        draft.requestId = requestId;
        draft.fullName = text(binding.nameInput.getText());
        draft.phone = text(binding.phoneInput.getText());
        draft.address = text(binding.addressInput.getText());
        draft.email = text(binding.emailInput.getText());
        draft.licenceNumber = text(binding.licenceInput.getText());
        draft.registrationState = text(binding.stateInput.getText());
        draft.dateOfBirth = dateOfBirth == null ? "" : dateOfBirth.toString();
        draft.registrationDate = registrationDate == null ? "" : registrationDate;
        draft.hasConsent = true;
        draft.privacyAcknowledged = privacyAck;
        draft.marketingConsent = marketing;
        draft.researchConsent = research;
        draft.consentTimestamp = consentTimestamp == null ? "" : consentTimestamp;
    }

    private void clearErrors() {
        binding.nameLayout.setError(null);
        binding.phoneLayout.setError(null);
        binding.addressLayout.setError(null);
        binding.emailLayout.setError(null);
        binding.licenceLayout.setError(null);
        binding.stateLayout.setError(null);
        binding.dobLayout.setError(null);
    }

    private static String text(CharSequence value) {
        return value == null ? "" : value.toString().trim();
    }
}
