package com.unilife.app.reminder;

import com.unilife.app.model.Deadline;
import com.unilife.app.model.Schedule;
import com.unilife.app.utils.DateTimeUtils;

import org.junit.Test;

import java.util.Calendar;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Unit test cho {@link ReminderTimeCalculator}:
 * - 3 ca nhắc lịch học (Sáng/Chiều/Tối + qua tuần mới)
 * - Nhắc deadline theo 3 mức ưu tiên (HIGH/MEDIUM/LOW)
 * - Báo cáo đầu ngày (trước/sau giờ gửi, đã gửi hôm nay)
 * - Khung giờ yên tĩnh 22:00 – 06:30 (UTC+7)
 */
public class ReminderTimeCalculatorTest {

    private static long vnMillis(int year, int month1Based, int day, int hour, int minute) {
        Calendar cal = Calendar.getInstance(DateTimeUtils.VN_TIME_ZONE);
        cal.set(year, month1Based - 1, day, hour, minute, 0);
        cal.set(Calendar.MILLISECOND, 0);
        return cal.getTimeInMillis();
    }

    @Test
    public void dayOfWeekMapping_convertsBetweenUniLifeAndCalendar() {
        assertEquals(Calendar.MONDAY, ReminderTimeCalculator.toCalendarDayOfWeek(2));
        assertEquals(Calendar.SATURDAY, ReminderTimeCalculator.toCalendarDayOfWeek(7));
        assertEquals(Calendar.SUNDAY, ReminderTimeCalculator.toCalendarDayOfWeek(8));
        assertEquals(Calendar.MONDAY, ReminderTimeCalculator.toCalendarDayOfWeek(99));

        assertEquals(2, ReminderTimeCalculator.toUniLifeDayOfWeek(Calendar.MONDAY));
        assertEquals(7, ReminderTimeCalculator.toUniLifeDayOfWeek(Calendar.SATURDAY));
        assertEquals(8, ReminderTimeCalculator.toUniLifeDayOfWeek(Calendar.SUNDAY));
    }

    @Test
    public void computeNextScheduleReminder_morningClass_schedulesEveningBeforeAt2000() {
        // Thứ Hai 07:30 -> nhắc Chủ Nhật 20:00
        Schedule mondayMorning = new Schedule("Giải tích", 2, "07:30", "09:30", "P.101", "GV A", "#5B4BDB");
        // Thứ Bảy 2026-12-19 10:00 -> Chủ Nhật 2026-12-20 20:00
        long nowSat = vnMillis(2026, 12, 19, 10, 0);
        long expectedSun20 = vnMillis(2026, 12, 20, 20, 0);
        assertEquals(expectedSun20, ReminderTimeCalculator.computeNextScheduleReminderMillis(mondayMorning, nowSat));

        // Chủ Nhật 2026-12-20 20:00 (đúng giờ nhắc) -> đẩy sang Chủ Nhật tuần sau 2026-12-27 20:00
        long expectedNextSun20 = vnMillis(2026, 12, 27, 20, 0);
        assertEquals(expectedNextSun20, ReminderTimeCalculator.computeNextScheduleReminderMillis(mondayMorning, expectedSun20));
    }

    @Test
    public void computeNextScheduleReminder_afternoonClass_schedulesSameDayAt1130() {
        // Thứ Sáu (6) 13:00 -> 11:30 Thứ Sáu cùng ngày
        Schedule fridayAfternoon = new Schedule("Android", 6, "13:00", "15:00", "P.606", "GV B", "#10B981");
        // Thứ Sáu 2026-12-18 09:00 -> 2026-12-18 11:30
        long nowFriMorning = vnMillis(2026, 12, 18, 9, 0);
        long expectedFri1130 = vnMillis(2026, 12, 18, 11, 30);
        assertEquals(expectedFri1130, ReminderTimeCalculator.computeNextScheduleReminderMillis(fridayAfternoon, nowFriMorning));

        // Thứ Sáu 2026-12-18 12:00 (đã qua 11:30) -> Thứ Sáu tuần sau 2026-12-25 11:30
        long nowFriNoon = vnMillis(2026, 12, 18, 12, 0);
        long expectedNextFri1130 = vnMillis(2026, 12, 25, 11, 30);
        assertEquals(expectedNextFri1130, ReminderTimeCalculator.computeNextScheduleReminderMillis(fridayAfternoon, nowFriNoon));
    }

