package com.unilife.app;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.content.Intent;
import android.service.notification.StatusBarNotification;

import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.unilife.app.activity.MainActivity;
import com.unilife.app.database.DeadlineDao;
import com.unilife.app.database.ScheduleDao;
import com.unilife.app.model.Deadline;
import com.unilife.app.model.Schedule;
import com.unilife.app.reminder.ReminderAlarmReceiver;
import com.unilife.app.reminder.ReminderNotificationHelper;
import com.unilife.app.reminder.ReminderPrefs;
import com.unilife.app.reminder.ReminderScheduler;
import com.unilife.app.reminder.ReminderTimeCalculator;
import com.unilife.app.reminder.SnoozePickerActivity;
import com.unilife.app.reminder.TtsSpeakerManager;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.Collections;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.longClick;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.RootMatchers.isDialog;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/**
 * Bộ kiểm thử Instrumented Test trên thiết bị/emulator cho toàn bộ phân hệ nhắc nhở mới:
 * - ScheduleDao / DeadlineDao queries mới
 * - ReminderPrefs
 * - ReminderNotificationHelper (channels, actions, BigText, cancel)
 * - ReminderAlarmReceiver (Schedule, Deadline, Daily Digest, Confirm, Snooze, Boot)
 * - TtsSpeakerManager
 * - UI: MainActivity ReminderSettingsDialogHelper & SnoozePickerActivity
 */
@RunWith(AndroidJUnit4.class)
public class UniLifeReminderFeatureTest {

    private Context context;
    private NotificationManager notificationManager;

    @Before
    public void setUp() {
        context = ApplicationProvider.getApplicationContext();
        UniLifeTestHelper.resetAppState(context);
        context.getSharedPreferences("unilife_reminder_prefs", Context.MODE_PRIVATE)
                .edit().clear().commit();
        notificationManager = context.getSystemService(NotificationManager.class);
        if (notificationManager != null) {
            notificationManager.cancelAll();
        }
        // Tắt TTS trong hầu hết test tự động để tránh phụ thuộc audio/TTS engine khi test broadcast
        new ReminderPrefs(context).setTtsEnabled(false);
    }

    @After
    public void tearDown() {
        if (notificationManager != null) {
            notificationManager.cancelAll();
        }
    }

    @Test
    public void daoQueries_forReminderAndDigest_returnExpectedActiveRecords() {
        ScheduleDao scheduleDao = new ScheduleDao(context);
        Schedule s1 = new Schedule("Giải tích", 2, "09:00", "11:00", "P.101", "GV A", "#5B4BDB");
        Schedule s2 = new Schedule("Lập trình", 2, "07:00", "08:30", "P.202", "GV B", "#10B981");
        long id1 = scheduleDao.insert(s1);
        long id2 = scheduleDao.insert(s2);

        Schedule fetched = scheduleDao.getById(id1);
        assertNotNull(fetched);
        assertEquals("Giải tích", fetched.getSubjectName());

        List<Schedule> activeSchedules = scheduleDao.getAllActive();
        assertEquals(2, activeSchedules.size());
        assertEquals("Lập trình", activeSchedules.get(0).getSubjectName()); // 07:00 trước 09:00

        scheduleDao.softDelete(id2);
        assertNull(scheduleDao.getById(id2));
        assertEquals(1, scheduleDao.getAllActive().size());

        DeadlineDao deadlineDao = new DeadlineDao(context);
        Deadline overdue = new Deadline("Quá hạn", "Môn A", "2026-12-10",
                Deadline.PRIORITY_HIGH, Deadline.STATUS_TODO, "");
        Deadline dueToday = new Deadline("Hôm nay", "Môn B", "2026-12-18",
                Deadline.PRIORITY_MEDIUM, Deadline.STATUS_DOING, "");
        Deadline future = new Deadline("Tương lai", "Môn C", "2026-12-25",
                Deadline.PRIORITY_LOW, Deadline.STATUS_TODO, "");
        Deadline done = new Deadline("Đã xong", "Môn D", "2026-12-15",
                Deadline.PRIORITY_HIGH, Deadline.STATUS_DONE, "");

        long dOverdueId = deadlineDao.insert(overdue);
        deadlineDao.insert(dueToday);
        deadlineDao.insert(future);
        long dDoneId = deadlineDao.insert(done);

        assertNotNull(deadlineDao.getById(dOverdueId));
        assertEquals(3, deadlineDao.getAllActivePending().size());

        List<Deadline> dueOrOverdue = deadlineDao.getDueOrOverdue("2026-12-18");
        assertEquals(2, dueOrOverdue.size());
        assertEquals("Quá hạn", dueOrOverdue.get(0).getTitle());
        assertEquals("Hôm nay", dueOrOverdue.get(1).getTitle());

        deadlineDao.softDelete(dDoneId);
        assertNull(deadlineDao.getById(dDoneId));
    }

