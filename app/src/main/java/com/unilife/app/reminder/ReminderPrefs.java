package com.unilife.app.reminder;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Lưu trữ cấu hình nhắc nhở cục bộ bằng {@link SharedPreferences} (tách biệt hoàn toàn khỏi {@code sync/}).
 */
public final class ReminderPrefs {

    private static final String PREFS_NAME = "unilife_reminder_prefs";
    private static final String KEY_DAILY_DIGEST_ENABLED = "daily_digest_enabled";
    private static final String KEY_DAILY_DIGEST_HOUR = "daily_digest_hour";
    private static final String KEY_DAILY_DIGEST_MINUTE = "daily_digest_minute";
    private static final String KEY_DAILY_DIGEST_LAST_SENT_DATE = "daily_digest_last_sent_date";
    private static final String KEY_TTS_ENABLED = "tts_enabled";

    public static final int DEFAULT_DIGEST_HOUR = 6;
    public static final int DEFAULT_DIGEST_MINUTE = 0;

    private final SharedPreferences prefs;

    public ReminderPrefs(Context context) {
        this.prefs = context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public boolean isDailyDigestEnabled() {
        return prefs.getBoolean(KEY_DAILY_DIGEST_ENABLED, true);
    }

    public void setDailyDigestEnabled(boolean enabled) {
        prefs.edit().putBoolean(KEY_DAILY_DIGEST_ENABLED, enabled).apply();
    }

    public int getDailyDigestHour() {
        return prefs.getInt(KEY_DAILY_DIGEST_HOUR, DEFAULT_DIGEST_HOUR);
    }

    public int getDailyDigestMinute() {
        return prefs.getInt(KEY_DAILY_DIGEST_MINUTE, DEFAULT_DIGEST_MINUTE);
    }

    public void setDailyDigestTime(int hourOfDay, int minute) {
        prefs.edit()
                .putInt(KEY_DAILY_DIGEST_HOUR, Math.max(0, Math.min(23, hourOfDay)))
                .putInt(KEY_DAILY_DIGEST_MINUTE, Math.max(0, Math.min(59, minute)))
                .apply();
    }

    public String getDailyDigestLastSentDate() {
        return prefs.getString(KEY_DAILY_DIGEST_LAST_SENT_DATE, "");
    }

    public void setDailyDigestLastSentDate(String isoDate) {
        prefs.edit().putString(KEY_DAILY_DIGEST_LAST_SENT_DATE, isoDate != null ? isoDate : "").apply();
    }

    public boolean isTtsEnabled() {
        return prefs.getBoolean(KEY_TTS_ENABLED, true);
    }

    public void setTtsEnabled(boolean enabled) {
        prefs.edit().putBoolean(KEY_TTS_ENABLED, enabled).apply();
    }
}
