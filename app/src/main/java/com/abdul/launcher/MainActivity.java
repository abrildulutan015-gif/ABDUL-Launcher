package com.abdul.launcher;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;

import com.abdul.launcher.ui.HomeScreenView;

public class MainActivity extends Activity {

    private HomeScreenView homeScreen;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        homeScreen = new HomeScreenView(this);
        setContentView(homeScreen);

        updateSystemBars();
    }

    private void updateSystemBars() {
        getWindow().setStatusBarColor(0xFF050C1C);
        getWindow().setNavigationBarColor(0xFF050C1C);
        getWindow().getDecorView().setSystemUiVisibility(0);
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (homeScreen != null) {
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
    }
}
