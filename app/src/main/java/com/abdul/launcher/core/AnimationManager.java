package com.abdul.launcher.core;

import android.app.Activity;
import android.app.ActivityOptions;
import android.content.Intent;
import android.view.View;

import com.abdul.launcher.R;

public class AnimationManager {

    public static void launchApp(
            Activity activity,
            View source,
            Intent intent) {

        if (activity == null || intent == null) return;

        try {
            ActivityOptions options =
                ActivityOptions.makeCustomAnimation(
                    activity,
                    R.anim.launcher_app_enter,
                    R.anim.launcher_home_exit
                );

            activity.startActivity(
                intent,
                options.toBundle()
            );

        } catch (Exception e) {
            try {
                activity.startActivity(intent);
            } catch (Exception ignored) {
                // Keep launcher stable.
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
            .setDuration(420L)
            .start();
    }
}
