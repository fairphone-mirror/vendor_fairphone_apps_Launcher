package com.fairphone.fplauncher3.helper;

import com.android.launcher3.Launcher;
import com.android.launcher3.LauncherModel;
import com.android.launcher3.Utilities;
import com.android.launcher3.compat.UserHandleCompat;
import com.android.launcher3.compat.LauncherActivityInfoCompat;
import com.android.launcher3.compat.LauncherAppsCompat;
import com.android.launcher3.util.ComponentKey;

import android.app.usage.UsageStats;
import android.app.usage.UsageStatsManager;
import android.content.Context;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Generates lists of {@code n} most recent used apps and {@code n} most used
 * apps from {@link android.app.usage.UsageStats} data.
 *
 * TODO: Return usage data for all users in
 * {@link com.android.launcher3.compat.UserManagerCompatVL.getUserProfiles()}.
 */
public class UsageStatsHelper {

    private Launcher mLauncher;
    private UsageStatsManager mUsageStatsManager;
    private List<UsageStats> mUsageStatsList;

    public UsageStatsHelper(Launcher launcher) {
        mLauncher = launcher;

        if (isUsageDataAvailable()) {
            mUsageStatsManager = (UsageStatsManager) mLauncher
                    .getSystemService("usagestats");

            mUsageStatsList = filterValidPackages(mLauncher,
                    getUsageStatistics(UsageStatsManager.INTERVAL_YEARLY),
                    UserHandleCompat.myUserHandle());
        } else {
            mUsageStatsList = Collections.emptyList();
        }
    }

    /**
     * Indicates whether usage data is available.
     *
     * {@link android.app.usage.UsageStats} has been introduced in API level 21.
     */
    public static boolean isUsageDataAvailable() {
        return Utilities.ATLEAST_LOLLIPOP;
    }

    /**
     * Sorts internal list of {@link UsageStats} by total time they have been
     * in foreground in decending order.
     */
    public UsageStatsHelper sortByMostTimeInForeground() {
        Collections.sort(mUsageStatsList, new MostTimeInForegroundComparatorDesc());
        return this;
    }

    /**
     * Sorts internal list of {@link UsageStats} by time they have been least
     * recently launched in decending order.
     */
    public UsageStatsHelper sortByLeastRecentlyLaunched() {
        Collections.sort(mUsageStatsList, new LastTimeLaunchedComparatorDesc());
        return this;
    }

    /**
     * Returns {@code n} first apps as {@link ComponentKey}.
     */
    public List<ComponentKey> getComponentKeys(int n) {
        List<LauncherActivityInfoCompat> activities = getActivities(n);

        List<ComponentKey> componentKeys = new ArrayList<>();
        for (LauncherActivityInfoCompat activity : activities) {
            componentKeys.add(new ComponentKey(
                        activity.getComponentName(), activity.getUser()));
        }

        return componentKeys;
    }

    /**
     * Returns first {@code n} activities of apps in list that have a
     * {@code Launcher} activity.
     */
    private List<LauncherActivityInfoCompat> getActivities(int n) {
        List<LauncherActivityInfoCompat> result = new ArrayList<>();
        LauncherAppsCompat launcherApps = LauncherAppsCompat.getInstance(mLauncher);

        for (UsageStats us : mUsageStatsList) {
            List<LauncherActivityInfoCompat> activities = launcherApps.getActivityList(
                        us.getPackageName(), UserHandleCompat.myUserHandle());

            if (activities.size() > 0) {
                // TODO: Do we need a smarter way of selecting an activity?
                result.add(activities.get(0));
            }

            if (result.size() >= n) {
                break;
            }
        }
        return result;
    }

    /**
     * Returns a list of {@link UsageStats} for the time span
     * {@code intervalType} as defined in {@link UsageStatsManager}.
     */
    private List<UsageStats> getUsageStatistics(int intervalType) {
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.YEAR, -1);

        return mUsageStatsManager.queryUsageStats(intervalType, cal.getTimeInMillis(),
                        System.currentTimeMillis());
    }

    /**
     * Returns a list of all elements in {@code usageStats} which are valid
     * for {@code user}.
     */
    private static List<UsageStats> filterValidPackages(Context context,
            List<UsageStats> usageStats, UserHandleCompat user) {

        List<UsageStats> result = new ArrayList<>();

        for (UsageStats us : usageStats) {
            if (LauncherModel.isValidPackage(context, us.getPackageName(), user)) {
                result.add(us);
            }
        }
        return result;
    }

    /**
     * The {@link Comparator} to sort a collection of {@link UsageStats} sorted by the total
     * time the app was in foreground in the descendant order.
     */
    private static class MostTimeInForegroundComparatorDesc implements Comparator<UsageStats> {

        @Override
        public int compare(UsageStats left, UsageStats right) {
            return (int) (right.getTotalTimeInForeground() - left.getTotalTimeInForeground());
        }
    }

    /**
     * The {@link Comparator} to sort a collection of {@link UsageStats} sorted by the timestamp
     * last time the app was used in the descendant order.
     */
    private static class LastTimeLaunchedComparatorDesc implements Comparator<UsageStats> {

        @Override
        public int compare(UsageStats left, UsageStats right) {
            return (int) (right.getLastTimeUsed() - left.getLastTimeUsed());
        }
    }
}
