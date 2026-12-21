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
import android.view.MotionEvent;
import android.view.View;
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

    private final int BG = Color.rgb(7, 10, 20);
    private final int BLUE = Color.rgb(0, 145, 255);
    private final int WHITE = Color.WHITE;
    private final int MUTED = Color.rgb(160, 175, 200);

    private PackageManager pm;
    private List<ResolveInfo> allApps;
    private GridLayout appGrid;
    private LinearLayout homeScreen;
    private LinearLayout drawerScreen;
    private Handler handler = new Handler();
    private TextView clock;
    private TextView date;

    private float startY;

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

    private GradientDrawable shape(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(radius * getResources().getDisplayMetrics().density);
        return d;
    }

    private TextView text(String value, int size, int color) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        return t;
    }

    private void showHome() {
        handler.removeCallbacks(clockUpdater);

        homeScreen = new LinearLayout(this);
        homeScreen.setOrientation(LinearLayout.VERTICAL);
        homeScreen.setPadding(dp(22), dp(32), dp(22), dp(20));
        homeScreen.setBackgroundColor(BG);

        TextView brand = text("ABDUL", 27, BLUE);
        brand.setTypeface(null, Typeface.BOLD);
        homeScreen.addView(brand);

        TextView subtitle = text("L A U N C H E R", 11, MUTED);
        homeScreen.addView(subtitle);

        clock = text("00:00", 64, WHITE);
        clock.setGravity(Gravity.CENTER);
        clock.setTypeface(null, Typeface.BOLD);
        LinearLayout.LayoutParams cp =
            new LinearLayout.LayoutParams(-1, 0, 1);
        homeScreen.addView(clock, cp);

        date = text("", 15, BLUE);
        date.setGravity(Gravity.CENTER);
        homeScreen.addView(date);

        TextView section = text("YOUR FAVORITE APPS", 12, MUTED);
        section.setTypeface(null, Typeface.BOLD);
        LinearLayout.LayoutParams sp =
            new LinearLayout.LayoutParams(-1, -2);
        sp.topMargin = dp(25);
        homeScreen.addView(section, sp);

        GridLayout favorites = new GridLayout(this);
        favorites.setColumnCount(4);

        int count = Math.min(8, allApps.size());
        for (int i = 0; i < count; i++) {
            favorites.addView(makeAppTile(allApps.get(i)));
        }

        LinearLayout.LayoutParams fp =
            new LinearLayout.LayoutParams(-1, -2);
        fp.topMargin = dp(12);
        homeScreen.addView(favorites, fp);

        TextView openDrawer = text("↑   SWIPE UP  •  ALL APPS", 14, WHITE);
        openDrawer.setGravity(Gravity.CENTER);
        openDrawer.setTypeface(null, Typeface.BOLD);
        openDrawer.setBackground(shape(
            Color.rgb(17, 43, 75), 24));

        LinearLayout.LayoutParams bp =
            new LinearLayout.LayoutParams(-1, dp(58));
        bp.topMargin = dp(20);
        homeScreen.addView(openDrawer, bp);
        openDrawer.setOnClickListener(v -> showDrawer());

        TextView footer = text("ABDUL • YOUR SPACE", 11, BLUE);
        footer.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams bottom =
            new LinearLayout.LayoutParams(-1, dp(35));
        bottom.topMargin = dp(8);
        homeScreen.addView(footer, bottom);

        homeScreen.setOnTouchListener((v, event) -> {
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                startY = event.getY();
                return true;
            }
            if (event.getAction() == MotionEvent.ACTION_UP) {
                float diff = startY - event.getY();
                if (diff > dp(70)) {
                    showDrawer();
                }
                return true;
            }
            return true;
        });

        setContentView(homeScreen);
        updateBars();
        handler.post(clockUpdater);
    }

    private void showDrawer() {
        handler.removeCallbacks(clockUpdater);

        drawerScreen = new LinearLayout(this);
        drawerScreen.setOrientation(LinearLayout.VERTICAL);
        drawerScreen.setPadding(dp(18), dp(28), dp(18), dp(15));
        drawerScreen.setBackgroundColor(BG);

        TextView title = text("ALL APPLICATIONS", 22, BLUE);
        title.setTypeface(null, Typeface.BOLD);
        drawerScreen.addView(title);

        TextView back = text("←  HOME", 14, WHITE);
        back.setPadding(0, dp(14), 0, dp(14));
        back.setOnClickListener(v -> showHome());
        drawerScreen.addView(back);

        EditText search = new EditText(this);
        search.setSingleLine(true);
        search.setTextColor(WHITE);
        search.setHintTextColor(MUTED);
        search.setHint("Search apps...");
        search.setTextSize(15);
        search.setPadding(dp(16), 0, dp(16), 0);
        search.setBackground(shape(Color.rgb(22, 35, 55), 20));
        drawerScreen.addView(search,
            new LinearLayout.LayoutParams(-1, dp(50)));

        ScrollView scroll = new ScrollView(this);
        appGrid = new GridLayout(this);
        appGrid.setColumnCount(4);
        scroll.addView(appGrid);

        LinearLayout.LayoutParams scrollParams =
            new LinearLayout.LayoutParams(-1, 0, 1);
        scrollParams.topMargin = dp(15);
        drawerScreen.addView(scroll, scrollParams);

        search.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start,
                int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start,
                int before, int count) {
                populateApps(s.toString());
            }

            @Override
            public void afterTextChanged(Editable e) {}
        });

        populateApps("");

        TextView backBottom = text("↓  BACK TO HOME", 13, BLUE);
        backBottom.setGravity(Gravity.CENTER);
        backBottom.setPadding(0, dp(12), 0, dp(12));
        backBottom.setOnClickListener(v -> showHome());
        drawerScreen.addView(backBottom);

        setContentView(drawerScreen);
        updateBars();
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
        tile.setPadding(dp(4), dp(10), dp(4), dp(10));

        ImageView icon = new ImageView(this);
        icon.setImageDrawable(app.loadIcon(pm));
        tile.addView(icon, new LinearLayout.LayoutParams(
            dp(48), dp(48)));

        TextView label = text(
            app.loadLabel(pm).toString(), 11, WHITE);
        label.setGravity(Gravity.CENTER);
        label.setMaxLines(2);

        LinearLayout.LayoutParams lp =
            new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = dp(6);
        tile.addView(label, lp);

        tile.setOnClickListener(v -> {
            try {
                Intent launch = pm.getLaunchIntentForPackage(
                    app.activityInfo.packageName);
                if (launch != null) {
                    startActivity(launch);
                }
            } catch (Exception e) {
                Toast.makeText(this, "Unable to open app",
                    Toast.LENGTH_SHORT).show();
            }
        });

        GridLayout.LayoutParams params =
            new GridLayout.LayoutParams();
        params.width = 0;
        params.height = dp(105);
        params.columnSpec =
            GridLayout.spec(GridLayout.UNDEFINED, 1f);
        params.setMargins(dp(3), dp(3), dp(3), dp(3));
        tile.setLayoutParams(params);

        return tile;
    }

    private int dp(int value) {
        return (int) (value *
            getResources().getDisplayMetrics().density + 0.5f);
    }

    private void updateBars() {
        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);
        getWindow().getDecorView().setSystemUiVisibility(0);
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacks(clockUpdater);
        super.onDestroy();
    }
}
