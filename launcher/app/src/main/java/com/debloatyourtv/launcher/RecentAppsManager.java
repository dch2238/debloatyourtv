package com.debloatyourtv.launcher;

import android.content.Context;
import android.content.SharedPreferences;
import android.text.TextUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Manages the list of recently opened application packages for the living room Quick Switcher HUD.
 */
public final class RecentAppsManager {
    private static final String PREF_NAME = "recent_apps_pref";
    private static final String KEY_RECENTS = "recent_packages_list";
    private static final int MAX_RECENTS = 5;

    private RecentAppsManager() {}

    /**
     * Records a launched app package. Places it at the head of the recents list.
     */
    public static void recordLaunch(Context context, String pkg) {
        if (context == null || TextUtils.isEmpty(pkg) || pkg.equals(context.getPackageName())) {
            return;
        }

        List<String> list = getRecentPackages(context);
        list.remove(pkg);
        list.add(0, pkg);

        while (list.size() > MAX_RECENTS) {
            list.remove(list.size() - 1);
        }

        SharedPreferences sp = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        sp.edit().putString(KEY_RECENTS, TextUtils.join(",", list)).apply();
    }

    /**
     * Returns the ordered list of recently launched application packages.
     */
    public static List<String> getRecentPackages(Context context) {
        if (context == null) return new ArrayList<>();
        SharedPreferences sp = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        String saved = sp.getString(KEY_RECENTS, "");
        if (TextUtils.isEmpty(saved)) {
            return new ArrayList<>();
        }
        String[] parts = saved.split(",");
        List<String> list = new ArrayList<>();
        for (String p : parts) {
            String trimmed = p.trim();
            if (!trimmed.isEmpty() && !trimmed.equals(context.getPackageName())) {
                list.add(trimmed);
            }
        }
        return list;
    }

    /**
     * Clears all recent app history.
     */
    public static void clear(Context context) {
        if (context == null) return;
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE).edit().clear().apply();
    }
}