    @Test
    public void computeNextScheduleReminder_eveningClass_schedules45MinutesBeforeAndClampsAt2130() {
        // Ca tối 17:30 -> nhắc 16:45 cùng ngày
        Schedule eveningEarly = new Schedule("Anh văn", 6, "17:30", "19:30", "P.202", "GV C", "#3B82F6");
        long nowFri = vnMillis(2026, 12, 18, 15, 0);
        assertEquals(vnMillis(2026, 12, 18, 16, 45),
                ReminderTimeCalculator.computeNextScheduleReminderMillis(eveningEarly, nowFri));

        // Ca muộn 23:00 -> trừ 45p là 22:15 nhưng phải kẹp tối đa 21:30
        Schedule lateNight = new Schedule("Tự học", 6, "23:00", "23:50", "", "", "#F59E0B");
        assertEquals(vnMillis(2026, 12, 18, 21, 30),
                ReminderTimeCalculator.computeNextScheduleReminderMillis(lateNight, nowFri));
    }

    @Test
    public void computeNextScheduleReminder_nullOrDeleted_returnsMinusOne() {
        assertEquals(-1L, ReminderTimeCalculator.computeNextScheduleReminderMillis(null, System.currentTimeMillis()));

        Schedule deleted = new Schedule("Môn đã xóa", 6, "08:00", "10:00", "", "", "#5B4BDB");
        deleted.setIsDeleted(1);
        assertEquals(-1L, ReminderTimeCalculator.computeNextScheduleReminderMillis(deleted, System.currentTimeMillis()));
    }

    @Test
    public void computeDeadlineReminderTimes_respectsPriorityAndFiltersPastSlots() {
        long now = vnMillis(2026, 12, 18, 10, 0); // 18/12 10:00

        // HIGH -> 08:00 các ngày T-3 (19/12), T-2 (20/12), T-1 (21/12) cho dueDate 2026-12-22
        Deadline high = new Deadline("Báo cáo cuối kỳ", "Android", "2026-12-22",
                Deadline.PRIORITY_HIGH, Deadline.STATUS_TODO, "");
        List<Long> highTimes = ReminderTimeCalculator.computeDeadlineReminderTimes(high, now);
        assertEquals(3, highTimes.size());
        assertEquals(vnMillis(2026, 12, 19, 8, 0), highTimes.get(0).longValue());
        assertEquals(vnMillis(2026, 12, 20, 8, 0), highTimes.get(1).longValue());
        assertEquals(vnMillis(2026, 12, 21, 8, 0), highTimes.get(2).longValue());

        // MEDIUM -> 08:00 T-1 và 07:30 T; nếu T = 19/12 và now = 18/12 10:00 -> còn 18/12 08:00 (quá khứ, bỏ) và 19/12 07:30
        Deadline medium = new Deadline("Bài tập lab", "CSDL", "2026-12-19",
                Deadline.PRIORITY_MEDIUM, Deadline.STATUS_TODO, "");
        List<Long> mediumTimes = ReminderTimeCalculator.computeDeadlineReminderTimes(medium, now);
        assertEquals(1, mediumTimes.size());
        assertEquals(vnMillis(2026, 12, 19, 7, 30), mediumTimes.get(0).longValue());

        // MEDIUM đủ cả 2 slot khi dueDate 2026-12-20
        Deadline mediumFuture = new Deadline("Bài tập lab 2", "CSDL", "2026-12-20",
                Deadline.PRIORITY_MEDIUM, Deadline.STATUS_TODO, "");
        List<Long> mediumFutureTimes = ReminderTimeCalculator.computeDeadlineReminderTimes(mediumFuture, now);
        assertEquals(2, mediumFutureTimes.size());
        assertEquals(vnMillis(2026, 12, 19, 8, 0), mediumFutureTimes.get(0).longValue());
        assertEquals(vnMillis(2026, 12, 20, 7, 30), mediumFutureTimes.get(1).longValue());

        // LOW -> 07:30 ngày T
        Deadline low = new Deadline("Đọc tài liệu", "Tin học", "2026-12-20",
                Deadline.PRIORITY_LOW, Deadline.STATUS_TODO, "");
        List<Long> lowTimes = ReminderTimeCalculator.computeDeadlineReminderTimes(low, now);
        assertEquals(1, lowTimes.size());
        assertEquals(vnMillis(2026, 12, 20, 7, 30), lowTimes.get(0).longValue());
    }

