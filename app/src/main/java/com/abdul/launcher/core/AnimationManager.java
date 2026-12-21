package com.abdul.launcher.core;

import android.app.Activity;
import android.app.ActivityOptions;
import android.content.Intent;
import android.view.View;
import android.view.animation.DecelerateInterpolator;

public class AnimationManager {

    public static void launchApp(
            Activity activity,
            View source,
            Intent intent) {

        if (activity == null || intent == null) return;

        try {
            if (source != null) {
                ActivityOptions options =
                    ActivityOptions.makeScaleUpAnimation(
                        source,
                        0,
                        0,
                        source.getWidth(),
                        source.getHeight()
                    );

                activity.startActivity(
                    intent,
                    options.toBundle()
                );
            } else {
                activity.startActivity(intent);
            }
        } catch (Exception e) {
            activity.startActivity(intent);
        }
    }

    public static void animateHome(View view) {
        if (view == null) return;

        view.setAlpha(0f);
        view.setScaleX(0.96f);
        view.setScaleY(0.96f);

        view.animate()
            .alpha(1f)
            .scaleX(1f)
            .scaleY(1f)
            .setDuration(350)
            .setInterpolator(new DecelerateInterpolator())
            .start();
    }
}
