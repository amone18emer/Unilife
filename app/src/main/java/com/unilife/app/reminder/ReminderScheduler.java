package com.unilife.app.reminder;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import com.unilife.app.database.DeadlineDao;
import com.unilife.app.database.ScheduleDao;
import com.unilife.app.model.Deadline;
import com.unilife.app.model.Schedule;

import java.util.List;

/**
 * Điều phối đặt/hủy báo thức nhắc lịch học, deadline, snooze và báo cáo đầu ngày qua {@link AlarmManager}.
 * Tự động kiểm tra {@code canScheduleExactAlarms()} trên Android 12+ và fallback an toàn.
 */
public final class ReminderScheduler {

    private static final int MAX_DEADLINE_SLOTS = 3;
    private static final int REQ_DAILY_DIGEST = 400_001;

    private ReminderScheduler() {
    }

    public static void scheduleForClass(Context context, Schedule schedule) {
        if (schedule == null || schedule.getId() <= 0) {
            return;
        }
        cancelForClass(context, schedule.getId());
        if (schedule.isDeleted()) {
            return;
        }
        long triggerAt = ReminderTimeCalculator.computeNextScheduleReminderMillis(
                schedule, System.currentTimeMillis());
        if (triggerAt <= 0L) {
            return;
        }

        Intent intent = new Intent(context, ReminderAlarmReceiver.class);
        intent.setAction(ReminderAlarmReceiver.ACTION_SCHEDULE_ALARM);
        intent.putExtra(ReminderAlarmReceiver.EXTRA_ITEM_ID, schedule.getId());

        PendingIntent pi = PendingIntent.getBroadcast(
                context, getScheduleRequestCode(schedule.getId()), intent, immutableFlags());
        setAlarmSafe(context, triggerAt, pi);
    }

    public static void cancelForClass(Context context, long scheduleId) {
        if (scheduleId <= 0) {
            return;
        }
        Intent intent = new Intent(context, ReminderAlarmReceiver.class);
        intent.setAction(ReminderAlarmReceiver.ACTION_SCHEDULE_ALARM);
        PendingIntent pi = PendingIntent.getBroadcast(
                context, getScheduleRequestCode(scheduleId), intent, immutableFlags());
        cancelAlarm(context, pi);
    }

    public static void scheduleForDeadline(Context context, Deadline deadline) {
        if (deadline == null || deadline.getId() <= 0) {
            return;
        }
        cancelForDeadline(context, deadline.getId());
        if (deadline.isDeleted() || deadline.isDone()) {
            return;
        }

        List<Long> triggerTimes = ReminderTimeCalculator.computeDeadlineReminderTimes(
                deadline, System.currentTimeMillis());
        int count = Math.min(triggerTimes.size(), MAX_DEADLINE_SLOTS);
        for (int slot = 0; slot < count; slot++) {
            Intent intent = new Intent(context, ReminderAlarmReceiver.class);
            intent.setAction(ReminderAlarmReceiver.ACTION_DEADLINE_ALARM);
            intent.putExtra(ReminderAlarmReceiver.EXTRA_ITEM_ID, deadline.getId());
            PendingIntent pi = PendingIntent.getBroadcast(
                    context, getDeadlineRequestCode(deadline.getId(), slot), intent, immutableFlags());
            setAlarmSafe(context, triggerTimes.get(slot), pi);
        }
    }

    public static void cancelForDeadline(Context context, long deadlineId) {
        if (deadlineId <= 0) {
            return;
        }
        for (int slot = 0; slot < MAX_DEADLINE_SLOTS; slot++) {
            Intent intent = new Intent(context, ReminderAlarmReceiver.class);
            intent.setAction(ReminderAlarmReceiver.ACTION_DEADLINE_ALARM);
            PendingIntent pi = PendingIntent.getBroadcast(
                    context, getDeadlineRequestCode(deadlineId, slot), intent, immutableFlags());
            cancelAlarm(context, pi);
        }
    }

