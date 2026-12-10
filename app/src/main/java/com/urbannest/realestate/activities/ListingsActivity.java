package com.urbannest.realestate.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.recyclerview.widget.LinearLayoutManager;

import com.urbannest.realestate.R;
import com.urbannest.realestate.adapters.PropertyAdapter;
import com.urbannest.realestate.database.PropertyRepository;
import com.urbannest.realestate.database.RequestRepository;
import com.urbannest.realestate.databinding.ActivityListingsBinding;
import com.urbannest.realestate.models.FormDraft;
import com.urbannest.realestate.models.Property;
import com.urbannest.realestate.models.PropertyRequest;
import com.urbannest.realestate.models.SearchCriteria;
import com.urbannest.realestate.utils.Categories;
import com.urbannest.realestate.utils.IntentExtras;
import com.urbannest.realestate.utils.IntentKeys;
import com.urbannest.realestate.utils.WorkflowRules;

import java.util.Collections;
import java.util.List;

/** Screen 5. Shows SQLite listings that match the selected category and criteria. */
public class ListingsActivity extends BaseActivity {

    private static final String STATE_PROPERTY = "state_property";

    private ActivityListingsBinding binding;
    private PropertyRepository properties;
    private RequestRepository requests;
    private PropertyAdapter adapter;
    private SearchCriteria criteria;
    private long customerId = -1L;
    private long requestId = -1L;
    private long selectedPropertyId = -1L;
    private boolean editMode;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityListingsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        properties = new PropertyRepository(this);
        requests = new RequestRepository(this);
        setupToolbar(binding.toolbar, R.string.step_listings);
        bindProgress(binding.progressHeader, 5, R.string.step_listings);
        readIntent();
        if (savedInstanceState != null) {
            selectedPropertyId = savedInstanceState.getLong(STATE_PROPERTY, selectedPropertyId);
        }
        adapter = new PropertyAdapter(property -> {
            selectedPropertyId = property.getId();
            adapter.setSelectedId(selectedPropertyId);
        });
        binding.recycler.setLayoutManager(new LinearLayoutManager(this));
        binding.recycler.setAdapter(adapter);
        binding.modifyFilters.setOnClickListener(v -> finish());
        binding.navButtons.buttonBack.setOnClickListener(v -> finish());
        binding.navButtons.buttonNext.setText(editMode ? R.string.save : R.string.next);
        binding.navButtons.buttonNext.setOnClickListener(v -> onNext());
        binding.sellBanner.setVisibility(Categories.SELL.equals(criteria == null ? "" : criteria.getCategory())
                ? View.VISIBLE : View.GONE);
        loadListings();
    }

    @Override
    protected void onResume() {
        super.onResume();
        binding.navButtons.buttonNext.setEnabled(true);
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putLong(STATE_PROPERTY, selectedPropertyId);
        outState.putLong(IntentKeys.CUSTOMER_ID, customerId);
        outState.putLong(IntentKeys.REQUEST_ID, requestId);
    }

    private void readIntent() {
        // Filters and ids are read from the explicit Intent. Personal profile fields are not present.
        Bundle extras = getIntent().getExtras();
        customerId = IntentExtras.customerId(extras);
        requestId = IntentExtras.requestId(extras);
        editMode = IntentExtras.editMode(extras);
        selectedPropertyId = IntentExtras.propertyId(extras);
        criteria = IntentExtras.criteria(extras);
        if (customerId <= 0) {
            customerId = app().draft().customerId;
        }
        if (requestId <= 0) {
            requestId = app().draft().requestId;
        }
        if (criteria == null && requestId > 0) {
            PropertyRequest request = requests.findById(requestId);
            if (request != null) {
                criteria = request.toCriteria();
                if (selectedPropertyId <= 0) {
                    selectedPropertyId = request.getPropertyId();
                }
            }
        }
    }

    private void loadListings() {
        if (criteria == null) {
            showMessage(binding.getRoot(), R.string.error_load);
            showResults(Collections.emptyList());
            return;
        }
        try {
            List<Property> items = properties.search(criteria);
            boolean found = false;
            for (Property item : items) {
                if (item.getId() == selectedPropertyId) {
                    found = true;
                    break;
                }
            }
            if (!found) {
                selectedPropertyId = -1L;
            }
            showResults(items);
        } catch (RuntimeException ex) {
            showMessage(binding.getRoot(), R.string.error_load);
            showResults(Collections.emptyList());
        }
    }

    private void showResults(List<Property> items) {
        int count = items.size();
        binding.resultsCount.setText(count == 1
                ? getString(R.string.results_count_one)
                : getString(R.string.results_count, count));
        boolean empty = items.isEmpty();
        binding.emptyGroup.setVisibility(empty ? View.VISIBLE : View.GONE);
        binding.recycler.setVisibility(empty ? View.GONE : View.VISIBLE);
        adapter.submit(items, selectedPropertyId);
    }

    private void onNext() {
        binding.navButtons.buttonNext.setEnabled(false);
        if (!WorkflowRules.canLeaveListings(selectedPropertyId)) {
            binding.navButtons.buttonNext.setEnabled(true);
            showMessage(binding.getRoot(), R.string.error_property);
            return;
        }
        try {
            PropertyRequest request = requests.findById(requestId);
            if (request == null) {
                binding.navButtons.buttonNext.setEnabled(true);
                showMessage(binding.getRoot(), R.string.error_save);
                return;
            }
            request.setPropertyId(selectedPropertyId);
            requests.save(request);
        } catch (RuntimeException ex) {
            binding.navButtons.buttonNext.setEnabled(true);
            showMessage(binding.getRoot(), R.string.error_save);
            return;
        }
        FormDraft draft = app().draft();
        draft.customerId = customerId;
        draft.requestId = requestId;
        draft.propertyId = selectedPropertyId;
        if (editMode) {
            finish();
            return;
        }
        Intent intent = new Intent(this, SummaryActivity.class);
        intent.putExtra(IntentKeys.CUSTOMER_ID, customerId);
        intent.putExtra(IntentKeys.REQUEST_ID, requestId);
        intent.putExtra(IntentKeys.PROPERTY_ID, selectedPropertyId);
        if (criteria != null) {
            IntentExtras.putCriteria(intent, criteria);
        }
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(intent);
    }
}
