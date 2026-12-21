package com.abdul.launcher.core;

import android.content.Context;
import android.content.pm.ResolveInfo;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class DockRepository {

    private static final String[][] DOCK_APPS = {
        {"camera"},
        {"chrome"},
        {"contacts", "contact"},
        {"gallery", "photos"}
    };

    public static List<ResolveInfo> getDockApps(Context context) {
        List<ResolveInfo> installed =
            AppRepository.getInstalledApps(context);

        List<ResolveInfo> dock = new ArrayList<>();

        for (String[] aliases : DOCK_APPS) {
            ResolveInfo match = null;

            for (ResolveInfo app : installed) {
                String label = app.loadLabel(
                    context.getPackageManager()
                ).toString().toLowerCase(Locale.ROOT);

                for (String alias : aliases) {
                    if (label.equals(alias)) {
                        match = app;
                        break;
                    }
                }

                if (match != null) break;
            }

            dock.add(match);
        }

        return dock;
    }
}