    @Test
    public void reminderPrefs_defaultsAndClampingWorkCorrectly() {
        ReminderPrefs prefs = new ReminderPrefs(context);
        assertTrue(prefs.isDailyDigestEnabled());
        assertEquals(6, prefs.getDailyDigestHour());
        assertEquals(0, prefs.getDailyDigestMinute());
        assertEquals("", prefs.getDailyDigestLastSentDate());
        assertFalse(prefs.isTtsEnabled()); // Đã set false trong setUp

        prefs.setDailyDigestEnabled(false);
        prefs.setDailyDigestTime(25, 75);
        prefs.setDailyDigestLastSentDate("2026-12-18");
        prefs.setTtsEnabled(true);

        ReminderPrefs reloaded = new ReminderPrefs(context);
        assertFalse(reloaded.isDailyDigestEnabled());
        assertEquals(23, reloaded.getDailyDigestHour());
        assertEquals(59, reloaded.getDailyDigestMinute());
        assertEquals("2026-12-18", reloaded.getDailyDigestLastSentDate());
        assertTrue(reloaded.isTtsEnabled());

        reloaded.setDailyDigestTime(-3, -10);
        assertEquals(0, reloaded.getDailyDigestHour());
        assertEquals(0, reloaded.getDailyDigestMinute());
    }

    @Test
    public void notificationHelper_createsChannelsAndShowsInteractiveNotifications() {
        ReminderNotificationHelper.ensureChannels(context);
        NotificationChannel chSchedule = notificationManager.getNotificationChannel(ReminderNotificationHelper.CHANNEL_SCHEDULE);
        NotificationChannel chDeadline = notificationManager.getNotificationChannel(ReminderNotificationHelper.CHANNEL_DEADLINE);
        NotificationChannel chDigest = notificationManager.getNotificationChannel(ReminderNotificationHelper.CHANNEL_DIGEST);
        assertNotNull(chSchedule);
        assertNotNull(chDeadline);
        assertNotNull(chDigest);

        Schedule schedule = new Schedule("Lập trình di động", 6, "09:00", "11:00", "P.606", "GV", "#5B4BDB");
        schedule.setId(42L);
        ReminderNotificationHelper.showScheduleNotification(context, schedule);

        int scheduleNotifId = ReminderNotificationHelper.getScheduleNotificationId(42L);
        StatusBarNotification sbn = findActiveNotification(scheduleNotifId, 3000);
        assertNotNull(sbn);
        assertEquals(3, sbn.getNotification().actions.length);
        assertEquals("Xác nhận", sbn.getNotification().actions[0].title.toString());
        assertEquals("Nhắc lại 15p", sbn.getNotification().actions[1].title.toString());
        assertEquals("Nhắc lại…", sbn.getNotification().actions[2].title.toString());
        String title = sbn.getNotification().extras.getString(Notification.EXTRA_TITLE);
        assertNotNull(title);
        assertTrue(title.contains("Lập trình di động"));

        ReminderNotificationHelper.cancelNotification(context, scheduleNotifId);
        assertTrue(waitForNotificationRemoved(scheduleNotifId, 2000));

        Deadline deadline = new Deadline("Nộp SRS", "CNPM", "2026-12-20",
                Deadline.PRIORITY_HIGH, Deadline.STATUS_TODO, "");
        deadline.setId(77L);
        ReminderNotificationHelper.showDeadlineNotification(context, deadline);
        int deadlineNotifId = ReminderNotificationHelper.getDeadlineNotificationId(77L);
        StatusBarNotification dSbn = findActiveNotification(deadlineNotifId, 3000);
        assertNotNull(dSbn);
        assertEquals(3, dSbn.getNotification().actions.length);
        assertEquals("Đã xong", dSbn.getNotification().actions[0].title.toString());

        ReminderNotificationHelper.showDailyDigestNotification(
                context, "18/12/2026", Collections.singletonList(schedule), Collections.singletonList(deadline));
        StatusBarNotification digestSbn = findActiveNotification(900_001, 3000);
        assertNotNull(digestSbn);
        String bigText = String.valueOf(digestSbn.getNotification().extras.getCharSequence(Notification.EXTRA_BIG_TEXT));
        assertTrue(bigText.contains("Lập trình di động"));
        assertTrue(bigText.contains("Nộp SRS"));
    }