    @Test
    public void computeDeadlineReminderTimes_doneDeletedOrInvalidDate_returnsEmpty() {
        long now = vnMillis(2026, 12, 18, 10, 0);

        Deadline done = new Deadline("Đã xong", "Android", "2026-12-25",
                Deadline.PRIORITY_HIGH, Deadline.STATUS_DONE, "");
        assertTrue(ReminderTimeCalculator.computeDeadlineReminderTimes(done, now).isEmpty());

        Deadline deleted = new Deadline("Đã xóa", "Android", "2026-12-25",
                Deadline.PRIORITY_HIGH, Deadline.STATUS_TODO, "");
        deleted.setIsDeleted(1);
        assertTrue(ReminderTimeCalculator.computeDeadlineReminderTimes(deleted, now).isEmpty());

        Deadline badDate = new Deadline("Sai ngày", "Android", "25/12/2026",
                Deadline.PRIORITY_HIGH, Deadline.STATUS_TODO, "");
        assertTrue(ReminderTimeCalculator.computeDeadlineReminderTimes(badDate, now).isEmpty());

        assertTrue(ReminderTimeCalculator.computeDeadlineReminderTimes(null, now).isEmpty());
    }

    @Test
    public void computeNextDailyDigestMillis_handlesBeforeAfterAndAlreadySentToday() {
        long morning0530 = vnMillis(2026, 12, 18, 5, 30);
        // Chưa tới 06:00 và chưa gửi hôm nay -> 06:00 hôm nay
        assertEquals(vnMillis(2026, 12, 18, 6, 0),
                ReminderTimeCalculator.computeNextDailyDigestMillis(6, 0, "", morning0530));

        // Chưa tới 06:00 nhưng đã gửi hôm nay -> 06:00 ngày mai
        assertEquals(vnMillis(2026, 12, 19, 6, 0),
                ReminderTimeCalculator.computeNextDailyDigestMillis(6, 0, "2026-12-18", morning0530));

        // Đã qua 06:00 -> 06:00 ngày mai
        long morning0615 = vnMillis(2026, 12, 18, 6, 15);
        assertEquals(vnMillis(2026, 12, 19, 6, 0),
                ReminderTimeCalculator.computeNextDailyDigestMillis(6, 0, "2026-12-17", morning0615));
    }

    @Test
    public void isQuietHours_checks2200To0630Boundaries() {
        assertFalse(ReminderTimeCalculator.isQuietHours(vnMillis(2026, 12, 18, 21, 59)));
        assertTrue(ReminderTimeCalculator.isQuietHours(vnMillis(2026, 12, 18, 22, 0)));
        assertTrue(ReminderTimeCalculator.isQuietHours(vnMillis(2026, 12, 18, 23, 59)));
        assertTrue(ReminderTimeCalculator.isQuietHours(vnMillis(2026, 12, 19, 0, 0)));
        assertTrue(ReminderTimeCalculator.isQuietHours(vnMillis(2026, 12, 19, 6, 29)));
        assertFalse(ReminderTimeCalculator.isQuietHours(vnMillis(2026, 12, 19, 6, 30)));
        assertFalse(ReminderTimeCalculator.isQuietHours(vnMillis(2026, 12, 19, 14, 0)));
    }

    @Test
    public void todayHelpers_returnVnIsoDateAndUniLifeDay() {
        // 2026-12-18 là Thứ Sáu (6), 2026-12-20 là Chủ Nhật (8)
        assertEquals("2026-12-18", ReminderTimeCalculator.getTodayIsoDate(vnMillis(2026, 12, 18, 16, 0)));
        assertEquals(6, ReminderTimeCalculator.getTodayUniLifeDayOfWeek(vnMillis(2026, 12, 18, 16, 0)));
        assertEquals(8, ReminderTimeCalculator.getTodayUniLifeDayOfWeek(vnMillis(2026, 12, 20, 16, 0)));
    }
}