    /**
     * Đặt lịch nhắc lại sau N phút (15 / 30 / 60 / 120) với {@code requestCode} riêng biệt
     * để không ghi đè lên alarm gốc của lịch học/deadline.
     */
    public static void scheduleSnooze(
            Context context, String type, long itemId, String title, String body,
            int notifId, int delayMinutes) {
        long triggerAt = System.currentTimeMillis() + Math.max(1, delayMinutes) * 60_000L;

        Intent intent = new Intent(context, ReminderAlarmReceiver.class);
        intent.setAction(ReminderAlarmReceiver.ACTION_SNOOZE_TRIGGER);
        intent.putExtra(ReminderAlarmReceiver.EXTRA_TYPE, type);
        intent.putExtra(ReminderAlarmReceiver.EXTRA_ITEM_ID, itemId);
        intent.putExtra(ReminderAlarmReceiver.EXTRA_TITLE, title);
        intent.putExtra(ReminderAlarmReceiver.EXTRA_BODY, body);
        intent.putExtra(ReminderAlarmReceiver.EXTRA_NOTIFICATION_ID, notifId);

        int reqCode = 300_000 + Math.abs((type + "_snooze_trigger_" + itemId).hashCode() % 50_000);
        PendingIntent pi = PendingIntent.getBroadcast(context, reqCode, intent, immutableFlags());
        setAlarmSafe(context, triggerAt, pi);
    }

    public static void scheduleDailyDigest(Context context) {
        ReminderPrefs prefs = new ReminderPrefs(context);
        if (!prefs.isDailyDigestEnabled()) {
            cancelDailyDigest(context);
            return;
        }
        long triggerAt = ReminderTimeCalculator.computeNextDailyDigestMillis(
                prefs.getDailyDigestHour(),
                prefs.getDailyDigestMinute(),
                prefs.getDailyDigestLastSentDate(),
                System.currentTimeMillis());

        Intent intent = new Intent(context, ReminderAlarmReceiver.class);
        intent.setAction(ReminderAlarmReceiver.ACTION_DAILY_DIGEST);
        PendingIntent pi = PendingIntent.getBroadcast(
                context, REQ_DAILY_DIGEST, intent, immutableFlags());
        setAlarmSafe(context, triggerAt, pi);
    }

    public static void cancelDailyDigest(Context context) {
        Intent intent = new Intent(context, ReminderAlarmReceiver.class);
        intent.setAction(ReminderAlarmReceiver.ACTION_DAILY_DIGEST);
        PendingIntent pi = PendingIntent.getBroadcast(
                context, REQ_DAILY_DIGEST, intent, immutableFlags());
        cancelAlarm(context, pi);
    }

    /**
     * Đồng bộ lại toàn bộ alarm cục bộ từ SQLite (khi khởi động lại thiết bị hoặc mở ứng dụng).
     */
    public static void rescheduleAll(Context context) {
        Context appContext = context.getApplicationContext();
        ScheduleDao scheduleDao = new ScheduleDao(appContext);
        for (Schedule s : scheduleDao.getAllActive()) {
            scheduleForClass(appContext, s);
        }

        DeadlineDao deadlineDao = new DeadlineDao(appContext);
        for (Deadline d : deadlineDao.getAllActivePending()) {
            scheduleForDeadline(appContext, d);
        }

        scheduleDailyDigest(appContext);
    }

    private static void setAlarmSafe(Context context, long triggerAtMillis, PendingIntent pi) {
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarmManager == null) {
            return;
        }
        try {
            boolean canExact = Build.VERSION.SDK_INT < Build.VERSION_CODES.S
                    || alarmManager.canScheduleExactAlarms();
            if (canExact) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi);
            } else {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi);
            }
        } catch (SecurityException e) {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi);
        }
    }

    private static void cancelAlarm(Context context, PendingIntent pi) {
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarmManager != null) {
            alarmManager.cancel(pi);
        }
    }

    private static int getScheduleRequestCode(long scheduleId) {
        return 100_000 + (int) (Math.abs(scheduleId) % 50_000);
    }

    private static int getDeadlineRequestCode(long deadlineId, int slot) {
        return 200_000 + (int) (Math.abs(deadlineId) % 15_000) * MAX_DEADLINE_SLOTS + slot;
    }

    private static int immutableFlags() {
        return PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE;
    }
}
