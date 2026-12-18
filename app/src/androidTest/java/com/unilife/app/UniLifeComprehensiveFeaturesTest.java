package com.unilife.app;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.os.SystemClock;
import android.view.View;
import android.widget.TimePicker;

import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.espresso.UiController;
import androidx.test.espresso.ViewAction;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.unilife.app.activity.DeadlineActivity;
import com.unilife.app.activity.GpaActivity;
import com.unilife.app.activity.MainActivity;
import com.unilife.app.activity.NoteActivity;
import com.unilife.app.activity.ScheduleActivity;
import com.unilife.app.activity.SyncActivity;
import com.unilife.app.database.DeadlineDao;
import com.unilife.app.database.GradeDao;
import com.unilife.app.database.NoteChecklistDao;
import com.unilife.app.database.NoteDao;
import com.unilife.app.database.ScheduleDao;
import com.unilife.app.database.UniLifeDbHelper;
import com.unilife.app.model.BaseSyncModel;
import com.unilife.app.model.Deadline;
import com.unilife.app.model.Grade;
import com.unilife.app.model.Note;
import com.unilife.app.model.NoteChecklist;
import com.unilife.app.model.Schedule;

import org.hamcrest.Matcher;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.Collections;
import java.util.List;

import static androidx.test.espresso.Espresso.onData;
import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.replaceText;
import static androidx.test.espresso.action.ViewActions.scrollTo;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.RootMatchers.isDialog;
import static androidx.test.espresso.matcher.RootMatchers.isPlatformPopup;
import static androidx.test.espresso.matcher.ViewMatchers.isAssignableFrom;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.anything;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/**
 * Bộ kiểm thử đầy đủ toàn bộ chức năng, quy tắc nghiệp vụ (BR-01..BR-08),
 * yêu cầu phi chức năng (NFR-02/04/05/06/07/11), đặc tính hệ thống (SF-01..05) và LG-02.
 */
@RunWith(AndroidJUnit4.class)
public class UniLifeComprehensiveFeaturesTest {

    private Context context;

    @Before
    public void setUp() {
        context = ApplicationProvider.getApplicationContext();
        UniLifeTestHelper.resetAppState(context);
    }

    @Test
    public void testMainDashboardAllShortcutsAndBr03WrapAround_FR01_BR03() {
        ScheduleDao scheduleDao = new ScheduleDao(context);
        assertNull(scheduleDao.getNextSchedule(6, "08:30"));

        scheduleDao.insert(new Schedule("Lập trình Android", 6, "09:00", "11:00",
                "P.606", "Thầy Nam", "#5B4BDB"));
        scheduleDao.insert(new Schedule("Xác suất thống kê", 6, "13:00", "15:00",
                "P.302", "Cô Lan", "#10B981"));
        scheduleDao.insert(new Schedule("Cấu trúc dữ liệu", 2, "07:30", "09:30",
                "P.201", "Thầy Hùng", "#3B82F6"));

        // Hôm nay còn tiết
        Schedule fridayMorning = scheduleDao.getNextSchedule(6, "08:30");
        assertNotNull(fridayMorning);
        assertEquals("Lập trình Android", fridayMorning.getSubjectName());

        // Hôm nay hết tiết -> vòng sang Thứ 2
        Schedule afterFriday = scheduleDao.getNextSchedule(6, "16:00");
        assertNotNull(afterFriday);
        assertEquals("Cấu trúc dữ liệu", afterFriday.getSubjectName());
        assertEquals(2, afterFriday.getDayOfWeek());

        // Chủ nhật -> vòng sang Thứ 2
        Schedule sundayWrap = scheduleDao.getNextSchedule(8, "20:00");
        assertNotNull(sundayWrap);
        assertEquals("Cấu trúc dữ liệu", sundayWrap.getSubjectName());

        try (ActivityScenario<MainActivity> ignored = ActivityScenario.launch(MainActivity.class)) {
            onView(withId(R.id.cardNextSchedule)).perform(click());
            onView(withId(R.id.btnAddSchedule)).check(matches(isDisplayed()));
            onView(withId(R.id.navTabHome)).perform(click());

            onView(withId(R.id.cardUtilSchedule)).perform(scrollTo(), click());
            onView(withId(R.id.btnAddSchedule)).check(matches(isDisplayed()));
            onView(withId(R.id.navTabHome)).perform(click());

            onView(withId(R.id.cardUtilDeadline)).perform(scrollTo(), click());
            onView(withId(R.id.btnAddDeadline)).check(matches(isDisplayed()));
            onView(withId(R.id.navTabHome)).perform(click());

            onView(withId(R.id.cardUtilNote)).perform(scrollTo(), click());
            onView(withId(R.id.btnAddNote)).check(matches(isDisplayed()));
            onView(withId(R.id.navTabHome)).perform(click());

            onView(withId(R.id.cardUtilGpa)).perform(scrollTo(), click());
            onView(withId(R.id.btnAddGrade)).check(matches(isDisplayed()));
            onView(withId(R.id.btnGpaBack)).perform(click());

            onView(withId(R.id.tvHomeSeeAllDeadlines)).perform(scrollTo(), click());
            onView(withId(R.id.btnAddDeadline)).check(matches(isDisplayed()));
            onView(withId(R.id.navTabHome)).perform(click());

            onView(withId(R.id.tvHomeSeeAllNotes)).perform(scrollTo(), click());
            onView(withId(R.id.btnAddNote)).check(matches(isDisplayed()));
        }
    }