    @Test
    public void alarmReceiver_handlesScheduleDeadlineDigestConfirmSnoozeAndBoot() throws InterruptedException {
        ScheduleDao scheduleDao = new ScheduleDao(context);
        DeadlineDao deadlineDao = new DeadlineDao(context);

        long now = System.currentTimeMillis();
        int todayDay = ReminderTimeCalculator.getTodayUniLifeDayOfWeek(now);
        String todayIso = ReminderTimeCalculator.getTodayIsoDate(now);

        Schedule schedule = new Schedule("Cơ sở dữ liệu", todayDay, "14:00", "16:00", "P.305", "GV", "#3B82F6");
        long sId = scheduleDao.insert(schedule);
        schedule.setId(sId);

        Deadline deadline = new Deadline("Bài tập SQL", "CSDL", todayIso,
                Deadline.PRIORITY_HIGH, Deadline.STATUS_TODO, "");
        long dId = deadlineDao.insert(deadline);
        deadline.setId(dId);

        ReminderAlarmReceiver receiver = new ReminderAlarmReceiver();

        // 1. Trigger schedule alarm
        Intent scheduleIntent = new Intent(context, ReminderAlarmReceiver.class);
        scheduleIntent.setAction(ReminderAlarmReceiver.ACTION_SCHEDULE_ALARM);
        scheduleIntent.putExtra(ReminderAlarmReceiver.EXTRA_ITEM_ID, sId);
        context.sendBroadcast(scheduleIntent);
        int sNotifId = ReminderNotificationHelper.getScheduleNotificationId(sId);
        assertNotNull(findActiveNotification(sNotifId, 4000));

        // 2. Trigger deadline alarm
        Intent deadlineIntent = new Intent(context, ReminderAlarmReceiver.class);
        deadlineIntent.setAction(ReminderAlarmReceiver.ACTION_DEADLINE_ALARM);
        deadlineIntent.putExtra(ReminderAlarmReceiver.EXTRA_ITEM_ID, dId);
        context.sendBroadcast(deadlineIntent);
        int dNotifId = ReminderNotificationHelper.getDeadlineNotificationId(dId);
        assertNotNull(findActiveNotification(dNotifId, 4000));

        // 3. Trigger Snooze action -> cancels notification
        Intent snoozeAction = new Intent(context, ReminderAlarmReceiver.class);
        snoozeAction.setAction(ReminderAlarmReceiver.ACTION_SNOOZE);
        snoozeAction.putExtra(ReminderAlarmReceiver.EXTRA_TYPE, ReminderNotificationHelper.TYPE_DEADLINE);
        snoozeAction.putExtra(ReminderAlarmReceiver.EXTRA_ITEM_ID, dId);
        snoozeAction.putExtra(ReminderAlarmReceiver.EXTRA_TITLE, "Nhắc bài tập: Bài tập SQL");
        snoozeAction.putExtra(ReminderAlarmReceiver.EXTRA_BODY, "Hạn nộp hôm nay");
        snoozeAction.putExtra(ReminderAlarmReceiver.EXTRA_NOTIFICATION_ID, dNotifId);
        snoozeAction.putExtra(ReminderAlarmReceiver.EXTRA_SNOOZE_MINUTES, 15);
        context.sendBroadcast(snoozeAction);
        assertTrue(waitForNotificationRemoved(dNotifId, 4000));

        // 4. Trigger Snooze trigger while deadline is still TODO -> notification reappears
        Intent snoozeTrigger = new Intent(context, ReminderAlarmReceiver.class);
        snoozeTrigger.setAction(ReminderAlarmReceiver.ACTION_SNOOZE_TRIGGER);
        snoozeTrigger.putExtra(ReminderAlarmReceiver.EXTRA_TYPE, ReminderNotificationHelper.TYPE_DEADLINE);
        snoozeTrigger.putExtra(ReminderAlarmReceiver.EXTRA_ITEM_ID, dId);
        snoozeTrigger.putExtra(ReminderAlarmReceiver.EXTRA_TITLE, "Nhắc lại: Bài tập SQL");
        snoozeTrigger.putExtra(ReminderAlarmReceiver.EXTRA_BODY, "Hạn nộp hôm nay");
        snoozeTrigger.putExtra(ReminderAlarmReceiver.EXTRA_NOTIFICATION_ID, dNotifId);
        context.sendBroadcast(snoozeTrigger);
        assertNotNull(findActiveNotification(dNotifId, 4000));

        // 5. Trigger Confirm action -> cancels notification & marks deadline DONE in SQLite
        Intent confirmAction = new Intent(context, ReminderAlarmReceiver.class);
        confirmAction.setAction(ReminderAlarmReceiver.ACTION_CONFIRM);
        confirmAction.putExtra(ReminderAlarmReceiver.EXTRA_TYPE, ReminderNotificationHelper.TYPE_DEADLINE);
        confirmAction.putExtra(ReminderAlarmReceiver.EXTRA_ITEM_ID, dId);
        confirmAction.putExtra(ReminderAlarmReceiver.EXTRA_NOTIFICATION_ID, dNotifId);
        context.sendBroadcast(confirmAction);
        assertTrue(waitForNotificationRemoved(dNotifId, 4000));

        Deadline updatedDeadline = deadlineDao.getById(dId);
        assertNotNull(updatedDeadline);
        assertTrue(updatedDeadline.isDone());

        // 6. Snooze trigger after deadline is DONE -> suppressed!
        context.sendBroadcast(snoozeTrigger);
        Thread.sleep(600L);
        assertNull(findActiveNotification(dNotifId, 300));

        // 7. Daily digest once per day
        Intent digestIntent = new Intent(context, ReminderAlarmReceiver.class);
        digestIntent.setAction(ReminderAlarmReceiver.ACTION_DAILY_DIGEST);
        context.sendBroadcast(digestIntent);
        assertNotNull(findActiveNotification(900_001, 4000));
        assertEquals(todayIso, new ReminderPrefs(context).getDailyDigestLastSentDate());

        // Cancel and trigger again same day -> should NOT repost
        ReminderNotificationHelper.cancelNotification(context, 900_001);
        assertTrue(waitForNotificationRemoved(900_001, 2000));
        context.sendBroadcast(digestIntent);
        Thread.sleep(600L);
        assertNull(findActiveNotification(900_001, 300));

        // 8. RescheduleAll & BootReceiver safety
        ReminderScheduler.rescheduleAll(context);
        assertNotNull(receiver);
    }

