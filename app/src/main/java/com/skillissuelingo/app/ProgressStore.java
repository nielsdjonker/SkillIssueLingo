package com.skillissuelingo.app;

import android.content.Context;
import android.content.SharedPreferences;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/** On-device progress (SharedPreferences). No account, no network. */
public class ProgressStore {

    private final SharedPreferences prefs;

    public ProgressStore(Context ctx) {
        prefs = ctx.getSharedPreferences("skillissuelingo", Context.MODE_PRIVATE);
    }

    public boolean isOnboarded() { return prefs.getBoolean("onboarded", false); }
    public void setOnboarded(boolean v) { prefs.edit().putBoolean("onboarded", v).apply(); }

    public boolean isDark() { return prefs.getBoolean("dark", true); }
    public void setDark(boolean v) { prefs.edit().putBoolean("dark", v).apply(); }

    public int getXp() { return prefs.getInt("xp", 0); }
    public void addXp(int n) { prefs.edit().putInt("xp", getXp() + n).apply(); }

    public int getHearts() { return prefs.getInt("hearts", 5); }
    public void setHearts(int n) { prefs.edit().putInt("hearts", Math.max(0, Math.min(5, n))).apply(); }

    public int getStreak() { return prefs.getInt("streak", 0); }

    /** Furthest flat lesson index the user may start (sequential progress or a picked starting point). */
    public int getUnlockedUpTo() { return prefs.getInt("unlockedUpTo", 0); }

    /** Pick a starting point: unlocks everything up to (and including) that lesson. Never re-locks progress. */
    public void pickStartingPoint(int flatIndex) {
        int cur = getUnlockedUpTo();
        prefs.edit()
                .putInt("unlockedUpTo", Math.max(cur, Math.min(flatIndex, Curriculum.totalLessons() - 1)))
                .putBoolean("onboarded", true)
                .apply();
    }

    public void unlockNextAfter(int flatIndex) {
        int cur = getUnlockedUpTo();
        int next = Math.min(flatIndex + 1, Curriculum.totalLessons() - 1);
        if (next > cur) prefs.edit().putInt("unlockedUpTo", next).apply();
    }

    public boolean isUnlocked(String lessonId) {
        int idx = Curriculum.flatIndexOf(lessonId);
        return idx >= 0 && idx <= getUnlockedUpTo();
    }

    public boolean isDone(String lessonId) {
        return prefs.getBoolean("done_" + lessonId, false);
    }

    public void markDone(String lessonId) {
        prefs.edit().putBoolean("done_" + lessonId, true).apply();
        unlockNextAfter(Curriculum.flatIndexOf(lessonId));
    }

    public void touchStreak() {
        String today = today();
        String last = prefs.getString("lastDay", "");
        if (today.equals(last)) return;
        String yesterday = dayOffset(-1);
        int streak = today.equals("") ? 1 : (yesterday.equals(last) ? getStreak() + 1 : 1);
        prefs.edit().putInt("streak", streak).putString("lastDay", today).apply();
    }

    public void resetProgress() {
        boolean dark = isDark();
        boolean onboarded = isOnboarded();
        SharedPreferences.Editor e = prefs.edit();
        e.clear();
        e.putBoolean("dark", dark);
        e.putBoolean("onboarded", onboarded);
        e.putInt("hearts", 5);
        e.putInt("unlockedUpTo", 0);
        e.apply();
    }

    private static String today() { return dayOffset(0); }

    private static String dayOffset(int days) {
        SimpleDateFormat f = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        long t = System.currentTimeMillis() + days * 86400000L;
        return f.format(new Date(t));
    }
}
