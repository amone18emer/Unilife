package com.unilife.app.reminder;

import com.unilife.app.model.Deadline;
import com.unilife.app.model.Schedule;
import com.unilife.app.utils.DateTimeUtils;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Tính toán thời điểm nhắc lịch học, deadline, báo cáo đầu ngày và khung giờ yên tĩnh (UTC+7).
 */
public final class ReminderTimeCalculator {

    private static final int MORNING_CUTOFF_MINUTES = 12 * 60;      // 12:00
    private static final int EVENING_START_MINUTES = 17 * 60 + 30;  // 17:30
    private static final int EVENING_LEAD_MINUTES = 45;
    private static final int MAX_NIGHT_REMINDER_MINUTES = 21 * 60 + 30; // 21:30

    private static final int QUIET_START_MINUTES = 22 * 60;         // 22:00
    private static final int QUIET_END_MINUTES = 6 * 60 + 30;       // 06:30

    private ReminderTimeCalculator() {
    }

    /**
     * Chuyển đổi {@code dayOfWeek} theo quy ước UniLife (2=Thứ Hai .. 8=Chủ Nhật) sang {@link Calendar}.
     */
    public static int toCalendarDayOfWeek(int unilifeDayOfWeek) {
        if (unilifeDayOfWeek == 8) {
            return Calendar.SUNDAY;
        }
        if (unilifeDayOfWeek >= 2 && unilifeDayOfWeek <= 7) {
            return unilifeDayOfWeek; // Calendar.MONDAY=2 .. Calendar.SATURDAY=7
        }
        return Calendar.MONDAY;
    }

    /**
     * Chuyển đổi {@link Calendar#DAY_OF_WEEK} sang quy ước UniLife (2..8).
     */
    public static int toUniLifeDayOfWeek(int calendarDayOfWeek) {
        return calendarDayOfWeek == Calendar.SUNDAY ? 8 : calendarDayOfWeek;
    }

    /**
     * Tính thời điểm nhắc tiếp theo (epoch ms) cho một môn học theo 3 ca:
     * - Ca sáng (&lt; 12:00): 20:00 tối hôm trước (xử lý Thứ Hai -&gt; tối Chủ Nhật).
     * - Ca chiều (12:00–17:29): 11:30 trưa cùng ngày.
     * - Ca tối (&gt;= 17:30): trước 45 phút (kẹp tối đa 21:30 để không báo khuya).
     */
    public static long computeNextScheduleReminderMillis(Schedule schedule, long nowMillis) {
        if (schedule == null || schedule.isDeleted()) {
            return -1L;
        }
        int[] startParts = DateTimeUtils.parseTimeParts(schedule.getStartTime(), 7, 0);
        int startMinutes = startParts[0] * 60 + startParts[1];

        int reminderUniLifeDay = schedule.getDayOfWeek();
        int reminderHour;
        int reminderMinute;

        if (startMinutes < MORNING_CUTOFF_MINUTES) {
            // Ca sáng -> 20:00 tối hôm trước
            reminderUniLifeDay = (schedule.getDayOfWeek() == 2) ? 8 : (schedule.getDayOfWeek() - 1);
            reminderHour = 20;
            reminderMinute = 0;
        } else if (startMinutes < EVENING_START_MINUTES) {
            // Ca chiều -> 11:30 trưa cùng ngày
            reminderHour = 11;
            reminderMinute = 30;
        } else {
            // Ca tối / chiều muộn -> trước 45 phút, không vượt quá 21:30
            int targetMinutes = Math.min(startMinutes - EVENING_LEAD_MINUTES, MAX_NIGHT_REMINDER_MINUTES);
            targetMinutes = Math.max(0, targetMinutes);
            reminderHour = targetMinutes / 60;
            reminderMinute = targetMinutes % 60;
        }

        Calendar cal = Calendar.getInstance(DateTimeUtils.VN_TIME_ZONE);
        cal.setTimeInMillis(nowMillis);
        cal.set(Calendar.DAY_OF_WEEK, toCalendarDayOfWeek(reminderUniLifeDay));
        cal.set(Calendar.HOUR_OF_DAY, reminderHour);
        cal.set(Calendar.MINUTE, reminderMinute);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);