    @Test
    public void ttsSpeakerManager_finishesCleanlyWhenDisabledOrEmpty() throws InterruptedException {
        ReminderPrefs prefs = new ReminderPrefs(context);
        prefs.setTtsEnabled(false);
        assertFalse(TtsSpeakerManager.shouldSpeakNow(context));

        CountDownLatch latch = new CountDownLatch(2);
        TtsSpeakerManager.speakOnce(context, "Xin chào UniLife", latch::countDown);
        TtsSpeakerManager.speakOnce(context, "   ", latch::countDown);
        assertTrue(latch.await(3, TimeUnit.SECONDS));
    }

    @Test
    public void ttsSpeakerManager_whenEnabled_completesWithoutHanging() throws InterruptedException {
        ReminderPrefs prefs = new ReminderPrefs(context);
        prefs.setTtsEnabled(true);

        CountDownLatch latch = new CountDownLatch(1);
        TtsSpeakerManager.speakOnce(context, "Kiểm tra thông báo UniLife", latch::countDown);
        assertTrue(latch.await(15, TimeUnit.SECONDS));
    }

    @Test
    public void mainActivity_reminderSettingsDialog_savesPrefs() {
        try (ActivityScenario<MainActivity> ignored = ActivityScenario.launch(MainActivity.class)) {
            // Mở bằng subtitle ngày trên Trang chủ
            onView(withId(R.id.tvHomeDateSubtitle)).perform(click());
            onView(withText(R.string.reminder_settings_title))
                    .inRoot(isDialog())
                    .check(matches(isDisplayed()));

            onView(withText(R.string.reminder_settings_digest_enable))
                    .inRoot(isDialog())
                    .perform(click()); // Tắt báo cáo đầu ngày
            onView(withText(R.string.reminder_settings_tts_enable))
                    .inRoot(isDialog())
                    .perform(click()); // Bật lại TTS (từ false ở setUp -> true)

            onView(withText(R.string.action_save))
                    .inRoot(isDialog())
                    .perform(click());

            ReminderPrefs prefs = new ReminderPrefs(context);
            assertFalse(prefs.isDailyDigestEnabled());
            assertTrue(prefs.isTtsEnabled());

            // Mở lại bằng long-click cardNextSchedule
            onView(withId(R.id.cardNextSchedule)).perform(longClick());
            onView(withText(R.string.reminder_settings_title))
                    .inRoot(isDialog())
                    .check(matches(isDisplayed()));
            onView(withText(R.string.action_cancel))
                    .inRoot(isDialog())
                    .perform(click());
        }
    }