    @Test
    public void testScheduleDayTabsSortingTimeValidationAndCancelDelete_FR02_BR05_NFR06() {
        try (ActivityScenario<ScheduleActivity> ignored = ActivityScenario.launch(ScheduleActivity.class)) {
            // Chuyển qua từng thứ trong tuần (T2..CN)
            int[] dayTabIds = {
                    R.id.tabDayMon, R.id.tabDayTue, R.id.tabDayWed, R.id.tabDayThu,
                    R.id.tabDayFri, R.id.tabDaySat, R.id.tabDaySun
            };
            for (int tabId : dayTabIds) {
                onView(withId(tabId)).perform(click());
                onView(withId(R.id.emptyViewSchedule)).check(matches(isDisplayed()));
            }

            // Chọn Thứ tư (T4), kiểm tra lỗi end_time <= start_time qua TimePickerDialog (BR-05)
            onView(withId(R.id.tabDayWed)).perform(click());
            onView(withId(R.id.btnAddSchedule)).perform(click());
            onView(withId(R.id.edtScheduleSubject)).inRoot(isDialog())
                    .perform(replaceText("Hệ điều hành"), closeSoftKeyboard());

            onView(withId(R.id.edtScheduleStartTime)).inRoot(isDialog()).perform(click());
            onView(isAssignableFrom(TimePicker.class)).inRoot(isDialog()).perform(setTime(11, 0));
            onView(withId(android.R.id.button1)).inRoot(isDialog()).perform(click());

            onView(withId(R.id.edtScheduleEndTime)).inRoot(isDialog()).perform(click());
            onView(isAssignableFrom(TimePicker.class)).inRoot(isDialog()).perform(setTime(9, 0));
            onView(withId(android.R.id.button1)).inRoot(isDialog()).perform(click());

            onView(withId(android.R.id.button1)).inRoot(isDialog()).perform(click());
            onView(withId(R.id.edtScheduleEndTime)).inRoot(isDialog())
                    .check(matches(UniLifeTestHelper.hasErrorText(
                            context.getString(R.string.schedule_error_end_time))));

            // Sửa lại giờ kết thúc hợp lệ 12:30, chọn màu khác và lưu
            onView(withId(R.id.edtScheduleEndTime)).inRoot(isDialog()).perform(click());
            onView(isAssignableFrom(TimePicker.class)).inRoot(isDialog()).perform(setTime(12, 30));
            onView(withId(android.R.id.button1)).inRoot(isDialog()).perform(click());
            onView(withId(R.id.llScheduleColorPicker)).inRoot(isDialog()).perform(clickChildAt(1));
            onView(withId(android.R.id.button1)).inRoot(isDialog()).perform(click());

            // Thêm tiết sớm hơn (07:30 - 09:30) và xác minh sắp xếp tăng dần theo giờ bắt đầu (FR-02.1)
            onView(withId(R.id.btnAddSchedule)).perform(click());
            onView(withId(R.id.edtScheduleSubject)).inRoot(isDialog())
                    .perform(replaceText("Mạng máy tính"), closeSoftKeyboard());
            onView(withId(R.id.edtScheduleStartTime)).inRoot(isDialog()).perform(click());
            onView(isAssignableFrom(TimePicker.class)).inRoot(isDialog()).perform(setTime(7, 30));
            onView(withId(android.R.id.button1)).inRoot(isDialog()).perform(click());
            onView(withId(R.id.edtScheduleEndTime)).inRoot(isDialog()).perform(click());
            onView(isAssignableFrom(TimePicker.class)).inRoot(isDialog()).perform(setTime(9, 30));
            onView(withId(android.R.id.button1)).inRoot(isDialog()).perform(click());
            onView(withId(android.R.id.button1)).inRoot(isDialog()).perform(click());

            onData(anything()).inAdapterView(withId(R.id.lvSchedules)).atPosition(0)
                    .onChildView(withId(R.id.tvScheduleSubject))
                    .check(matches(withText("Mạng máy tính")));
            onData(anything()).inAdapterView(withId(R.id.lvSchedules)).atPosition(1)
                    .onChildView(withId(R.id.tvScheduleSubject))
                    .check(matches(withText("Hệ điều hành")));

            // Hủy xóa trên AlertDialog -> dữ liệu vẫn còn nguyên (NFR-06)
            onData(anything()).inAdapterView(withId(R.id.lvSchedules)).atPosition(0)
                    .perform(UniLifeTestHelper.clickChildViewWithId(R.id.btnScheduleDelete));
            onView(withId(android.R.id.button2)).inRoot(isDialog()).perform(click());
            onData(anything()).inAdapterView(withId(R.id.lvSchedules)).atPosition(0)
                    .onChildView(withId(R.id.tvScheduleSubject))
                    .check(matches(withText("Mạng máy tính")));
        }
    }

