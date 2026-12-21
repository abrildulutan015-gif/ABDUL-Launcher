package com.abdul.launcher;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.GridLayout;

public class MainActivity extends Activity {

    int background = Color.rgb(8, 10, 20);
    int blue = Color.rgb(0, 145, 255);
    int white = Color.WHITE;

    LinearLayout root;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().setStatusBarColor(background);
        getWindow().setNavigationBarColor(background);
        getWindow().getDecorView().setSystemUiVisibility(0);

        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(22, 35, 22, 20);
        root.setBackgroundColor(background);

        TextView brand = new TextView(this);
        brand.setText("ABDUL");
        brand.setTextColor(blue);
        brand.setTextSize(25);
        brand.setTypeface(null, Typeface.BOLD);
        root.addView(brand);

        TextView subtitle = new TextView(this);
        subtitle.setText("LAUNCHER");
        subtitle.setTextColor(white);
        subtitle.setTextSize(12);
        root.addView(subtitle);

        TextView clock = new TextView(this);
        clock.setText("10:09");
        clock.setTextColor(white);
        clock.setTextSize(58);
        clock.setGravity(Gravity.CENTER);
        clock.setTypeface(null, Typeface.BOLD);
        LinearLayout.LayoutParams clockParams =
            new LinearLayout.LayoutParams(-1, 0, 1);
        root.addView(clock, clockParams);

        TextView date = new TextView(this);
        date.setText("Welcome to your space");
        date.setTextColor(blue);
        date.setTextSize(16);
        date.setGravity(Gravity.CENTER);
        root.addView(date);

        GridLayout apps = new GridLayout(this);
        apps.setColumnCount(4);
        apps.setRowCount(2);

        String[] names = {
            "Phone", "Messages", "Camera", "Settings",
            "Gallery", "Music", "Browser", "Apps"
        };

        for (String name : names) {
            TextView app = new TextView(this);
            app.setText(name);
            app.setTextColor(white);
            app.setTextSize(13);
            app.setGravity(Gravity.CENTER);
            app.setBackgroundColor(Color.rgb(22, 32, 52));

            GridLayout.LayoutParams params = new GridLayout.LayoutParams();
            params.width = 0;
            params.height = 115;
            params.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
            params.setMargins(5, 5, 5, 5);
            apps.addView(app, params);
        }

        LinearLayout.LayoutParams appParams =
            new LinearLayout.LayoutParams(-1, 250);
        appParams.topMargin = 25;
        root.addView(apps, appParams);

        TextView dock = new TextView(this);
        dock.setText("   PHONE       MESSAGES       CAMERA       APPS   ");
        dock.setTextColor(white);
        dock.setTextSize(12);
        dock.setGravity(Gravity.CENTER);
        dock.setBackgroundColor(Color.rgb(22, 42, 72));

        LinearLayout.LayoutParams dockParams =
            new LinearLayout.LayoutParams(-1, 65);
        dockParams.topMargin = 20;
        root.addView(dock, dockParams);

        setContentView(root);
    }
}
