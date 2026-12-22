package com.abdul.launcher;

import android.app.Activity;
import android.app.role.RoleManager;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;

import com.abdul.launcher.ui.HomeScreenView;
import com.abdul.launcher.ui.WelcomeScreen;

public class MainActivity extends Activity {

    private HomeScreenView homeScreen;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        updateSystemBars();
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (isDefaultHome()) {
            showHomeScreen();
        } else {
            showWelcomeScreen();
        }
    }

    private boolean isDefaultHome() {
        if (Build.VERSION.SDK_INT >= 29) {
            RoleManager roleManager =
                getSystemService(RoleManager.class);

            return roleManager != null
                && roleManager.isRoleHeld(RoleManager.ROLE_HOME);
        }

        Intent homeIntent = new Intent(Intent.ACTION_MAIN);
        homeIntent.addCategory(Intent.CATEGORY_HOME);

        android.content.pm.ResolveInfo resolved =
            getPackageManager().resolveActivity(
                homeIntent,
                PackageManager.MATCH_DEFAULT_ONLY
            );

        return resolved != null
            && resolved.activityInfo != null
            && getPackageName().equals(
                resolved.activityInfo.packageName
            );
    }

    private void showWelcomeScreen() {
        WelcomeScreen welcome = new WelcomeScreen(
            this,
            this::openHomeSettings
        );

        setContentView(welcome);
    }

    private void openHomeSettings() {
        try {
            startActivity(
                new Intent(Settings.ACTION_HOME_SETTINGS)
            );
        } catch (Exception e) {
            try {
                startActivity(
                    new Intent(
                        Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS
                    )
                );
            } catch (Exception ignored) {
                startActivity(
                    new Intent(Settings.ACTION_SETTINGS)
                );
            }
        }
    }

    private void showHomeScreen() {
        if (homeScreen == null) {
            homeScreen = new HomeScreenView(this);
        }

        setContentView(homeScreen);

        homeScreen.setAlpha(0f);
        homeScreen.setScaleX(0.97f);
        homeScreen.setScaleY(0.97f);

        homeScreen.animate()
            .alpha(1f)
            .scaleX(1f)
            .scaleY(1f)
            .setDuration(300)
            .start();
    }

    private void updateSystemBars() {
        getWindow().setStatusBarColor(0xFF050C1C);
        getWindow().setNavigationBarColor(0xFF050C1C);
        getWindow().getDecorView().setSystemUiVisibility(0);
    }
}
