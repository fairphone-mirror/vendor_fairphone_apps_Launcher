package com.fairphone.fplauncher3.helper;

import android.app.usage.UsageStats;
import android.app.usage.UsageStatsManager;
import android.content.Context;
import android.content.pm.LauncherApps;
import android.content.pm.LauncherActivityInfo;
import android.os.Build;
import android.os.Process;
import android.os.UserHandle;
import android.util.Pair;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Generates lists of {@code numberMostUsed} most recent used apps and
 * {@code numberRecentlyUsed} most used apps from
 * {@link android.app.usage.UsageStats} data.
 *
 * Returns data for primary user. Does not return usage data for all users in
 * {@link com.android.launcher3.compat.UserManagerCompatVL.getUserProfiles()}.
 * since we do not get separate usage data for profiles and could not
 * distinguish which icon to show.
 */
public class UsageStatsHelper {

    private static final String TAG = "UsageStatsHelper";
    // Constant Context.USAGE_STATS_SERVICE is only introduced in API 22.
    private static final String USAGE_STATS_SERVICE = "usagestats";

    private Context mContext;
    private LauncherApps mLauncherApps;
    private UserHandle mUser;
    private List<LauncherActivityInfo> mRecentlyUsed;
    private List<LauncherActivityInfo> mMostUsed;

    public UsageStatsHelper(Context context, int numberMostUsed, int numberRecentlyUsed) {
        if (isUsageDataAvailable()) {
            mContext = context;
            mLauncherApps = (LauncherApps) mContext.getSystemService(Context.LAUNCHER_APPS_SERVICE);
            // We only support one user
            mUser = Process.myUserHandle();

            createSortedUsageStats(numberMostUsed, numberRecentlyUsed);
        } else {
            mRecentlyUsed = Collections.emptyList();
            mMostUsed = Collections.emptyList();
        }
    }

    /**
     * Indicates whether usage data is available.
     *
     * {@link android.app.usage.UsageStats} has been introduced in API level 21.
     */
    public static boolean isUsageDataAvailable() {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP;
    }

    /**
     * Return at most {@code numberRecentlyUsed} (subject to availability)
     * {@link LauncherActivityInfo} for most recently used apps in descending
     * order.
     */
    public List<LauncherActivityInfo> getRecentlyUsedApps() {
        return mRecentlyUsed;
    }

    /**
     * Return at most {@code numberMostUsed} (subject to availability)
     * {@link LauncherActivityInfo} for most used apps in descending order.
     */
    public List<LauncherActivityInfo> getMostUsedApps() {
        return mMostUsed;
    }

    /**
     * Create {@code mRecentlyUsed} and {@code mMostUsed} lists and fill them
     * with {@code numberRecentlyUsed} and {@code numberMostUsed} elements
     * respectively.
     *
     * Elements that are in {@code mMostUsed} are excluded from
     * {@code mRecentlyUsed}.
     */
    private void createSortedUsageStats(int numberMostUsed, int numberRecentlyUsed) {
        List<Pair<Long, LauncherActivityInfo>> most = new ArrayList<>();
        List<Pair<Long, LauncherActivityInfo>> recent = new ArrayList<>();

        for (UsageStats stat : getUsageStatistics()) {
            LauncherActivityInfo activity = getLauncherActivityInfo(stat.getPackageName());
            if (activity != null) {
                most.add(new Pair<>(new Long(stat.getTotalTimeInForeground()), activity));
                recent.add(new Pair<>(new Long(stat.getLastTimeUsed()), activity));
            }
        }

        Collections.sort(most, new TimedPairSorterComparator());
        Collections.sort(recent, new TimedPairSorterComparator());

        mMostUsed = getLauncherActivitiesFromPairList(most, numberMostUsed, null);
        mRecentlyUsed = getLauncherActivitiesFromPairList(recent, numberMostUsed, mMostUsed);
    }

    /**
     * Return the first {@code length} right side {@link LauncherActivityInfo}
     * elements included in {@code pairs}.
     *
     * Skips over {@code null} elements and elements in {@code exclude} unless
     * it is {@code null}.
     */
    private static List<LauncherActivityInfo> getLauncherActivitiesFromPairList(
            List<Pair<Long, LauncherActivityInfo>> pairs, int length, List<LauncherActivityInfo> exclude) {

        List<LauncherActivityInfo> activities = new ArrayList<>(length);
        for (Pair<Long, LauncherActivityInfo> pair : pairs) {
            if (exclude == null || !exclude.contains(pair.second)) {
                activities.add(pair.second);
            }
            if (activities.size() >= length) {
                break;
            }
        }
        return activities;
    }

    /**
     * Find the first enabled launcher activity for {@code packageName} and the
     * current user.
     *
     * Returns {@code null} if no such activity exists.
     */
    private LauncherActivityInfo getLauncherActivityInfo(String packageName) {
        List<LauncherActivityInfo> activities = mLauncherApps.getActivityList(packageName, mUser);

        for (LauncherActivityInfo activity : activities) {
            if (mLauncherApps.isActivityEnabled(activity.getComponentName(), mUser)) {
                return activity;
            }
        }
        return null;
    }

    /**
     * Returns a list of {@link UsageStats} for the time span
     * {@code intervalType} as defined in {@link UsageStatsManager}.
     */
    private List<UsageStats> getUsageStatistics() {
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.YEAR, -1);
        final int interval = UsageStatsManager.INTERVAL_YEARLY;
        final long from = cal.getTimeInMillis();
        final long to = System.currentTimeMillis();

        UsageStatsManager usm = (UsageStatsManager) mContext.getSystemService(USAGE_STATS_SERVICE);
        return usm.queryUsageStats(interval, from, to);
    }

    /**
     * Null-safe implementation of {@link Comparator} that compares
     * {@code left} and {@code right} based on the timestamps encoded as
     * {@link Long}.
     */
    private static class TimedPairSorterComparator implements Comparator<Pair<Long, LauncherActivityInfo>> {
        @Override
        public int compare(Pair<Long, LauncherActivityInfo> left, Pair<Long, LauncherActivityInfo> right) {
            if (left == right) {
                return 0;
            }
            if (left == null) {
                return -1;
            }
            if (right == null) {
                return 1;
            }
            if (left.first == right.first) {
                return 0;
            }
            if (left.first == null) {
                return -1;
            }
            if (right.first == null) {
                return 1;
            }
            return Long.compare(right.first, left.first);
        }
    }
}
