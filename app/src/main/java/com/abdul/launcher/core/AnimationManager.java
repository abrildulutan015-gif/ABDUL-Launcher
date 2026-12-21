package com.abdul.launcher.core;

import android.app.Activity;
import android.app.ActivityOptions;
import android.content.Intent;
import android.view.View;
import android.view.animation.DecelerateInterpolator;

public class AnimationManager {

    private static final long OPEN_DURATION = 420L;

    public static void launchApp(
            Activity activity,
            View source,
            Intent intent) {

        if (activity == null || intent == null) return;

        try {
            if (source != null
                    && source.getWidth() > 0
                    && source.getHeight() > 0) {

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
            try {
                activity.startActivity(intent);
            } catch (Exception ignored) {
                // Keep launcher stable if app cannot be opened.
            }
        }
    }

    public static void animateHome(View view) {
        if (view == null) return;

        view.animate().cancel();

        view.setAlpha(0f);
        view.setScaleX(0.94f);
        view.setScaleY(0.94f);

        view.animate()
            .alpha(1f)
            .scaleX(1f)
            .scaleY(1f)
            .setDuration(OPEN_DURATION)
            .setInterpolator(new DecelerateInterpolator(2f))
            .start();
    }
}
