package com.vantiv.sampleapp;

import android.view.View;

import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat.Type;

public class InsetHelper {

    public static void applySystemBarInsets(View rootView) {
        ViewCompat.setOnApplyWindowInsetsListener(rootView, (v, insets) -> {
            int top = 0;

            Insets systemBars = insets.getInsets(Type.systemBars());
            top = systemBars.top;

            v.setPadding(0, top, 0, 0);
            return insets;
        });
    }

    public static void applyBottomInsetOnly(View scrollableView) {
        ViewCompat.setOnApplyWindowInsetsListener(scrollableView, (v, insets) -> {
            int bottom = 0;

            Insets systemBars = insets.getInsets(Type.systemBars());
            bottom = systemBars.bottom;
            v.setPadding(
                    0,
                    0,
                    0,
                    bottom
            );

            return insets;
        });
    }
}
