package com.example.sunfieldapp.utils;

import android.content.Context;
import android.util.TypedValue;

import androidx.annotation.AttrRes;
import androidx.annotation.ColorInt;

public class ColorUtils {
    @ColorInt
    public static int getThemeColor(Context context, @AttrRes int attributeColor) {
        TypedValue value = new TypedValue();
        context.getTheme().resolveAttribute(attributeColor, value, true);
        return value.data;
    }
}