    @Test
    public void testDeadlineEditFiltersPrioritySubjectAndDoingTab_FR03_FR07() {
        ScheduleDao scheduleDao = new ScheduleDao(context);
        scheduleDao.insert(new Schedule("Lập trình Android", 2, "07:00", "09:00", "P.606", "", "#5B4BDB"));
        scheduleDao.insert(new Schedule("Xác suất thống kê", 3, "09:00", "11:00", "P.302", "", "#10B981"));

        try (ActivityScenario<DeadlineActivity> ignored = ActivityScenario.launch(DeadlineActivity.class)) {
            // Kiểm tra lỗi bỏ trống tiêu đề (SF-01)
            onView(withId(R.id.btnAddDeadline)).perform(click());
            onView(withId(android.R.id.button1)).inRoot(isDialog()).perform(click());
            onView(withId(R.id.edtDeadlineTitle)).inRoot(isDialog())
                    .check(matches(UniLifeTestHelper.hasErrorText(
                            context.getString(R.string.deadline_error_title_empty))));

            // Thêm Deadline 1: TODO, HIGH, Android
            onView(withId(R.id.edtDeadlineTitle)).inRoot(isDialog())
                    .perform(replaceText("Báo cáo Android"), closeSoftKeyboard());
            onView(withId(R.id.actvDeadlineSubject)).inRoot(isDialog())
                    .perform(replaceText("Lập trình Android"), closeSoftKeyboard());
            onView(withId(R.id.spnDeadlinePriority)).inRoot(isDialog()).perform(click());
            onData(allOf(is(instanceOf(String.class)), is(context.getString(R.string.deadline_priority_high))))
                    .inRoot(isPlatformPopup()).perform(click());
            onView(withId(android.R.id.button1)).inRoot(isDialog()).perform(click());

            // Thêm Deadline 2: DOING, MEDIUM, Xác suất thống kê
            onView(withId(R.id.btnAddDeadline)).perform(click());
            onView(withId(R.id.edtDeadlineTitle)).inRoot(isDialog())
                    .perform(replaceText("Bài tập Xác suất"), closeSoftKeyboard());
            onView(withId(R.id.actvDeadlineSubject)).inRoot(isDialog())
                    .perform(replaceText("Xác suất thống kê"), closeSoftKeyboard());
            onView(withId(R.id.spnDeadlineStatus)).inRoot(isDialog()).perform(click());
            onData(allOf(is(instanceOf(String.class)), is(context.getString(R.string.deadline_status_doing))))
                    .inRoot(isPlatformPopup()).perform(click());
            onView(withId(android.R.id.button1)).inRoot(isDialog()).perform(click());

            // Kiểm tra tab Đang làm (FR-03.2)
            onView(withId(R.id.tabStatusDoing)).perform(click());
            onData(anything()).inAdapterView(withId(R.id.lvDeadlines)).atPosition(0)
                    .onChildView(withId(R.id.tvDeadlineTitle))
                    .check(matches(withText("Bài tập Xác suất")));

            // Chuyển sang tab Chưa xong để chỉnh sửa "Báo cáo Android" (ưu tiên Cao)
            onView(withId(R.id.tabStatusTodo)).perform(click());
            onData(anything()).inAdapterView(withId(R.id.lvDeadlines)).atPosition(0).perform(click());
            onView(withId(R.id.edtDeadlineTitle)).inRoot(isDialog())
                    .perform(replaceText("Báo cáo Android v2"), closeSoftKeyboard());
            onView(withId(android.R.id.button1)).inRoot(isDialog()).perform(click());
            onData(anything()).inAdapterView(withId(R.id.lvDeadlines)).atPosition(0)
                    .onChildView(withId(R.id.tvDeadlineTitle))
                    .check(matches(withText("Báo cáo Android v2")));

            onView(withId(R.id.tabStatusAll)).perform(click());

            // Lọc theo độ ưu tiên Cao (FR-03.2)
            onView(withId(R.id.btnFilterDeadlines)).perform(click());
            onView(withText(R.string.deadline_filter_priority_menu)).inRoot(isPlatformPopup()).perform(click());
            onView(withText(R.string.deadline_priority_high)).inRoot(isPlatformPopup()).perform(click());
            onView(withId(R.id.llActiveDeadlineFilter)).check(matches(isDisplayed()));
            onView(withId(R.id.tvActiveDeadlineFilter)).check(matches(withText(containsString("Cao"))));
            onData(anything()).inAdapterView(withId(R.id.lvDeadlines)).atPosition(0)
                    .onChildView(withId(R.id.tvDeadlineTitle))
                    .check(matches(withText("Báo cáo Android v2")));

            // Xóa bộ lọc
            onView(withId(R.id.tvClearDeadlineFilter)).perform(click());
            onView(withId(R.id.llActiveDeadlineFilter)).check(matches(not(isDisplayed())));

            // Lọc theo môn học Xác suất thống kê
            onView(withId(R.id.btnFilterDeadlines)).perform(click());
            onView(withText(R.string.deadline_filter_subject_menu)).inRoot(isPlatformPopup()).perform(click());
            onView(withText("Xác suất thống kê")).inRoot(isPlatformPopup()).perform(click());
            onView(withId(R.id.tvActiveDeadlineFilter))
                    .check(matches(withText(containsString("Xác suất thống kê"))));
            onData(anything()).inAdapterView(withId(R.id.lvDeadlines)).atPosition(0)
                    .onChildView(withId(R.id.tvDeadlineTitle))
                    .check(matches(withText("Bài tập Xác suất")));
        }
    }

