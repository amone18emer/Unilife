package com.unilife.app.reminder;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;

import com.unilife.app.R;
import com.unilife.app.database.DeadlineDao;
import com.unilife.app.database.ScheduleDao;
import com.unilife.app.model.Deadline;
import com.unilife.app.model.Schedule;
import com.unilife.app.utils.DateTimeUtils;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Tiếp nhận sự kiện báo thức nhắc lịch học, deadline, báo cáo đầu ngày, hành động Confirm/Snooze
 * và khôi phục toàn bộ lịch nhắc sau khi khởi động lại thiết bị ({@code BOOT_COMPLETED}).
 */
public class ReminderAlarmReceiver extends BroadcastReceiver {

    public static final String ACTION_SCHEDULE_ALARM = "com.unilife.app.action.SCHEDULE_ALARM";
    public static final String ACTION_DEADLINE_ALARM = "com.unilife.app.action.DEADLINE_ALARM";
    public static final String ACTION_DAILY_DIGEST = "com.unilife.app.action.DAILY_DIGEST";
    public static final String ACTION_CONFIRM = "com.unilife.app.action.CONFIRM_REMINDER";
    public static final String ACTION_SNOOZE = "com.unilife.app.action.SNOOZE_REMINDER";
    public static final String ACTION_SNOOZE_TRIGGER = "com.unilife.app.action.SNOOZE_TRIGGER";

    public static final String EXTRA_TYPE = "extra_type";
    public static final String EXTRA_ITEM_ID = "extra_item_id";
    public static final String EXTRA_TITLE = "extra_title";
    public static final String EXTRA_BODY = "extra_body";
    public static final String EXTRA_NOTIFICATION_ID = "extra_notification_id";
    public static final String EXTRA_SNOOZE_MINUTES = "extra_snooze_minutes";

