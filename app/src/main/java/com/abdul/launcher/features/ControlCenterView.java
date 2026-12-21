package com.abdul.launcher.features;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.abdul.launcher.ui.GlassStyle;

public class ControlCenterView extends LinearLayout {

    private final Context context;

    public ControlCenterView(Context context) {
        super(context);
        this.context = context;
        build();
    }

    private int dp(int value) {
        return (int) (value *
            getResources().getDisplayMetrics().density + 0.5f);
    }

    private TextView makeTile(String title, String subtitle) {
        TextView tile = new TextView(context);
        tile.setText(title + "\n" + subtitle);
        tile.setTextColor(Color.WHITE);
        tile.setTextSize(14);
        tile.setGravity(Gravity.CENTER);
        tile.setTypeface(null, Typeface.BOLD);
        GlassStyle.apply(tile, dp(20));
        tile.setPadding(dp(8), dp(15), dp(8), dp(15));
        return tile;
    }

    private void openSettings(String action) {
        try {
            Intent intent = new Intent(action);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(
                context,
                "Setting unavailable",
                Toast.LENGTH_SHORT
            ).show();
        }
    }

    private void addTileToRow(
        LinearLayout row,
        String title,
        String subtitle,
        String action
    ) {
        TextView tile = makeTile(title, subtitle);
        tile.setOnClickListener(v -> openSettings(action));

        LayoutParams params = new LayoutParams(
            0, dp(90), 1f
        );

        params.setMargins(dp(5), dp(5), dp(5), dp(5));
        row.addView(tile, params);
    }

    private void build() {
        setOrientation(VERTICAL);
        setPadding(dp(12), dp(15), dp(12), dp(15));
        GlassStyle.apply(this, dp(28));

        TextView heading = makeTile(
            "CONTROL CENTER", "ABDUL"
        );

        addView(heading, new LayoutParams(
            LayoutParams.MATCH_PARENT, dp(65)
        ));

        LinearLayout row1 = new LinearLayout(context);
        row1.setOrientation(HORIZONTAL);

        addTileToRow(
            row1, "Wi-Fi", "Network",
            "android.settings.WIFI_SETTINGS"
        );

        addTileToRow(
            row1, "Bluetooth", "Devices",
            "android.settings.BLUETOOTH_SETTINGS"
        );

        addView(row1);

        LinearLayout row2 = new LinearLayout(context);
        row2.setOrientation(HORIZONTAL);

        addTileToRow(
            row2, "Airplane Mode", "Settings",
            "android.settings.AIRPLANE_MODE_SETTINGS"
        );

        addTileToRow(
            row2, "Settings", "System",
            "android.settings.SETTINGS"
        );

        addView(row2);
    }
}