    @Test
    public void testGpaEditAllValidationsAndResetToZero_FR04_BR01_BR02() {
        try (ActivityScenario<GpaActivity> ignored = ActivityScenario.launch(GpaActivity.class)) {
            onView(withId(R.id.btnAddGrade)).perform(click());

            // 1. Bỏ trống tên môn (SF-01)
            onView(withId(android.R.id.button1)).inRoot(isDialog()).perform(click());
            onView(withId(R.id.actvGradeSubject)).inRoot(isDialog())
                    .check(matches(UniLifeTestHelper.hasErrorText(
                            context.getString(R.string.gpa_error_subject_empty))));

            // 2. Tín chỉ = 0 -> báo lỗi (FR-04.2)
            onView(withId(R.id.actvGradeSubject)).inRoot(isDialog())
                    .perform(replaceText("Cơ sở dữ liệu"), closeSoftKeyboard());
            onView(withId(R.id.edtGradeCredits)).inRoot(isDialog())
                    .perform(replaceText("0"), closeSoftKeyboard());
            onView(withId(R.id.edtGradeScore10)).inRoot(isDialog())
                    .perform(replaceText("8.5"), closeSoftKeyboard());
            onView(withId(android.R.id.button1)).inRoot(isDialog()).perform(click());
            onView(withId(R.id.edtGradeCredits)).inRoot(isDialog())
                    .check(matches(UniLifeTestHelper.hasErrorText(
                            context.getString(R.string.gpa_error_credits_invalid))));

            // 3. Điểm âm -> báo lỗi (FR-04.2)
            onView(withId(R.id.edtGradeCredits)).inRoot(isDialog())
                    .perform(replaceText("3"), closeSoftKeyboard());
            onView(withId(R.id.edtGradeScore10)).inRoot(isDialog())
                    .perform(replaceText("-1"), closeSoftKeyboard());
            onView(withId(android.R.id.button1)).inRoot(isDialog()).perform(click());
            onView(withId(R.id.edtGradeScore10)).inRoot(isDialog())
                    .check(matches(UniLifeTestHelper.hasErrorText(
                            context.getString(R.string.gpa_error_score_invalid))));

            // 4. Lưu hợp lệ 3 TC, 8.5 -> A (4.00)
            onView(withId(R.id.edtGradeScore10)).inRoot(isDialog())
                    .perform(replaceText("8.5"), closeSoftKeyboard());
            onView(withId(android.R.id.button1)).inRoot(isDialog()).perform(click());

            onView(withId(R.id.tvGpa4Value)).check(matches(withText("4.00")));
            onView(withId(R.id.tvGpa10Value)).check(matches(withText("8.50")));
            onView(withId(R.id.tvGpaCreditsValue)).check(matches(withText("3")));

            // 5. Chỉnh sửa điểm môn -> 4 TC, 6.5 (C+ = 2.50)
            onData(anything()).inAdapterView(withId(R.id.lvGrades)).atPosition(0)
                    .perform(UniLifeTestHelper.clickChildViewWithId(R.id.btnGradeEdit));
            onView(withId(R.id.edtGradeCredits)).inRoot(isDialog())
                    .perform(replaceText("4"), closeSoftKeyboard());
            onView(withId(R.id.edtGradeScore10)).inRoot(isDialog())
                    .perform(replaceText("6.5"), closeSoftKeyboard());
            onView(withId(android.R.id.button1)).inRoot(isDialog()).perform(click());

            onView(withId(R.id.tvGpa4Value)).check(matches(withText("2.50")));
            onView(withId(R.id.tvGpa10Value)).check(matches(withText("6.50")));
            onView(withId(R.id.tvGpaCreditsValue)).check(matches(withText("4")));

            // 6. Xóa hết môn -> GPA về 0.00 (BR-02)
            onData(anything()).inAdapterView(withId(R.id.lvGrades)).atPosition(0)
                    .perform(UniLifeTestHelper.clickChildViewWithId(R.id.btnGradeDelete));
            onView(withId(android.R.id.button1)).inRoot(isDialog()).perform(click());

            onView(withId(R.id.emptyViewGpa)).check(matches(isDisplayed()));
            onView(withId(R.id.tvGpa4Value)).check(matches(withText("0.00")));
            onView(withId(R.id.tvGpa10Value)).check(matches(withText("0.00")));
            onView(withId(R.id.tvGpaCreditsValue)).check(matches(withText("0")));
        }
    }

