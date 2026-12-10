package com.urbannest.realestate.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;

import androidx.core.content.ContextCompat;

import com.google.android.material.card.MaterialCardView;
import com.urbannest.realestate.R;
import com.urbannest.realestate.database.PropertyRepository;
import com.urbannest.realestate.database.RequestRepository;
import com.urbannest.realestate.databinding.ActivityCategoryBinding;
import com.urbannest.realestate.models.FormDraft;
import com.urbannest.realestate.models.Property;
import com.urbannest.realestate.models.PropertyRequest;
import com.urbannest.realestate.models.SearchCriteria;
import com.urbannest.realestate.utils.Categories;
import com.urbannest.realestate.utils.ConfirmationStore;
import com.urbannest.realestate.utils.IntentExtras;
import com.urbannest.realestate.utils.IntentKeys;
import com.urbannest.realestate.utils.PropertyMatcher;
import com.urbannest.realestate.utils.WorkflowRules;

/** Screen 3. Buy, Sell or Rent. Sell later shows comparable sale listings. */
public class CategoryActivity extends BaseActivity {

    private static final String STATE_CATEGORY = "state_category";

    private ActivityCategoryBinding binding;
    private RequestRepository requests;
    private PropertyRepository properties;
    private ConfirmationStore confirmations;
    private long customerId = -1L;
    private long requestId = -1L;
    private boolean editMode;
    private boolean captureDraft = true;
    private String selected = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCategoryBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        requests = new RequestRepository(this);
        properties = new PropertyRepository(this);
        confirmations = new ConfirmationStore(this);
        setupToolbar(binding.toolbar, R.string.step_category);
        bindProgress(binding.progressHeader, 3, R.string.step_category);
        readIntent();
        binding.cardBuy.setOnClickListener(v -> select(Categories.BUY));
        binding.cardSell.setOnClickListener(v -> select(Categories.SELL));
        binding.cardRent.setOnClickListener(v -> select(Categories.RENT));
        if (savedInstanceState != null) {
            selected = savedInstanceState.getString(STATE_CATEGORY, "");
        } else if (app().draft().hasCategory) {
            selected = app().draft().category;
        } else if (requestId > 0) {
            PropertyRequest request = requests.findById(requestId);
            if (request != null) {
                selected = request.getCategory();
            }
        }
        renderSelection();
        binding.navButtons.buttonBack.setOnClickListener(v -> finish());
        binding.navButtons.buttonNext.setText(editMode ? R.string.save : R.string.next);
        binding.navButtons.buttonNext.setOnClickListener(v -> onNext());
    }

    @Override
    protected void onResume() {
        super.onResume();
        binding.navButtons.buttonNext.setEnabled(true);
        captureDraft = true;
        if (requestId <= 0 && customerId > 0) {
            PropertyRequest latest = requests.latestForCustomer(customerId);
            if (latest != null && !editMode && requestId <= 0 && app().draft().requestId > 0) {
                requestId = app().draft().requestId;
            }
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (captureDraft) {
            FormDraft draft = app().draft();
            draft.customerId = customerId;
            draft.requestId = requestId;
            if (!selected.isEmpty()) {
                draft.hasCategory = true;
                draft.category = selected;
            }
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(STATE_CATEGORY, selected);
        outState.putLong(IntentKeys.CUSTOMER_ID, customerId);
        outState.putLong(IntentKeys.REQUEST_ID, requestId);
    }

    private void readIntent() {
        Bundle extras = getIntent().getExtras();
        customerId = IntentExtras.customerId(extras);
        if (customerId <= 0) {
            customerId = app().draft().customerId;
        }
        requestId = IntentExtras.requestId(extras);
        editMode = IntentExtras.editMode(extras);
        String fromIntent = IntentExtras.category(extras);
        if (Categories.isCategory(fromIntent)) {
            selected = fromIntent;
        }
    }

    private void select(String category) {
        selected = category;
        renderSelection();
    }

    private void renderSelection() {
        style(binding.cardBuy, binding.checkBuy, Categories.BUY.equals(selected));
        style(binding.cardSell, binding.checkSell, Categories.SELL.equals(selected));
        style(binding.cardRent, binding.checkRent, Categories.RENT.equals(selected));
    }

    private void style(MaterialCardView card, ImageView check, boolean chosen) {
        card.setStrokeWidth(dp(chosen ? 3 : 1));
        card.setStrokeColor(ContextCompat.getColor(this, chosen ? R.color.teal : R.color.outline));
        card.setCardBackgroundColor(ContextCompat.getColor(this, chosen ? R.color.teal_soft : R.color.white));
        check.setVisibility(chosen ? View.VISIBLE : View.INVISIBLE);
    }

    private void onNext() {
        binding.navButtons.buttonNext.setEnabled(false);
        if (!WorkflowRules.canLeaveCategory(selected)) {
            binding.navButtons.buttonNext.setEnabled(true);
            showMessage(binding.getRoot(), R.string.error_category);
            return;
        }
        if (requestId > 0) {
            PropertyRequest request = requests.findById(requestId);
            if (request != null && !selected.equals(request.getCategory())) {
                boolean pricingChanged = Categories.weeklyPricing(selected) != Categories.weeklyPricing(request.getCategory());
                SearchCriteria previous = request.toCriteria();
                request.setCategory(selected);
                if (pricingChanged) {
                    request.setMinPrice(0);
                    request.setMaxPrice(0);
                }
                Property property = request.getPropertyId() > 0 ? properties.findById(request.getPropertyId()) : null;
                if (property == null || !PropertyMatcher.matches(property, request.toCriteria())
                        || WorkflowRules.shouldClearProperty(previous, request.toCriteria(), property)) {
                    request.setPropertyId(-1L);
                    app().draft().propertyId = -1L;
                }
                try {
                    requests.save(request);
                    confirmations.clearIfMatches(request.getId());
                } catch (RuntimeException ex) {
                    binding.navButtons.buttonNext.setEnabled(true);
                    showMessage(binding.getRoot(), R.string.error_save);
                    return;
                }
            }
        }
        FormDraft draft = app().draft();
        draft.customerId = customerId;
        draft.requestId = requestId;
        draft.hasCategory = true;
        draft.category = selected;
        if (editMode) {
            finish();
            return;
        }
        Intent intent = new Intent(this, CriteriaActivity.class);
        intent.putExtra(IntentKeys.CUSTOMER_ID, customerId);
        intent.putExtra(IntentKeys.REQUEST_ID, requestId);
        intent.putExtra(IntentKeys.CATEGORY, selected);
        startActivity(intent);
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
