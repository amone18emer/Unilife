package com.unilife.app.utils;

import org.junit.Test;

import java.util.Calendar;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Unit test kiểm chứng chuẩn ngày giờ và quy tắc BR-05.
 */
public class DateTimeUtilsTest {

    @Test
    public void formatDisplayDate_convertsIsoToVietnameseFormat() {
        assertEquals("15/12/2026", DateTimeUtils.formatDisplayDate("2026-12-15"));
        assertEquals("08/12/2026", DateTimeUtils.formatDisplayDate("2026-12-08"));
    }

    @Test
    public void isEndTimeAfterStartTime_checksBr05() {
        assertTrue(DateTimeUtils.isEndTimeAfterStartTime("09:00", "11:00"));
        assertTrue(DateTimeUtils.isEndTimeAfterStartTime("11:30", "13:00"));
        assertFalse(DateTimeUtils.isEndTimeAfterStartTime("11:00", "11:00"));
        assertFalse(DateTimeUtils.isEndTimeAfterStartTime("11:00", "09:00"));
    }

    @Test
    public void toUniLifeDayOfWeek_mapsSundayToEight() {
        assertEquals(2, DateTimeUtils.toUniLifeDayOfWeek(Calendar.MONDAY));
        assertEquals(6, DateTimeUtils.toUniLifeDayOfWeek(Calendar.FRIDAY));
        assertEquals(8, DateTimeUtils.toUniLifeDayOfWeek(Calendar.SUNDAY));
    }
}