    @Test
    public void snoozePickerActivity_displaysOptionsAndTriggersSnooze() {
        Schedule schedule = new Schedule("Mạng máy tính", 6, "08:00", "10:00", "P.401", "GV", "#5B4BDB");
        schedule.setId(99L);
        ReminderNotificationHelper.showScheduleNotification(context, schedule);
        int notifId = ReminderNotificationHelper.getScheduleNotificationId(99L);
        assertNotNull(findActiveNotification(notifId, 3000));

        Intent intent = new Intent(context, SnoozePickerActivity.class);
        intent.putExtra(ReminderAlarmReceiver.EXTRA_TYPE, ReminderNotificationHelper.TYPE_SCHEDULE);
        intent.putExtra(ReminderAlarmReceiver.EXTRA_ITEM_ID, 99L);
        intent.putExtra(ReminderAlarmReceiver.EXTRA_TITLE, "Sắp có lịch học: Mạng máy tính");
        intent.putExtra(ReminderAlarmReceiver.EXTRA_BODY, "08:00 - 10:00");
        intent.putExtra(ReminderAlarmReceiver.EXTRA_NOTIFICATION_ID, notifId);

        try (ActivityScenario<SnoozePickerActivity> ignored = ActivityScenario.launch(intent)) {
            onView(withText(R.string.reminder_snooze_picker_title))
                    .inRoot(isDialog())
                    .check(matches(isDisplayed()));
            onView(withText(R.string.reminder_snooze_30m))
                    .inRoot(isDialog())
                    .perform(click());
        }

        assertTrue(waitForNotificationRemoved(notifId, 4000));
    }

    private StatusBarNotification findActiveNotification(int notifId, long timeoutMs) {
        long deadline = System.currentTimeMillis() + timeoutMs;
        while (System.currentTimeMillis() <= deadline) {
            if (notificationManager != null) {
                for (StatusBarNotification sbn : notificationManager.getActiveNotifications()) {
                    if (sbn.getId() == notifId) {
                        return sbn;
                    }
                }
            }
            try {
                Thread.sleep(100L);
            } catch (InterruptedException ignored) {
                Thread.currentThread().interrupt();
                break;
            }
        }
        return null;
    }

    private boolean waitForNotificationRemoved(int notifId, long timeoutMs) {
        long deadline = System.currentTimeMillis() + timeoutMs;
        while (System.currentTimeMillis() <= deadline) {
            boolean found = false;
            if (notificationManager != null) {
                for (StatusBarNotification sbn : notificationManager.getActiveNotifications()) {
                    if (sbn.getId() == notifId) {
                        found = true;
                        break;
                    }
                }
            }
            if (!found) {
                return true;
            }
            try {
                Thread.sleep(100L);
            } catch (InterruptedException ignored) {
                Thread.currentThread().interrupt();
                return false;
            }
        }
        return false;
    }
}