        if (cal.getTimeInMillis() <= nowMillis) {
            cal.add(Calendar.WEEK_OF_YEAR, 1);
        }
        return cal.getTimeInMillis();
    }

    /**
     * Tính danh sách thời điểm nhắc (epoch ms) cho bài tập chưa hoàn thành theo mức ưu tiên:
     * - HIGH: 08:00 các ngày T-3, T-2, T-1.
     * - MEDIUM: 08:00 ngày T-1 và 07:30 ngày T.
     * - LOW: 07:30 ngày T.
     */
    public static List<Long> computeDeadlineReminderTimes(Deadline deadline, long nowMillis) {
        List<Long> triggers = new ArrayList<>();
        if (deadline == null || deadline.isDeleted() || deadline.isDone()) {
            return triggers;
        }
        Date dueDate = parseIsoDate(deadline.getDueDate());
        if (dueDate == null) {
            return triggers;
        }

        String priority = deadline.getPriority();
        if (Deadline.PRIORITY_HIGH.equals(priority)) {
            addIfFuture(triggers, buildDeadlineSlot(dueDate, -3, 8, 0), nowMillis);
            addIfFuture(triggers, buildDeadlineSlot(dueDate, -2, 8, 0), nowMillis);
            addIfFuture(triggers, buildDeadlineSlot(dueDate, -1, 8, 0), nowMillis);
        } else if (Deadline.PRIORITY_MEDIUM.equals(priority)) {
            addIfFuture(triggers, buildDeadlineSlot(dueDate, -1, 8, 0), nowMillis);
            addIfFuture(triggers, buildDeadlineSlot(dueDate, 0, 7, 30), nowMillis);
        } else {
            addIfFuture(triggers, buildDeadlineSlot(dueDate, 0, 7, 30), nowMillis);
        }
        return triggers;
    }

    /**
     * Tính thời điểm chạy Báo cáo đầu ngày tiếp theo (mỗi ngày 1 lần).
     */
    public static long computeNextDailyDigestMillis(
            int hour, int minute, String lastSentIsoDate, long nowMillis) {
        Calendar cal = Calendar.getInstance(DateTimeUtils.VN_TIME_ZONE);
        cal.setTimeInMillis(nowMillis);
        String todayIso = formatIsoDate(cal);

        cal.set(Calendar.HOUR_OF_DAY, hour);
        cal.set(Calendar.MINUTE, minute);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);

        if (cal.getTimeInMillis() <= nowMillis || todayIso.equals(lastSentIsoDate)) {
            cal.add(Calendar.DAY_OF_YEAR, 1);
        }
        return cal.getTimeInMillis();
    }

    /**
     * Kiểm tra thời điểm hiện tại có nằm trong khung giờ yên tĩnh (22:00 – 06:30) hay không.
     */
    public static boolean isQuietHours(long nowMillis) {
        Calendar cal = Calendar.getInstance(DateTimeUtils.VN_TIME_ZONE);
        cal.setTimeInMillis(nowMillis);
        int minutes = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE);
        return minutes >= QUIET_START_MINUTES || minutes < QUIET_END_MINUTES;
    }

    public static String getTodayIsoDate(long nowMillis) {
        Calendar cal = Calendar.getInstance(DateTimeUtils.VN_TIME_ZONE);
        cal.setTimeInMillis(nowMillis);
        return formatIsoDate(cal);
    }

    public static int getTodayUniLifeDayOfWeek(long nowMillis) {
        Calendar cal = Calendar.getInstance(DateTimeUtils.VN_TIME_ZONE);
        cal.setTimeInMillis(nowMillis);
        return toUniLifeDayOfWeek(cal.get(Calendar.DAY_OF_WEEK));
    }

    private static long buildDeadlineSlot(Date dueDate, int dayOffset, int hour, int minute) {
        Calendar cal = Calendar.getInstance(DateTimeUtils.VN_TIME_ZONE);
        cal.setTime(dueDate);
        cal.add(Calendar.DAY_OF_YEAR, dayOffset);
        cal.set(Calendar.HOUR_OF_DAY, hour);
        cal.set(Calendar.MINUTE, minute);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        return cal.getTimeInMillis();
    }

    private static void addIfFuture(List<Long> list, long candidateMillis, long nowMillis) {
        if (candidateMillis > nowMillis) {
            list.add(candidateMillis);
        }
    }

    private static Date parseIsoDate(String isoDate) {
        if (isoDate == null || isoDate.trim().isEmpty()) {
            return null;
        }
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        sdf.setTimeZone(DateTimeUtils.VN_TIME_ZONE);
        sdf.setLenient(false);
        try {
            return sdf.parse(isoDate.trim());
        } catch (ParseException e) {
            return null;
        }
    }

    private static String formatIsoDate(Calendar cal) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        sdf.setTimeZone(DateTimeUtils.VN_TIME_ZONE);
        return sdf.format(cal.getTime());
    }
}
