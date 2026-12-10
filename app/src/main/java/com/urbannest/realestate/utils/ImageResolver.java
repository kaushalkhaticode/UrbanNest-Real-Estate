package com.urbannest.realestate.utils;

import android.content.Context;

import com.urbannest.realestate.R;

public final class ImageResolver {

    private ImageResolver() {
    }

    public static int drawableId(Context context, String name) {
        if (name == null || name.isEmpty()) {
            return R.drawable.ic_home;
        }
        int id = context.getResources().getIdentifier(name, "drawable", context.getPackageName());
        return id == 0 ? R.drawable.ic_home : id;
    }
}