    @Test
    public void testNotesTemplatesColorPinOrderEditChecklistDeleteAndSubjectHub_FR05_FR06_FR07() {
        new ScheduleDao(context).insert(new Schedule("Lập trình Android", 2, "07:00", "09:00",
                "P.606", "Thầy Nam", "#5B4BDB"));

        try (ActivityScenario<NoteActivity> ignored = ActivityScenario.launch(NoteActivity.class)) {
            // 1. Mở mẫu "Tổng ôn thi", chỉnh sửa rồi bấm Back -> kiểm tra cảnh báo chưa lưu & hủy bỏ
            onView(withId(R.id.btnAddNote)).perform(click());
            onView(withText(R.string.note_template_exam)).inRoot(isDialog()).perform(click());
            onView(withId(R.id.edtNoteContent)).check(matches(withText(containsString("1. Trọng tâm ôn thi"))));
            onView(withId(R.id.edtNoteTitle)).perform(replaceText("Bản nháp"), closeSoftKeyboard());
            onView(withId(R.id.btnNoteBack)).perform(click());
            onView(withText(R.string.note_unsaved_title)).inRoot(isDialog()).check(matches(isDisplayed()));
            onView(withId(android.R.id.button2)).inRoot(isDialog()).perform(click());

            // 2. Tạo ghi chú từ mẫu "Họp nhóm", gắn thẻ môn & chọn màu pastel thứ 2
            onView(withId(R.id.btnAddNote)).perform(click());
            onView(withText(R.string.note_template_meeting)).inRoot(isDialog()).perform(click());
            onView(withId(R.id.edtNoteContent)).check(matches(withText(containsString("1. Thành viên tham gia"))));
            onView(withId(R.id.edtNoteTitle)).perform(replaceText("Họp nhóm Android"), closeSoftKeyboard());
            onView(withId(R.id.actvNoteSubjectTag)).perform(replaceText("Lập trình Android"), closeSoftKeyboard());
            onView(withId(R.id.llNoteColorPicker)).perform(clickChildAt(1));
            onView(withId(R.id.btnNoteSave)).perform(click());

            // 3. Tạo ghi chú mới hơn nhưng có ghim -> phải lên đầu danh sách (BR-06)
            onView(withId(R.id.btnAddNote)).perform(click());
            onView(withText(R.string.note_template_blank)).inRoot(isDialog()).perform(click());
            onView(withId(R.id.edtNoteTitle)).perform(replaceText("Ghi chú ghim"), closeSoftKeyboard());
            onView(withId(R.id.btnNotePin)).perform(click());

            // Kiểm tra validate checklist trống (SF-01) rồi thêm 2 mục
            onView(withId(R.id.btnAddChecklistItem)).perform(scrollTo(), click());
            onView(withId(R.id.edtChecklistInput))
                    .check(matches(UniLifeTestHelper.hasErrorText(
                            context.getString(R.string.note_error_checklist_empty))));
            onView(withId(R.id.edtChecklistInput)).perform(scrollTo(), replaceText("Việc A"), closeSoftKeyboard());
            onView(withId(R.id.btnAddChecklistItem)).perform(scrollTo(), click());
            onView(withId(R.id.edtChecklistInput)).perform(scrollTo(), replaceText("Việc B"), closeSoftKeyboard());
            onView(withId(R.id.btnAddChecklistItem)).perform(scrollTo(), click());
            onView(withId(R.id.btnNoteSave)).perform(click());

            // 4. Mở lại ghi chú đầu tiên, xóa 1 mục checklist (FR-06, NFR-06), rồi xóa hẳn ghi chú từ MH-06
            onData(anything()).inAdapterView(withId(R.id.lvNotes)).atPosition(0)
                    .onChildView(withId(R.id.tvNoteTitle))
                    .check(matches(withText("Ghi chú ghim")));
            onData(anything()).inAdapterView(withId(R.id.lvNotes)).atPosition(0).perform(click());

            onView(withId(R.id.lvNoteChecklists)).perform(scrollTo());
            onData(anything()).inAdapterView(withId(R.id.lvNoteChecklists)).atPosition(0)
                    .perform(UniLifeTestHelper.clickChildViewWithId(R.id.btnChecklistDelete));
            onView(withText(R.string.note_checklist_delete_title)).inRoot(isDialog()).check(matches(isDisplayed()));
            onView(withId(android.R.id.button1)).inRoot(isDialog()).perform(click());
            onView(withId(R.id.tvChecklistProgress)).perform(scrollTo()).check(matches(withText("0/1 việc xong")));

            onView(withId(R.id.btnNoteDelete)).perform(click());
            onView(withText(R.string.note_delete_title)).inRoot(isDialog()).check(matches(isDisplayed()));
            onView(withId(android.R.id.button1)).inRoot(isDialog()).perform(click());

            onData(anything()).inAdapterView(withId(R.id.lvNotes)).atPosition(0)
                    .onChildView(withId(R.id.tvNoteTitle))
                    .check(matches(withText("Họp nhóm Android")));

            // 5. Sang Lịch học mở Subject Hub và bấm trực tiếp vào ghi chú liên kết (FR-07.2)
            onView(withId(R.id.navTabSchedule)).perform(click());
            onView(withId(R.id.tabDayMon)).perform(click());
            onData(anything()).inAdapterView(withId(R.id.lvSchedules)).atPosition(0).perform(click());
            onView(withText(containsString("Họp nhóm Android"))).inRoot(isDialog()).perform(click());
            SystemClock.sleep(300);
            onView(withId(R.id.edtNoteTitle)).check(matches(withText("Họp nhóm Android")));
        }
    }

