package com.abdul.launcher.ui;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

public class WelcomeScreen extends LinearLayout {

    public WelcomeScreen(Context context, Runnable onChooseHome) {
        super(context);

        setOrientation(VERTICAL);
        setGravity(Gravity.CENTER);
        setPadding(dp(28), dp(32), dp(28), dp(32));

        GradientDrawable background = new GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            new int[] {
                Color.rgb(5, 12, 28),
                Color.rgb(10, 22, 48),
                Color.rgb(3, 7, 18)
            }
        );
        setBackground(background);

        ImageView logo = new ImageView(context);
        logo.setImageResource(com.abdul.launcher.R.mipmap.ic_launcher);
        logo.setScaleType(ImageView.ScaleType.FIT_CENTER);

        LayoutParams logoParams = new LayoutParams(
            dp(112), dp(112)
        );
        logoParams.bottomMargin = dp(34);
        addView(logo, logoParams);

        TextView title = new TextView(context);
        title.setText("Make ABDUL your Home");
        title.setTextColor(Color.WHITE);
        title.setTextSize(27);
        title.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        title.setGravity(Gravity.CENTER);

        addView(title, new LayoutParams(
            LayoutParams.MATCH_PARENT,
            LayoutParams.WRAP_CONTENT
        ));

        TextView description = new TextView(context);
        description.setText(
            "A beautiful new home for your Android. " +
            "Choose ABDUL Launcher as your default Home app."
        );
        description.setTextColor(Color.rgb(180, 194, 216));
        description.setTextSize(15);
        description.setGravity(Gravity.CENTER);
        description.setLineSpacing(dp(5), 1f);

        LayoutParams descriptionParams = new LayoutParams(
            LayoutParams.MATCH_PARENT,
            LayoutParams.WRAP_CONTENT
        );
        descriptionParams.topMargin = dp(16);
        descriptionParams.bottomMargin = dp(38);
        addView(description, descriptionParams);

        TextView button = new TextView(context);
        button.setText("Choose ABDUL Launcher");
        button.setTextColor(Color.WHITE);
        button.setTextSize(16);
        button.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        button.setGravity(Gravity.CENTER);
        button.setPadding(dp(20), dp(18), dp(20), dp(18));

        GradientDrawable buttonBackground = new GradientDrawable();
        buttonBackground.setColor(Color.rgb(35, 111, 245));
        buttonBackground.setCornerRadius(dp(18));
        button.setBackground(buttonBackground);
        button.setElevation(dp(8));

        button.setOnClickListener(v -> {
            if (onChooseHome != null) {
                onChooseHome.run();
            }
        });

        LayoutParams buttonParams = new LayoutParams(
            LayoutParams.MATCH_PARENT,
            LayoutParams.WRAP_CONTENT
        );
        addView(button, buttonParams);

        TextView footer = new TextView(context);
        footer.setText("ONE LAUNCHER. MANY ANDROID DEVICES.");
        footer.setTextColor(Color.rgb(112, 133, 165));
        footer.setTextSize(10);
        footer.setGravity(Gravity.CENTER);
        footer.setLetterSpacing(0.12f);

        LayoutParams footerParams = new LayoutParams(
            LayoutParams.MATCH_PARENT,
            LayoutParams.WRAP_CONTENT
        );
        footerParams.topMargin = dp(34);
        addView(footer, footerParams);

        setAlpha(0f);
        setScaleX(0.96f);
        setScaleY(0.96f);

        animate()
            .alpha(1f)
            .scaleX(1f)
            .scaleY(1f)
            .setDuration(450)
            .start();
    }

    private int dp(float value) {
        return (int) (value * getResources()
            .getDisplayMetrics().density + 0.5f);
    }
}