    private static final ExecutorService IO_EXECUTOR = Executors.newSingleThreadExecutor();

    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent == null || intent.getAction() == null) {
            return;
        }
        Context appContext = context.getApplicationContext();
        String action = intent.getAction();
        PendingResult pendingResult = goAsync();

        IO_EXECUTOR.execute(() -> {
            try {
                if (Intent.ACTION_BOOT_COMPLETED.equals(action)
                        || "android.intent.action.QUICKBOOT_POWERON".equals(action)) {
                    ReminderScheduler.rescheduleAll(appContext);
                    pendingResult.finish();
                    return;
                }

                if (ACTION_SCHEDULE_ALARM.equals(action)) {
                    handleScheduleAlarm(appContext, intent, pendingResult);
                    return;
                }

                if (ACTION_DEADLINE_ALARM.equals(action)) {
                    handleDeadlineAlarm(appContext, intent, pendingResult);
                    return;
                }

                if (ACTION_DAILY_DIGEST.equals(action)) {
                    handleDailyDigest(appContext, pendingResult);
                    return;
                }

                if (ACTION_CONFIRM.equals(action)) {
                    handleConfirmAction(appContext, intent);
                    pendingResult.finish();
                    return;
                }

                if (ACTION_SNOOZE.equals(action)) {
                    handleSnoozeAction(appContext, intent);
                    pendingResult.finish();
                    return;
                }

                if (ACTION_SNOOZE_TRIGGER.equals(action)) {
                    handleSnoozeTrigger(appContext, intent, pendingResult);
                    return;
                }

                pendingResult.finish();
            } catch (Exception e) {
                pendingResult.finish();
            }
        });
    }

    private void handleScheduleAlarm(Context context, Intent intent, PendingResult pendingResult) {
        long scheduleId = intent.getLongExtra(EXTRA_ITEM_ID, -1L);
        if (scheduleId <= 0) {
            pendingResult.finish();
            return;
        }
        ScheduleDao dao = new ScheduleDao(context);
        Schedule schedule = dao.getById(scheduleId);
        if (schedule == null || schedule.isDeleted()) {
            pendingResult.finish();
            return;
        }

        ReminderNotificationHelper.showScheduleNotification(context, schedule);
        // Đặt lịch lại cho tuần kế tiếp
        ReminderScheduler.scheduleForClass(context, schedule);

        String room = schedule.getRoom() != null ? schedule.getRoom().trim() : "";
        String ttsText = room.isEmpty()
                ? context.getString(R.string.reminder_schedule_tts,
                schedule.getSubjectName(), schedule.getStartTime(), schedule.getEndTime())
                : context.getString(R.string.reminder_schedule_tts_room,
                schedule.getSubjectName(), schedule.getStartTime(), schedule.getEndTime(), room);

        TtsSpeakerManager.speakOnce(context, ttsText, pendingResult::finish);
    }

    private void handleDeadlineAlarm(Context context, Intent intent, PendingResult pendingResult) {
        long deadlineId = intent.getLongExtra(EXTRA_ITEM_ID, -1L);
        if (deadlineId <= 0) {
            pendingResult.finish();
            return;
        }
        DeadlineDao dao = new DeadlineDao(context);
        Deadline deadline = dao.getById(deadlineId);
        if (deadline == null || deadline.isDeleted() || deadline.isDone()) {
            pendingResult.finish();
            return;
        }

        ReminderNotificationHelper.showDeadlineNotification(context, deadline);
        String ttsText = context.getString(R.string.reminder_deadline_tts,
                deadline.getTitle(), DateTimeUtils.formatDisplayDate(deadline.getDueDate()));
        TtsSpeakerManager.speakOnce(context, ttsText, pendingResult::finish);
    }

    private void handleDailyDigest(Context context, PendingResult pendingResult) {
        ReminderPrefs prefs = new ReminderPrefs(context);
        if (!prefs.isDailyDigestEnabled()) {
            pendingResult.finish();
            return;
        }

        long now = System.currentTimeMillis();
        String todayIso = ReminderTimeCalculator.getTodayIsoDate(now);
        if (todayIso.equals(prefs.getDailyDigestLastSentDate())) {
            ReminderScheduler.scheduleDailyDigest(context);
            pendingResult.finish();
            return;
        }

        int todayDayOfWeek = ReminderTimeCalculator.getTodayUniLifeDayOfWeek(now);
        List<Schedule> todaySchedules = new ScheduleDao(context).getByDayOfWeek(todayDayOfWeek);
        List<Deadline> dueDeadlines = new DeadlineDao(context).getDueOrOverdue(todayIso);

        ReminderNotificationHelper.showDailyDigestNotification(
                context, DateTimeUtils.formatDisplayDate(todayIso), todaySchedules, dueDeadlines);
        prefs.setDailyDigestLastSentDate(todayIso);
        ReminderScheduler.scheduleDailyDigest(context);

        if (todaySchedules.isEmpty() && dueDeadlines.isEmpty()) {
            pendingResult.finish();
            return;
        }
        String ttsText = context.getString(
                R.string.reminder_digest_tts, todaySchedules.size(), dueDeadlines.size());
        TtsSpeakerManager.speakOnce(context, ttsText, pendingResult::finish);
    }

    private void handleConfirmAction(Context context, Intent intent) {
        String type = intent.getStringExtra(EXTRA_TYPE);
        long itemId = intent.getLongExtra(EXTRA_ITEM_ID, -1L);
        int notifId = intent.getIntExtra(EXTRA_NOTIFICATION_ID, -1);

        if (notifId > 0) {
            ReminderNotificationHelper.cancelNotification(context, notifId);
        }
        if (ReminderNotificationHelper.TYPE_DEADLINE.equals(type) && itemId > 0) {
            new DeadlineDao(context).updateStatus(itemId, Deadline.STATUS_DONE);
            ReminderScheduler.cancelForDeadline(context, itemId);
            showMainToast(context, context.getString(R.string.reminder_confirmed_deadline_toast));
        }
    }

    private void handleSnoozeAction(Context context, Intent intent) {
        String type = intent.getStringExtra(EXTRA_TYPE);
        long itemId = intent.getLongExtra(EXTRA_ITEM_ID, -1L);
        String title = intent.getStringExtra(EXTRA_TITLE);
        String body = intent.getStringExtra(EXTRA_BODY);
        int notifId = intent.getIntExtra(EXTRA_NOTIFICATION_ID, -1);
        int minutes = intent.getIntExtra(EXTRA_SNOOZE_MINUTES, 15);

        if (notifId > 0) {
            ReminderNotificationHelper.cancelNotification(context, notifId);
        }
        ReminderScheduler.scheduleSnooze(context, type, itemId, title, body, notifId, minutes);
        showMainToast(context, context.getString(R.string.reminder_snoozed_toast, formatDuration(context, minutes)));
    }

    private void handleSnoozeTrigger(Context context, Intent intent, PendingResult pendingResult) {
        String type = intent.getStringExtra(EXTRA_TYPE);
        long itemId = intent.getLongExtra(EXTRA_ITEM_ID, -1L);
        String title = intent.getStringExtra(EXTRA_TITLE);
        String body = intent.getStringExtra(EXTRA_BODY);
        int notifId = intent.getIntExtra(EXTRA_NOTIFICATION_ID, 50_001);

        if (ReminderNotificationHelper.TYPE_DEADLINE.equals(type) && itemId > 0) {
            Deadline deadline = new DeadlineDao(context).getById(itemId);
            if (deadline == null || deadline.isDeleted() || deadline.isDone()) {
                pendingResult.finish();
                return;
            }
        } else if (ReminderNotificationHelper.TYPE_SCHEDULE.equals(type) && itemId > 0) {
            Schedule schedule = new ScheduleDao(context).getById(itemId);
            if (schedule == null || schedule.isDeleted()) {
                pendingResult.finish();
                return;
            }
        }

        ReminderNotificationHelper.showSnoozedNotification(context, type, itemId, title, body, notifId);
        TtsSpeakerManager.speakOnce(context, title, pendingResult::finish);
    }

    private String formatDuration(Context context, int minutes) {
        if (minutes == 60) {
            return context.getString(R.string.reminder_snooze_1h);
        }
        if (minutes == 120) {
            return context.getString(R.string.reminder_snooze_2h);
        }
        if (minutes == 30) {
            return context.getString(R.string.reminder_snooze_30m);
        }
        return context.getString(R.string.reminder_snooze_15m);
    }

    private void showMainToast(Context context, String message) {
        new Handler(Looper.getMainLooper()).post(
                () -> Toast.makeText(context, message, Toast.LENGTH_SHORT).show());
    }
}