    @Test
    public void testAuthValidationsSyncRedirectLastWriteWinsAndPerformance_FR08_BR08_NFR02_NFR04_NFR05() {
        // 1. SyncActivity khi chưa đăng nhập tự chuyển hướng về AuthActivity an toàn
        try (ActivityScenario<SyncActivity> ignored = ActivityScenario.launch(SyncActivity.class)) {
            onView(withId(R.id.btnAuthLogin)).perform(scrollTo()).check(matches(isDisplayed()));

            // Kiểm tra đủ các rule validate trên AuthActivity (FR-08.2, LG-02, SF-01)
            onView(withId(R.id.btnAuthLogin)).perform(scrollTo(), click());
            onView(withId(R.id.edtAuthEmail))
                    .check(matches(UniLifeTestHelper.hasErrorText(
                            context.getString(R.string.auth_error_email_empty))));

            onView(withId(R.id.edtAuthEmail)).perform(scrollTo(), replaceText("sai-dinh-dang"), closeSoftKeyboard());
            onView(withId(R.id.btnAuthLogin)).perform(scrollTo(), click());
            onView(withId(R.id.edtAuthEmail))
                    .check(matches(UniLifeTestHelper.hasErrorText(
                            context.getString(R.string.auth_error_email_invalid))));

            onView(withId(R.id.edtAuthEmail)).perform(scrollTo(), replaceText("sv01@example.com"), closeSoftKeyboard());
            onView(withId(R.id.btnAuthLogin)).perform(scrollTo(), click());
            onView(withId(R.id.edtAuthPassword))
                    .check(matches(UniLifeTestHelper.hasErrorText(
                            context.getString(R.string.auth_error_password_empty))));

            onView(withId(R.id.edtAuthPassword)).perform(scrollTo(), replaceText("123"), closeSoftKeyboard());
            onView(withId(R.id.btnAuthLogin)).perform(scrollTo(), click());
            onView(withId(R.id.edtAuthPassword))
                    .check(matches(UniLifeTestHelper.hasErrorText(
                            context.getString(R.string.auth_error_password_short))));

            // Chưa tích đồng ý LG-02 -> bấm Đăng ký vẫn giữ nguyên màn hình AuthActivity
            onView(withId(R.id.edtAuthPassword)).perform(scrollTo(), replaceText("123456"), closeSoftKeyboard());
            onView(withId(R.id.btnAuthRegister)).perform(scrollTo(), click());
            onView(withId(R.id.btnAuthRegister)).check(matches(isDisplayed()));
        }

        // 2. Kiểm chứng Last-Write-Wins (BR-08) và Transaction SQLite (NFR-05) trên cả 5 DAO
        ScheduleDao scheduleDao = new ScheduleDao(context);
        Schedule localSched = new Schedule("Môn cũ", 2, "07:00", "09:00", "P.101", "", "#5B4BDB");
        scheduleDao.insert(localSched);
        String schedSyncId = localSched.getSyncId();
        long localSchedUpdated = localSched.getUpdatedAt();

        Schedule staleRemoteSched = new Schedule("Môn cũ hơn", 2, "07:00", "09:00", "P.101", "", "#5B4BDB");
        staleRemoteSched.setSyncId(schedSyncId);
        staleRemoteSched.setUpdatedAt(localSchedUpdated - 10_000L);
        scheduleDao.upsertAllFromSync(Collections.singletonList(staleRemoteSched));
        assertEquals("Môn cũ", scheduleDao.getByDayOfWeek(2).get(0).getSubjectName());

        Schedule newerRemoteSched = new Schedule("Môn mới từ Cloud", 2, "07:00", "09:00", "P.202", "", "#5B4BDB");
        newerRemoteSched.setSyncId(schedSyncId);
        newerRemoteSched.setUpdatedAt(localSchedUpdated + 10_000L);
        scheduleDao.upsertAllFromSync(Collections.singletonList(newerRemoteSched));
        List<Schedule> mergedSchedules = scheduleDao.getByDayOfWeek(2);
        assertEquals("Môn mới từ Cloud", mergedSchedules.get(0).getSubjectName());
        assertEquals(BaseSyncModel.SYNC_STATUS_SYNCED, mergedSchedules.get(0).getSyncStatus());

        DeadlineDao deadlineDao = new DeadlineDao(context);
        Deadline remoteDeadline = new Deadline("Sync DL", "Môn mới từ Cloud", "2026-12-20",
                Deadline.PRIORITY_HIGH, Deadline.STATUS_TODO, "");
        remoteDeadline.setSyncId("sync-dl-1");
        remoteDeadline.setUpdatedAt(System.currentTimeMillis());
        deadlineDao.upsertAllFromSync(Collections.singletonList(remoteDeadline));
        assertEquals(1, deadlineDao.filter(null, null, null).size());

        GradeDao gradeDao = new GradeDao(context);
        Grade remoteGrade = new Grade("Môn mới từ Cloud", 3, 9.0, "HK1");
        remoteGrade.setSyncId("sync-grade-1");
        remoteGrade.setUpdatedAt(System.currentTimeMillis());
        gradeDao.upsertAllFromSync(Collections.singletonList(remoteGrade));
        assertEquals(1, gradeDao.getBySemester(null).size());

        NoteDao noteDao = new NoteDao(context);
        Note remoteNote = new Note("Sync Note", "Nội dung", "Môn mới từ Cloud", "#FFFFFF", 1, Note.TEMPLATE_BLANK);
        remoteNote.setSyncId("sync-note-1");
        remoteNote.setUpdatedAt(System.currentTimeMillis());
        noteDao.upsertAllFromSync(Collections.singletonList(remoteNote));
        assertEquals(1, noteDao.getPinnedNotes().size());

        NoteChecklistDao checklistDao = new NoteChecklistDao(context);
        NoteChecklist remoteChk = new NoteChecklist("sync-note-1", "Sync Task", 1, 0);
        remoteChk.setSyncId("sync-chk-1");
        remoteChk.setUpdatedAt(System.currentTimeMillis());
        checklistDao.upsertAllFromSync(Collections.singletonList(remoteChk));
        assertEquals(1, checklistDao.getByNoteSyncId("sync-note-1").size());

        // 3. Kiểm chứng bền vững dữ liệu (NFR-04) & hiệu năng 1.000 bản ghi dưới 500 ms (NFR-02)
        SQLiteDatabase db = UniLifeDbHelper.getInstance(context).getWritableDatabase();
        db.beginTransaction();
        try {
            long now = System.currentTimeMillis();
            for (int i = 0; i < 1000; i++) {
                String title = (i % 50 == 0) ? "Android Performance Note " + i : "Ghi chú mẫu " + i;
                db.execSQL("INSERT INTO " + UniLifeDbHelper.TABLE_NOTES
                                + " (sync_id, title, content, subject_tag, color_hex, is_pinned, template_type, updated_at, is_deleted, sync_status)"
                                + " VALUES (?, ?, ?, ?, ?, 0, 'BLANK', ?, 0, 'PENDING')",
                        new Object[]{"perf-note-" + i, title, "Nội dung " + i, "Môn " + (i % 5), "#FFFFFF", now + i});
            }
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }

        long startMs = System.currentTimeMillis();
        List<Note> searchResults = noteDao.search("android");
        long elapsedMs = System.currentTimeMillis() - startMs;
        assertEquals(20, searchResults.size());
        assertTrue("Tìm kiếm 1000 bản ghi mất " + elapsedMs + "ms (>= 500ms)", elapsedMs < 500L);
    }

    private static ViewAction setTime(final int hour, final int minute) {
        return new ViewAction() {
            @Override
            public Matcher<View> getConstraints() {
                return isAssignableFrom(TimePicker.class);
            }

            @Override
            public String getDescription() {
                return "Set TimePicker to " + hour + ":" + minute;
            }

            @Override
            public void perform(UiController uiController, View view) {
                TimePicker picker = (TimePicker) view;
                picker.setHour(hour);
                picker.setMinute(minute);
            }
        };
    }

    private static ViewAction clickChildAt(final int childIndex) {
        return new ViewAction() {
            @Override
            public Matcher<View> getConstraints() {
                return isDisplayed();
            }

            @Override
            public String getDescription() {
                return "Click child at index " + childIndex;
            }

            @Override
            public void perform(UiController uiController, View view) {
                if (view instanceof android.view.ViewGroup) {
                    android.view.ViewGroup group = (android.view.ViewGroup) view;
                    if (childIndex >= 0 && childIndex < group.getChildCount()) {
                        group.getChildAt(childIndex).performClick();
                    }
                }
            }
        };
    }
}
