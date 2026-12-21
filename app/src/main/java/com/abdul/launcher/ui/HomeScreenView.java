package com.abdul.launcher.ui;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Handler;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.HorizontalScrollView;
import android.widget.TextView;

import com.abdul.launcher.R;
import com.abdul.launcher.core.AppRepository;
import com.abdul.launcher.core.DockRepository;
import com.abdul.launcher.core.AnimationManager;
import com.abdul.launcher.features.ControlCenterView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class HomeScreenView extends FrameLayout {

    private final Context context;
    private final PackageManager pm;
    private final Handler handler = new Handler();

    private TextView clock;
    private TextView date;

    private float startY;
    private boolean controlCenterOpen = false;
    private View controlOverlay;

    private final Runnable clockUpdater = new Runnable() {
        @Override
        public void run() {
            if (clock != null) {
                clock.setText(new SimpleDateFormat(
                    "hh:mm", Locale.getDefault()
                ).format(new Date()));
            }

            if (date != null) {
                date.setText(new SimpleDateFormat(
                    "EEEE, MMMM d", Locale.getDefault()
                ).format(new Date()));
            }

            handler.postDelayed(this, 1000);
        }
    };

    public HomeScreenView(Context context) {
        super(context);
        this.context = context;
        this.pm = context.getPackageManager();
        buildHome();
    }

    private int dp(float value) {
        return (int) (value *
            getResources().getDisplayMetrics().density + 0.5f);
    }

    private TextView text(String value, int size, int color) {
        TextView t = new TextView(context);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        return t;
    }

    private void buildHome() {

        // Wallpaper
        ImageView wallpaper = new ImageView(context);
        wallpaper.setImageResource(R.drawable.wallpaper);
        wallpaper.setScaleType(ImageView.ScaleType.CENTER_CROP);

        addView(wallpaper, new FrameLayout.LayoutParams(
            LayoutParams.MATCH_PARENT,
            LayoutParams.MATCH_PARENT
        ));

        // Dark wallpaper overlay
        View shade = new View(context);
        shade.setBackgroundColor(Color.argb(65, 0, 5, 20));

        addView(shade, new FrameLayout.LayoutParams(
            LayoutParams.MATCH_PARENT,
            LayoutParams.MATCH_PARENT
        ));

        // Main content
        LinearLayout content = new LinearLayout(context);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(18), dp(25), dp(18), dp(18));

        addView(content, new FrameLayout.LayoutParams(
            LayoutParams.MATCH_PARENT,
            LayoutParams.MATCH_PARENT
        ));

        // Branding
        TextView brand = text("ABDUL", 23, Color.WHITE);
        brand.setTypeface(null, Typeface.BOLD);
        content.addView(brand);

        TextView subtitle = text(
            "L I Q U I D   G L A S",
            10,
            Color.rgb(205, 220, 240)
        );
        content.addView(subtitle);

        // Clock
        clock = text("00:00", 54, Color.WHITE);
        clock.setGravity(Gravity.CENTER);
        clock.setTypeface(null, Typeface.BOLD);

        LinearLayout.LayoutParams clockParams =
            new LinearLayout.LayoutParams(
                LayoutParams.MATCH_PARENT,
                LayoutParams.WRAP_CONTENT
            );

        clockParams.topMargin = dp(18);
        content.addView(clock, clockParams);

        // Date
        date = text("", 14, Color.rgb(215, 225, 245));
        date.setGravity(Gravity.CENTER);

        LinearLayout.LayoutParams dateParams =
            new LinearLayout.LayoutParams(
                LayoutParams.MATCH_PARENT,
                LayoutParams.WRAP_CONTENT
            );

        dateParams.bottomMargin = dp(20);
        content.addView(date, dateParams);

        // Installed apps - horizontal pages
        List<ResolveInfo> apps =
            AppRepository.getInstalledApps(context);

        final int appsPerPage = 16;
        final int pageWidth =
            getResources().getDisplayMetrics().widthPixels - dp(36);

        final int pageCount = Math.max(
            1,
            (apps.size() + appsPerPage - 1) / appsPerPage
        );

        LinearLayout appSection = new LinearLayout(context);
        appSection.setOrientation(LinearLayout.VERTICAL);

        HorizontalScrollView scroll =
            new HorizontalScrollView(context);

        scroll.setHorizontalScrollBarEnabled(false);
        scroll.setVerticalScrollBarEnabled(false);
        scroll.setFillViewport(true);
        scroll.setSmoothScrollingEnabled(true);
        scroll.setOverScrollMode(View.OVER_SCROLL_NEVER);

        LinearLayout pages = new LinearLayout(context);
        pages.setOrientation(LinearLayout.HORIZONTAL);

        for (int pageIndex = 0; pageIndex < pageCount; pageIndex++) {
            GridLayout page = new GridLayout(context);
            page.setColumnCount(4);
            page.setAlignmentMode(GridLayout.ALIGN_BOUNDS);

            int start = pageIndex * appsPerPage;
            int end = Math.min(start + appsPerPage, apps.size());

            for (int i = start; i < end; i++) {
                page.addView(makeAppTile(apps.get(i)));
            }

            pages.addView(
                page,
                new LinearLayout.LayoutParams(
                    pageWidth,
                    LayoutParams.MATCH_PARENT
                )
            );
        }

        scroll.addView(
            pages,
            new HorizontalScrollView.LayoutParams(
                LayoutParams.WRAP_CONTENT,
                LayoutParams.MATCH_PARENT
            )
        );

        TextView pageIndicator = text(
            "",
            12,
            Color.rgb(220, 230, 245)
        );
        pageIndicator.setGravity(Gravity.CENTER);

        Runnable updatePageIndicator = () -> {
            int currentPage = Math.min(
                pageCount - 1,
                Math.round((float) scroll.getScrollX() / pageWidth)
            );

            StringBuilder dots = new StringBuilder();

            for (int i = 0; i < pageCount; i++) {
                dots.append(i == currentPage ? "●" : "○");
                if (i < pageCount - 1) {
                    dots.append("  ");
                }
            }

            pageIndicator.setText(dots.toString());
        };

        scroll.setOnScrollChangeListener(
            (View view, int x, int y, int oldX, int oldY) ->
                updatePageIndicator.run()
        );

        updatePageIndicator.run();

        appSection.addView(
            scroll,
            new LinearLayout.LayoutParams(
                LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        );

        appSection.addView(
            pageIndicator,
            new LinearLayout.LayoutParams(
                LayoutParams.MATCH_PARENT,
                dp(24)
            )
        );

        content.addView(
            appSection,
            new LinearLayout.LayoutParams(
                LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        );

        // Bottom dock
        buildDock(content);

        // Top-only swipe area for Control Center
        View swipeArea = new View(context);
        swipeArea.setBackgroundColor(Color.TRANSPARENT);

        swipeArea.setOnTouchListener((view, event) -> {
            switch (event.getAction()) {

                case MotionEvent.ACTION_DOWN:
                    startY = event.getRawY();
                    return true;

                case MotionEvent.ACTION_UP:
                    float distance = event.getRawY() - startY;

                    if (distance > dp(75) && !controlCenterOpen) {
                        showControlCenter();
                    }
                    return true;

                case MotionEvent.ACTION_CANCEL:
                    return true;
            }

            return true;
        });

        FrameLayout.LayoutParams swipeParams =
            new FrameLayout.LayoutParams(
                LayoutParams.MATCH_PARENT,
                dp(32),
                Gravity.TOP
            );

        addView(swipeArea, swipeParams);
    }

    // Show Control Center
    private void showControlCenter() {
        if (controlCenterOpen) return;

        controlCenterOpen = true;

        FrameLayout overlay = new FrameLayout(context);
        overlay.setBackgroundColor(Color.argb(105, 0, 0, 0));

        View outside = new View(context);
        outside.setOnClickListener(v -> hideControlCenter());

        overlay.addView(outside, new FrameLayout.LayoutParams(
            LayoutParams.MATCH_PARENT,
            LayoutParams.MATCH_PARENT
        ));

        ControlCenterView panel = new ControlCenterView(context);

        FrameLayout.LayoutParams panelParams =
            new FrameLayout.LayoutParams(
                LayoutParams.MATCH_PARENT,
                LayoutParams.WRAP_CONTENT,
                Gravity.TOP
            );

        panelParams.setMargins(dp(12), dp(35), dp(12), 0);
        overlay.addView(panel, panelParams);

        controlOverlay = overlay;

        addView(overlay, new FrameLayout.LayoutParams(
            LayoutParams.MATCH_PARENT,
            LayoutParams.MATCH_PARENT
        ));

        // Opening animation
        panel.setAlpha(0f);
        panel.setTranslationY(-dp(35));

        panel.animate()
            .alpha(1f)
            .translationY(0)
            .setDuration(280)
            .start();
    }

    // Hide Control Center
    private void hideControlCenter() {
        if (!controlCenterOpen || controlOverlay == null) return;

        View overlay = controlOverlay;

        controlCenterOpen = false;
        controlOverlay = null;

        overlay.animate()
            .alpha(0f)
            .setDuration(180)
            .withEndAction(() -> removeView(overlay))
            .start();
    }

    // App icons
    private View makeAppTile(ResolveInfo app) {

        LinearLayout tile = new LinearLayout(context);
        tile.setOrientation(LinearLayout.VERTICAL);
        tile.setGravity(Gravity.CENTER);
        tile.setPadding(dp(3), dp(7), dp(3), dp(7));

        FrameLayout iconFrame = new FrameLayout(context);
        GlassStyle.apply(iconFrame, dp(19));
        iconFrame.setElevation(dp(5));

        ImageView icon = new ImageView(context);
        icon.setImageDrawable(app.loadIcon(pm));
        icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
        icon.setPadding(dp(5), dp(5), dp(5), dp(5));

        iconFrame.addView(icon, new FrameLayout.LayoutParams(
            LayoutParams.MATCH_PARENT,
            LayoutParams.MATCH_PARENT
        ));

        tile.addView(iconFrame, new LinearLayout.LayoutParams(
            dp(57),
            dp(57)
        ));

        TextView label = text(
            app.loadLabel(pm).toString(),
            10,
            Color.WHITE
        );

        label.setGravity(Gravity.CENTER);
        label.setMaxLines(2);

        LinearLayout.LayoutParams labelParams =
            new LinearLayout.LayoutParams(
                LayoutParams.MATCH_PARENT,
                LayoutParams.WRAP_CONTENT
            );

        labelParams.topMargin = dp(6);
        tile.addView(label, labelParams);

        // Launch application
        tile.setOnClickListener(v -> {
            Intent launch = pm.getLaunchIntentForPackage(
                app.activityInfo.packageName
            );

            if (launch != null && context instanceof Activity) {
                AnimationManager.launchApp(
                    (Activity) context,
                    iconFrame,
                    launch
                );
            }
        });

        GridLayout.LayoutParams params =
            new GridLayout.LayoutParams();

        params.width = 0;
        params.height = dp(105);
        params.columnSpec =
            GridLayout.spec(GridLayout.UNDEFINED, 1f);

        params.setMargins(dp(2), dp(2), dp(2), dp(2));
        tile.setLayoutParams(params);

        return tile;
    }

    // Bottom dock
    private void buildDock(LinearLayout content) {

        LinearLayout dock = new LinearLayout(context);
        dock.setGravity(Gravity.CENTER);
        dock.setOrientation(LinearLayout.HORIZONTAL);
        dock.setPadding(dp(8), dp(10), dp(8), dp(10));

        GlassStyle.apply(dock, dp(25));
        dock.setElevation(dp(12));

        List<ResolveInfo> dockApps =
            DockRepository.getDockApps(context);

        for (ResolveInfo app : dockApps) {

            FrameLayout slot = new FrameLayout(context);

            if (app != null) {

                ImageView icon = new ImageView(context);
                icon.setImageDrawable(app.loadIcon(pm));
                icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
                icon.setPadding(dp(4), dp(4), dp(4), dp(4));

                slot.addView(icon, new FrameLayout.LayoutParams(
                    dp(53),
                    dp(53),
                    Gravity.CENTER
                ));

                slot.setOnClickListener(v -> {
                    Intent launch = pm.getLaunchIntentForPackage(
                        app.activityInfo.packageName
                    );

                    if (launch != null && context instanceof Activity) {
                        AnimationManager.launchApp(
                            (Activity) context,
                            icon,
                            launch
                        );
                    }
                });

            } else {
                TextView missing = text("＋", 25, Color.WHITE);
                missing.setGravity(Gravity.CENTER);
                slot.addView(missing);
            }

            dock.addView(slot, new LinearLayout.LayoutParams(
                0,
                dp(55),
                1f
            ));
        }

        LinearLayout.LayoutParams dockParams =
            new LinearLayout.LayoutParams(
                LayoutParams.MATCH_PARENT,
                LayoutParams.WRAP_CONTENT
            );

        dockParams.topMargin = dp(12);
        content.addView(dock, dockParams);
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();

        handler.removeCallbacks(clockUpdater);
        handler.post(clockUpdater);
    }

    @Override
    protected void onDetachedFromWindow() {
        handler.removeCallbacks(clockUpdater);
        super.onDetachedFromWindow();
    }
}
