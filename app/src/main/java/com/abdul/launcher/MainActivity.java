package com.abdul.launcher;

import android.app.Activity;
import android.os.Bundle;
import android.os.Handler;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.widget.*;
import android.text.Editable;
import android.text.TextWatcher;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MainActivity extends Activity {

    private final int WHITE = Color.WHITE;
    private final int BLUE = Color.rgb(75, 175, 255);
    private final int MUTED = Color.rgb(205, 220, 240);

    private PackageManager pm;
    private List<ResolveInfo> allApps;
    private GridLayout appGrid;
    private TextView clock, date;
    private EditText search;
    private Handler handler = new Handler();

    private final Runnable clockUpdater = new Runnable() {
        @Override
        public void run() {
            if (clock != null) {
                clock.setText(new SimpleDateFormat(
                    "hh:mm", Locale.getDefault()).format(new Date()));
            }
            if (date != null) {
                date.setText(new SimpleDateFormat(
                    "EEEE, MMMM d", Locale.getDefault()).format(new Date()));
            }
            handler.postDelayed(this, 1000);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        pm = getPackageManager();
        loadApps();
        showHome();
    }

    private void loadApps() {
        Intent intent = new Intent(Intent.ACTION_MAIN);
        intent.addCategory(Intent.CATEGORY_LAUNCHER);

        allApps = new ArrayList<>(
            pm.queryIntentActivities(intent, 0));

        Collections.sort(allApps, (a, b) ->
            a.loadLabel(pm).toString().compareToIgnoreCase(
                b.loadLabel(pm).toString()));
    }

    private int dp(int value) {
        return (int) (value *
            getResources().getDisplayMetrics().density + 0.5f);
    }

    private TextView makeText(String value, int size, int color) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        return t;
    }

    private GradientDrawable glassShape() {
        GradientDrawable d = new GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            new int[] {
                Color.argb(115, 110, 175, 255),
                Color.argb(65, 20, 55, 100),
                Color.argb(95, 5, 20, 45)
            });
        d.setCornerRadius(dp(23));
        d.setStroke(dp(1), Color.argb(100, 210, 235, 255));
        return d;
    }

    private void showHome() {
        handler.removeCallbacks(clockUpdater);

        FrameLayout root = new FrameLayout(this);

        ImageView wallpaper = new ImageView(this);
        wallpaper.setImageResource(R.drawable.wallpaper);
        wallpaper.setScaleType(ImageView.ScaleType.CENTER_CROP);
        root.addView(wallpaper, new FrameLayout.LayoutParams(-1, -1));

        View shade = new View(this);
        shade.setBackgroundColor(Color.argb(65, 0, 5, 20));
        root.addView(shade, new FrameLayout.LayoutParams(-1, -1));

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(20), dp(28), dp(20), dp(15));

        FrameLayout.LayoutParams contentParams =
            new FrameLayout.LayoutParams(-1, -1);
        root.addView(content, contentParams);

        TextView brand = makeText("ABDUL", 25, WHITE);
        brand.setTypeface(null, Typeface.BOLD);
        content.addView(brand);

        TextView subtitle = makeText(
            "L I Q U I D   G L A S S", 10, MUTED);
        content.addView(subtitle);

        clock = makeText("00:00", 55, WHITE);
        clock.setGravity(Gravity.CENTER);
        clock.setTypeface(null, Typeface.BOLD);

        LinearLayout.LayoutParams clockParams =
            new LinearLayout.LayoutParams(-1, -2);
        clockParams.topMargin = dp(22);
        content.addView(clock, clockParams);

        date = makeText("", 14, MUTED);
        date.setGravity(Gravity.CENTER);

        LinearLayout.LayoutParams dateParams =
            new LinearLayout.LayoutParams(-1, -2);
        dateParams.bottomMargin = dp(22);
        content.addView(date, dateParams);

        search = new EditText(this);
        search.setSingleLine(true);
        search.setTextColor(WHITE);
        search.setHintTextColor(MUTED);
        search.setHint("⌕   Search apps");
        search.setTextSize(15);
        search.setPadding(dp(18), 0, dp(18), 0);
        search.setBackground(glassShape());
        search.setCompoundDrawablePadding(dp(8));

        content.addView(search,
            new LinearLayout.LayoutParams(-1, dp(52)));

        TextView section = makeText("YOUR APPS", 12, WHITE);
        section.setTypeface(null, Typeface.BOLD);

        LinearLayout.LayoutParams sectionParams =
            new LinearLayout.LayoutParams(-1, -2);
        sectionParams.topMargin = dp(22);
        sectionParams.bottomMargin = dp(10);
        content.addView(section, sectionParams);

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(false);

        appGrid = new GridLayout(this);
        appGrid.setColumnCount(4);
        scroll.addView(appGrid);

        content.addView(scroll,
            new LinearLayout.LayoutParams(-1, 0, 1));

        TextView footer = makeText(
            "ABDUL  •  YOUR SPACE", 10, MUTED);
        footer.setGravity(Gravity.CENTER);

        LinearLayout.LayoutParams footerParams =
            new LinearLayout.LayoutParams(-1, dp(30));
        content.addView(footer, footerParams);

        search.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(
                CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(
                CharSequence s, int start, int before, int count) {
                populateApps(s.toString());
            }

            @Override
            public void afterTextChanged(Editable e) {}
        });

        populateApps("");

        setContentView(root);
        updateBars();
        handler.post(clockUpdater);
    }

    private void populateApps(String query) {
        appGrid.removeAllViews();

        for (ResolveInfo app : allApps) {
            String name = app.loadLabel(pm).toString();

            if (!name.toLowerCase(Locale.ROOT).contains(
                query.toLowerCase(Locale.ROOT))) {
                continue;
            }

            appGrid.addView(makeAppTile(app));
        }
    }

    private LinearLayout makeAppTile(ResolveInfo app) {
        LinearLayout tile = new LinearLayout(this);
        tile.setOrientation(LinearLayout.VERTICAL);
        tile.setGravity(Gravity.CENTER);
        tile.setPadding(dp(3), dp(8), dp(3), dp(8));

        FrameLayout iconFrame = new FrameLayout(this);
        iconFrame.setBackground(glassShape());
        iconFrame.setElevation(dp(5));

        ImageView icon = new ImageView(this);
        icon.setImageDrawable(app.loadIcon(pm));
        icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
        icon.setPadding(dp(7), dp(7), dp(7), dp(7));

        iconFrame.addView(icon, new FrameLayout.LayoutParams(
            -1, -1));

        tile.addView(iconFrame, new LinearLayout.LayoutParams(
            dp(58), dp(58)));

        TextView label = makeText(
            app.loadLabel(pm).toString(), 10, WHITE);
        label.setGravity(Gravity.CENTER);
        label.setMaxLines(2);

        LinearLayout.LayoutParams labelParams =
            new LinearLayout.LayoutParams(-1, -2);
        labelParams.topMargin = dp(7);
        tile.addView(label, labelParams);

        tile.setOnClickListener(v -> {
            tile.animate()
                .scaleX(0.88f)
                .scaleY(0.88f)
                .alpha(0.65f)
                .setDuration(100)
                .withEndAction(() -> {
                    tile.animate()
                        .scaleX(1f)
                        .scaleY(1f)
                        .alpha(1f)
                        .setDuration(130)
                        .start();

                    try {
                        Intent launch = pm.getLaunchIntentForPackage(
                            app.activityInfo.packageName);
                        if (launch != null) {
                            startActivity(launch);
                        }
                    } catch (Exception e) {
                        Toast.makeText(this,
                            "Unable to open app",
                            Toast.LENGTH_SHORT).show();
                    }
                }).start();
        });

        GridLayout.LayoutParams params =
            new GridLayout.LayoutParams();
        params.width = 0;
        params.height = dp(112);
        params.columnSpec =
            GridLayout.spec(GridLayout.UNDEFINED, 1f);
        params.setMargins(dp(2), dp(2), dp(2), dp(2));
        tile.setLayoutParams(params);

        return tile;
    }

    private void updateBars() {
        getWindow().setStatusBarColor(Color.rgb(5, 12, 28));
        getWindow().setNavigationBarColor(Color.rgb(5, 12, 28));
        getWindow().getDecorView().setSystemUiVisibility(0);
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacks(clockUpdater);
        super.onDestroy();
    }
}
