package com.urbannest.realestate.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.RadioGroup;

import com.urbannest.realestate.R;
import com.urbannest.realestate.database.PropertyRepository;
import com.urbannest.realestate.database.RequestRepository;
import com.urbannest.realestate.databinding.ActivityCriteriaBinding;
import com.urbannest.realestate.models.FormDraft;
import com.urbannest.realestate.models.Property;
import com.urbannest.realestate.models.PropertyRequest;
import com.urbannest.realestate.models.SearchCriteria;
import com.urbannest.realestate.utils.Categories;
import com.urbannest.realestate.utils.ConfirmationStore;
import com.urbannest.realestate.utils.DateSources;
import com.urbannest.realestate.utils.IntentExtras;
import com.urbannest.realestate.utils.IntentKeys;
import com.urbannest.realestate.utils.PropertyMatcher;
import com.urbannest.realestate.utils.Validators;

/** Screen 4. Collects property filters and stores them on the property request. */
public class CriteriaActivity extends BaseActivity {

    private ActivityCriteriaBinding binding;
    private RequestRepository requests;
    private PropertyRepository properties;
    private ConfirmationStore confirmations;
    private long customerId = -1L;
    private long requestId = -1L;
    private boolean editMode;
    private boolean captureDraft = true;
    private String category = Categories.BUY;
    private boolean applyingRules;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCriteriaBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        requests = new RequestRepository(this);
        properties = new PropertyRepository(this);
        confirmations = new ConfirmationStore(this);
        setupToolbar(binding.toolbar, R.string.step_criteria);
        bindProgress(binding.progressHeader, 4, R.string.step_criteria);
        readIntent();
        applyPriceMode();
        if (savedInstanceState == null) {
            populate();
        }
        binding.typeGroup.setOnCheckedChangeListener((group, checkedId) -> applyTypeRules());
        applyTypeRules();
        binding.navButtons.buttonBack.setOnClickListener(v -> finish());
        binding.navButtons.buttonNext.setText(editMode ? R.string.save : R.string.next);
        binding.navButtons.buttonNext.setOnClickListener(v -> onNext());
    }

    @Override
    protected void onResume() {
        super.onResume();
        binding.navButtons.buttonNext.setEnabled(true);
        captureDraft = true;
        applyPriceMode();
        applyTypeRules();
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (captureDraft) {
            writeDraft();
        }
    }

    /** Category, ids and the current filters travel by explicit Intent extras. */
    private void readIntent() {
        Bundle extras = getIntent().getExtras();
        customerId = IntentExtras.customerId(extras);
        if (customerId <= 0) {
            customerId = app().draft().customerId;
        }
        requestId = IntentExtras.requestId(extras);
        if (requestId <= 0) {
            requestId = app().draft().requestId;
        }
        editMode = IntentExtras.editMode(extras);
        String extraCategory = IntentExtras.category(extras);
        if (Categories.isCategory(extraCategory)) {
            category = extraCategory;
        } else if (Categories.isCategory(app().draft().category)) {
            category = app().draft().category;
        }
    }

    private void populate() {
        FormDraft draft = app().draft();
        if (!editMode && draft.hasCriteria && (draft.category.isEmpty() || draft.category.equals(category))) {
            fill(draft.propertyType, draft.suburb, draft.minPrice, draft.maxPrice,
                    draft.bedrooms, draft.yearBuilt, draft.area, draft.notes);
            return;
        }
        if (requestId > 0) {
            PropertyRequest request = requests.findById(requestId);
            if (request != null && category.equals(request.getCategory()) && request.getMaxPrice() > 0) {
                String beds = request.getBedrooms() == null ? "Any" : Integer.toString(request.getBedrooms());
                String year = request.getYearBuilt() == null ? "" : Integer.toString(request.getYearBuilt());
                String area = request.getArea() == null ? "" : Integer.toString(request.getArea());
                fill(request.getPropertyType(), request.getSuburb(),
                        Integer.toString(request.getMinPrice()), Integer.toString(request.getMaxPrice()),
                        beds, year, area, request.getNotes());
            }
        }
    }

    private void fill(String type, String suburb, String min, String max, String bedrooms,
                      String year, String area, String notes) {
        checkType(type);
        binding.suburbInput.setText(suburb);
        binding.minPriceInput.setText(min);
        binding.maxPriceInput.setText(max);
        checkBedrooms(bedrooms);
        binding.yearInput.setText(year);
        binding.areaInput.setText(area);
        binding.notesInput.setText(notes);
    }

    private void applyPriceMode() {
        if (Categories.RENT.equals(category)) {
            binding.priceModeText.setText(R.string.price_mode_rent);
            binding.minPriceLayout.setHint(R.string.min_price_rent);
            binding.maxPriceLayout.setHint(R.string.max_price_rent);
        } else if (Categories.SELL.equals(category)) {
            binding.priceModeText.setText(R.string.price_mode_sell);
            binding.minPriceLayout.setHint(R.string.min_price_sale);
            binding.maxPriceLayout.setHint(R.string.max_price_sale);
        } else {
            binding.priceModeText.setText(R.string.price_mode_sale);
            binding.minPriceLayout.setHint(R.string.min_price_sale);
            binding.maxPriceLayout.setHint(R.string.max_price_sale);
        }
    }

    private void applyTypeRules() {
        if (applyingRules) {
            return;
        }
        applyingRules = true;
        boolean land = Categories.isLand(currentType());
        binding.landNote.setVisibility(land ? View.VISIBLE : View.GONE);
        for (int i = 0; i < binding.bedroomGroup.getChildCount(); i++) {
            binding.bedroomGroup.getChildAt(i).setEnabled(!land);
        }
        binding.yearInput.setEnabled(!land);
        binding.yearLayout.setEnabled(!land);
        if (land) {
            binding.bedroomGroup.clearCheck();
            binding.yearInput.setText("");
            binding.yearLayout.setError(null);
        } else if (binding.bedroomGroup.getCheckedRadioButtonId() == RadioGroup.NO_ID) {
            binding.bedroomGroup.check(R.id.bedAny);
        }
        applyingRules = false;
    }

    private void onNext() {
        binding.navButtons.buttonNext.setEnabled(false);
        clearErrors();
        String type = currentType();
        String suburb = text(binding.suburbInput.getText());
        String minRaw = text(binding.minPriceInput.getText());
        String maxRaw = text(binding.maxPriceInput.getText());
        String yearRaw = text(binding.yearInput.getText());
        String areaRaw = text(binding.areaInput.getText());
        String notes = text(binding.notesInput.getText());
        boolean land = Categories.isLand(type);
        boolean valid = true;
        if (!Categories.isPropertyType(type)) {
            showMessage(binding.getRoot(), R.string.error_type);
            valid = false;
        }
        if (!Validators.isSuburb(suburb)) {
            binding.suburbLayout.setError(getString(R.string.error_suburb));
            valid = false;
        }
        Integer min = Validators.parsePrice(minRaw);
        Integer max = Validators.parsePrice(maxRaw);
        if (min == null) {
            binding.minPriceLayout.setError(getString(R.string.error_min_price));
            valid = false;
        }
        if (max == null) {
            binding.maxPriceLayout.setError(getString(R.string.error_max_price));
            valid = false;
        }
        if (min != null && max != null && !Validators.isPriceRangeValid(min, max)) {
            binding.maxPriceLayout.setError(getString(R.string.error_price_range));
            valid = false;
        }
        Integer year = null;
        if (!land) {
            if (!Validators.isOptionalIntValid(yearRaw, 1800, DateSources.today().getYear())) {
                binding.yearLayout.setError(getString(R.string.error_year));
                valid = false;
            } else {
                year = Validators.parseOptionalInt(yearRaw, 1800, DateSources.today().getYear());
            }
        }
        if (!Validators.isOptionalIntValid(areaRaw, 1, 1_000_000)) {
            binding.areaLayout.setError(getString(R.string.error_area));
            valid = false;
        }
        if (!Validators.isNotesValid(notes)) {
            binding.notesLayout.setError(getString(R.string.error_notes));
            valid = false;
        }
        if (!valid || min == null || max == null) {
            binding.navButtons.buttonNext.setEnabled(true);
            return;
        }
        Integer area = Validators.parseOptionalInt(areaRaw, 1, 1_000_000);
        Integer bedrooms = land ? null : bedroomNumber();

        PropertyRequest request = requestId > 0 ? requests.findById(requestId) : null;
        boolean clearedProperty = false;
        if (request == null) {
            request = new PropertyRequest();
            request.setCreatedAt(DateSources.nowTimestamp());
        }
        long previousPropertyId = request.getPropertyId();
        request.setCustomerId(customerId);
        request.setCategory(category);
        request.setPropertyType(type);
        request.setSuburb(suburb.trim());
        request.setMinPrice(min);
        request.setMaxPrice(max);
        request.setBedrooms(bedrooms);
        request.setYearBuilt(year);
        request.setArea(area);
        request.setNotes(notes.trim());
        Property selected = previousPropertyId > 0 ? properties.findById(previousPropertyId) : null;
        if (selected != null && !PropertyMatcher.matches(selected, request.toCriteria())) {
            request.setPropertyId(-1L);
            clearedProperty = true;
        }
        try {
            requestId = requests.save(request);
            confirmations.clearIfMatches(requestId);
        } catch (RuntimeException ex) {
            binding.navButtons.buttonNext.setEnabled(true);
            showMessage(binding.getRoot(), R.string.error_save);
            return;
        }
        if (clearedProperty) {
            showMessage(binding.getRoot(), R.string.property_changed);
        }
        FormDraft draft = app().draft();
        draft.customerId = customerId;
        draft.requestId = requestId;
        draft.category = category;
        draft.hasCategory = true;
        if (clearedProperty) {
            draft.propertyId = -1L;
        }
        captureDraft = false;
        draft.clearCriteriaFields();

        SearchCriteria criteria = request.toCriteria();
        if (editMode) {
            finish();
            return;
        }
        Intent intent = new Intent(this, ListingsActivity.class);
        intent.putExtra(IntentKeys.CUSTOMER_ID, customerId);
        intent.putExtra(IntentKeys.REQUEST_ID, requestId);
        intent.putExtra(IntentKeys.PROPERTY_ID, request.getPropertyId());
        IntentExtras.putCriteria(intent, criteria);
        startActivity(intent);
    }

    private void writeDraft() {
        FormDraft draft = app().draft();
        draft.hasCriteria = true;
        draft.customerId = customerId;
        draft.requestId = requestId;
        draft.category = category;
        draft.propertyType = currentType();
        draft.suburb = text(binding.suburbInput.getText());
        draft.minPrice = text(binding.minPriceInput.getText());
        draft.maxPrice = text(binding.maxPriceInput.getText());
        draft.bedrooms = bedroomValue();
        draft.yearBuilt = text(binding.yearInput.getText());
        draft.area = text(binding.areaInput.getText());
        draft.notes = text(binding.notesInput.getText());
    }

    private String currentType() {
        int id = binding.typeGroup.getCheckedRadioButtonId();
        if (id == R.id.typeHouse) {
            return Categories.HOUSE;
        }
        if (id == R.id.typeUnit) {
            return Categories.UNIT;
        }
        if (id == R.id.typeLand) {
            return Categories.LAND;
        }
        return "";
    }

    private void checkType(String type) {
        if (Categories.HOUSE.equals(type)) {
            binding.typeGroup.check(R.id.typeHouse);
        } else if (Categories.UNIT.equals(type)) {
            binding.typeGroup.check(R.id.typeUnit);
        } else if (Categories.LAND.equals(type)) {
            binding.typeGroup.check(R.id.typeLand);
        }
    }

    private String bedroomValue() {
        int id = binding.bedroomGroup.getCheckedRadioButtonId();
        if (id == R.id.bed1) {
            return "1";
        }
        if (id == R.id.bed2) {
            return "2";
        }
        if (id == R.id.bed3) {
            return "3";
        }
        return "Any";
    }

    private Integer bedroomNumber() {
        String value = bedroomValue();
        if ("1".equals(value) || "2".equals(value) || "3".equals(value)) {
            return Integer.parseInt(value);
        }
        return null;
    }

    private void checkBedrooms(String value) {
        if ("1".equals(value)) {
            binding.bedroomGroup.check(R.id.bed1);
        } else if ("2".equals(value)) {
            binding.bedroomGroup.check(R.id.bed2);
        } else if ("3".equals(value)) {
            binding.bedroomGroup.check(R.id.bed3);
        } else if (!Categories.isLand(currentType())) {
            binding.bedroomGroup.check(R.id.bedAny);
        }
    }

    private void clearErrors() {
        binding.suburbLayout.setError(null);
        binding.minPriceLayout.setError(null);
        binding.maxPriceLayout.setError(null);
        binding.yearLayout.setError(null);
        binding.areaLayout.setError(null);
        binding.notesLayout.setError(null);
    }

    private static String text(CharSequence value) {
        return value == null ? "" : value.toString().trim();
    }
}
