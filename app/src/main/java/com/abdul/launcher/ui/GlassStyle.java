package com.abdul.launcher.ui;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.graphics.drawable.Drawable;

public class GlassStyle {

    public static Drawable create(int radiusDp) {
        GradientDrawable glass = new GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            new int[] {
                Color.argb(100, 220, 240, 255),
                Color.argb(55, 90, 145, 205),
                Color.argb(75, 10, 25, 55)
            }
        );

        glass.setCornerRadius(radiusDp);
        glass.setStroke(
            1,
            Color.argb(125, 225, 245, 255)
        );

        return glass;
    }

    public static void apply(View view, int radiusDp) {
        if (view == null) return;

        view.setBackground(create(radiusDp));
        view.setElevation(12f);
    }
}
