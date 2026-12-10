package com.urbannest.realestate.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.urbannest.realestate.R;
import com.urbannest.realestate.databinding.ItemPropertyBinding;
import com.urbannest.realestate.models.Property;
import com.urbannest.realestate.utils.Categories;
import com.urbannest.realestate.utils.FormatUtils;
import com.urbannest.realestate.utils.ImageResolver;

import java.util.ArrayList;
import java.util.List;

public class PropertyAdapter extends RecyclerView.Adapter<PropertyAdapter.Holder> {

    public interface OnPropertyClickListener {
        void onPropertySelected(Property property);
    }

    private final List<Property> properties = new ArrayList<>();
    private final OnPropertyClickListener listener;
    private long selectedId = -1L;

    public PropertyAdapter(OnPropertyClickListener listener) {
        this.listener = listener;
    }

    public void submit(List<Property> items, long selectedId) {
        properties.clear();
        if (items != null) {
            properties.addAll(items);
        }
        this.selectedId = selectedId;
        notifyDataSetChanged();
    }

    public void setSelectedId(long selectedId) {
        this.selectedId = selectedId;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemPropertyBinding binding = ItemPropertyBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new Holder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        holder.bind(properties.get(position), properties.get(position).getId() == selectedId);
    }

    @Override
    public int getItemCount() {
        return properties.size();
    }

    class Holder extends RecyclerView.ViewHolder {
        private final ItemPropertyBinding binding;

        Holder(ItemPropertyBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(Property property, boolean selected) {
            int image = ImageResolver.drawableId(binding.getRoot().getContext(), property.getImageResource());
            binding.propertyImage.setImageResource(image);
            binding.propertyImage.setContentDescription(binding.getRoot().getContext()
                    .getString(R.string.property_image_description, property.getPropertyName()));
            binding.propertyTitle.setText(property.getPropertyName());
            binding.propertyCategory.setText(property.getCategory());
            binding.propertyType.setText(property.getPropertyType());
            binding.propertySuburb.setText(property.getSuburb());
            binding.propertyPrice.setText(FormatUtils.price(property.getCategory(), property.getPrice()));
            if (Categories.isLand(property.getPropertyType()) || property.getBedrooms() <= 0) {
                binding.propertyBedrooms.setText(R.string.bedrooms_na);
            } else {
                binding.propertyBedrooms.setText(binding.getRoot().getContext()
                        .getString(R.string.bedrooms_value, property.getBedrooms()));
            }
            if (Categories.isLand(property.getPropertyType()) || property.getYearBuilt() <= 0) {
                binding.propertyYear.setText(R.string.year_na);
            } else {
                binding.propertyYear.setText(binding.getRoot().getContext()
                        .getString(R.string.year_value, property.getYearBuilt()));
            }
            binding.propertyArea.setText(binding.getRoot().getContext()
                    .getString(R.string.area_value, property.getArea()));
            binding.propertyDescription.setText(property.getDescription());
            binding.selectedLabel.setVisibility(selected ? View.VISIBLE : View.GONE);
            int stroke = selected ? R.color.teal : R.color.outline;
            binding.propertyCard.setStrokeColor(ContextCompat.getColor(binding.getRoot().getContext(), stroke));
            binding.propertyCard.setStrokeWidth(selected ? dp(3) : dp(1));
            binding.propertyCard.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onPropertySelected(property);
                }
            });
        }

        private int dp(int value) {
            return Math.round(value * binding.getRoot().getResources().getDisplayMetrics().density);
        }
    }
}
