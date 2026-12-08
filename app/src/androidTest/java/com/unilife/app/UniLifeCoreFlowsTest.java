package com.unilife.app;

import android.content.Context;

import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.unilife.app.activity.DeadlineActivity;
import com.unilife.app.activity.GpaActivity;
import com.unilife.app.activity.MainActivity;
import com.unilife.app.activity.NoteActivity;
import com.unilife.app.activity.ScheduleActivity;
import com.unilife.app.database.DeadlineDao;
import com.unilife.app.database.NoteDao;
import com.unilife.app.database.ScheduleDao;
import com.unilife.app.database.UniLifeDbHelper;
import com.unilife.app.model.BaseSyncModel;
import com.unilife.app.model.Deadline;
import com.unilife.app.model.Note;
import com.unilife.app.model.Schedule;
import com.unilife.app.utils.DateTimeUtils;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import static androidx.test.espresso.Espresso.onData;
import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.replaceText;
import static androidx.test.espresso.action.ViewActions.scrollTo;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.RootMatchers.isDialog;
import static androidx.test.espresso.matcher.RootMatchers.isPlatformPopup;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.anything;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.Matchers.is;
import static org.junit.Assert.assertEquals;

/**
 * Kiểm thử Espresso các luồng chức năng cốt lõi MH-01..MH-06 theo SRS UniLife v1.0.
 */
@RunWith(AndroidJUnit4.class)
public class UniLifeCoreFlowsTest {

    private Context context;

    @Before
    public void setUp() {
        context = ApplicationProvider.getApplicationContext();
        UniLifeTestHelper.resetAppState(context);
    }

    @Test
    public void testScheduleCrudValidationSubjectHubAndSoftDelete_FR02_FR07() {
        try (ActivityScenario<ScheduleActivity> ignored = ActivityScenario.launch(ScheduleActivity.class)) {
            onView(withId(R.id.emptyViewSchedule)).check(matches(isDisplayed()));

            // Kiểm tra lỗi bỏ trống tên môn học (FR-02.3, SF-01)
            onView(withId(R.id.btnAddSchedule)).perform(click());
            onView(withId(android.R.id.button1)).inRoot(isDialog()).perform(click());
            onView(withId(R.id.edtScheduleSubject)).inRoot(isDialog())
                    .check(matches(UniLifeTestHelper.hasErrorText(
                            context.getString(R.string.schedule_error_subject_empty))));

            // Thêm môn học hợp lệ (FR-02.2)
            onView(withId(R.id.edtScheduleSubject)).inRoot(isDialog())
                    .perform(replaceText("Lập trình Android"), closeSoftKeyboard());
            onView(withId(R.id.edtScheduleRoom)).inRoot(isDialog())
                    .perform(replaceText("P.606"), closeSoftKeyboard());
            onView(withId(R.id.edtScheduleLecturer)).inRoot(isDialog())
                    .perform(replaceText("Thầy Nam"), closeSoftKeyboard());
            onView(withId(android.R.id.button1)).inRoot(isDialog()).perform(click());

            onData(anything()).inAdapterView(withId(R.id.lvSchedules)).atPosition(0)
                    .onChildView(withId(R.id.tvScheduleSubject))
                    .check(matches(withText("Lập trình Android")));

            // Sửa môn học (FR-02.2)
            onData(anything()).inAdapterView(withId(R.id.lvSchedules)).atPosition(0)
                    .perform(UniLifeTestHelper.clickChildViewWithId(R.id.btnScheduleEdit));
            onView(withId(R.id.edtScheduleRoom)).inRoot(isDialog())
                    .perform(replaceText("P.707"), closeSoftKeyboard());
            onView(withId(android.R.id.button1)).inRoot(isDialog()).perform(click());

            onData(anything()).inAdapterView(withId(R.id.lvSchedules)).atPosition(0)
                    .onChildView(withId(R.id.tvScheduleMeta))
                    .check(matches(withText(containsString("P.707"))));

            // Tạo dữ liệu liên kết và mở Tổng quan môn học (FR-07.2)
            new DeadlineDao(context).insert(new Deadline(
                    "Báo cáo Android", "Lập trình Android",
                    DateTimeUtils.getTodayIsoDate(), Deadline.PRIORITY_HIGH, Deadline.STATUS_TODO, ""));
            new NoteDao(context).insert(new Note(
                    "Ôn ListView", "Ghi nhớ ViewHolder", "Lập trình Android",
                    Note.DEFAULT_COLOR_HEX, 0, Note.TEMPLATE_BLANK));

            onData(anything()).inAdapterView(withId(R.id.lvSchedules)).atPosition(0).perform(click());
            onView(withText(R.string.subject_hub_title)).inRoot(isDialog()).check(matches(isDisplayed()));
            onView(withText(containsString("Báo cáo Android"))).inRoot(isDialog()).check(matches(isDisplayed()));
            onView(withText(containsString("Ôn ListView"))).inRoot(isDialog()).check(matches(isDisplayed()));
            onView(withId(android.R.id.button2)).inRoot(isDialog()).perform(click());

            // Xóa mềm có AlertDialog xác nhận (NFR-06, BR-07)
            onData(anything()).inAdapterView(withId(R.id.lvSchedules)).atPosition(0)
                    .perform(UniLifeTestHelper.clickChildViewWithId(R.id.btnScheduleDelete));
            onView(withText(R.string.schedule_delete_title)).inRoot(isDialog()).check(matches(isDisplayed()));
            onView(withId(android.R.id.button1)).inRoot(isDialog()).perform(click());

            onView(withId(R.id.emptyViewSchedule)).check(matches(isDisplayed()));
            assertEquals(1, UniLifeTestHelper.countRows(
                    context, UniLifeDbHelper.TABLE_SCHEDULES,
                    UniLifeDbHelper.COL_IS_DELETED + " = 1 AND " + UniLifeDbHelper.COL_SYNC_STATUS + " = ?",
                    new String[]{BaseSyncModel.SYNC_STATUS_PENDING}));
        }
    }

    @Test
    public void testDeadlineCrudQuickDoneFilterAndSoftDelete_FR03() {
        try (ActivityScenario<DeadlineActivity> ignored = ActivityScenario.launch(DeadlineActivity.class)) {
            onView(withId(R.id.emptyViewDeadline)).check(matches(isDisplayed()));

            // Thêm Deadline 1
            onView(withId(R.id.btnAddDeadline)).perform(click());
            onView(withId(R.id.edtDeadlineTitle)).inRoot(isDialog())
                    .perform(replaceText("Báo cáo Android"), closeSoftKeyboard());
            onView(withId(android.R.id.button1)).inRoot(isDialog()).perform(click());

            // Thêm Deadline 2
            onView(withId(R.id.btnAddDeadline)).perform(click());
            onView(withId(R.id.edtDeadlineTitle)).inRoot(isDialog())
                    .perform(replaceText("Bài tập xác suất"), closeSoftKeyboard());
            onView(withId(android.R.id.button1)).inRoot(isDialog()).perform(click());

            // Tích chọn hoàn thành nhanh cho item thứ 2 (FR-03.3)
            onData(anything()).inAdapterView(withId(R.id.lvDeadlines)).atPosition(1)
                    .perform(UniLifeTestHelper.clickChildViewWithId(R.id.cbDeadlineDone));

            // Lọc tab Chưa xong -> chỉ còn "Báo cáo Android" (FR-03.2)
            onView(withId(R.id.tabStatusTodo)).perform(click());
            onData(anything()).inAdapterView(withId(R.id.lvDeadlines)).atPosition(0)
                    .onChildView(withId(R.id.tvDeadlineTitle))
                    .check(matches(withText("Báo cáo Android")));
            assertEquals(1, UniLifeTestHelper.countRows(
                    context, UniLifeDbHelper.TABLE_DEADLINES,
                    UniLifeDbHelper.COL_STATUS + " = ?", new String[]{Deadline.STATUS_DONE}));

            // Lọc tab Đã xong -> hiển thị "Bài tập xác suất" và xóa mềm
            onView(withId(R.id.tabStatusDone)).perform(click());
            onData(anything()).inAdapterView(withId(R.id.lvDeadlines)).atPosition(0)
                    .onChildView(withId(R.id.tvDeadlineTitle))
                    .check(matches(withText("Bài tập xác suất")));

            onData(anything()).inAdapterView(withId(R.id.lvDeadlines)).atPosition(0)
                    .perform(UniLifeTestHelper.clickChildViewWithId(R.id.btnDeadlineDelete));
            onView(withText(R.string.deadline_delete_title)).inRoot(isDialog()).check(matches(isDisplayed()));
            onView(withId(android.R.id.button1)).inRoot(isDialog()).perform(click());

            onView(withId(R.id.emptyViewDeadline)).check(matches(isDisplayed()));
            assertEquals(1, UniLifeTestHelper.countRows(
                    context, UniLifeDbHelper.TABLE_DEADLINES,
                    UniLifeDbHelper.COL_IS_DELETED + " = 1", null));
        }
    }

    @Test
    public void testGpaValidationWeightedCalculationAndSemesterFilter_FR04_BR01_BR02() {
        try (ActivityScenario<GpaActivity> ignored = ActivityScenario.launch(GpaActivity.class)) {
            onView(withId(R.id.emptyViewGpa)).check(matches(isDisplayed()));

            // Kiểm tra biên sai > 10.0 (FR-04.2)
            onView(withId(R.id.btnAddGrade)).perform(click());
            onView(withId(R.id.actvGradeSubject)).inRoot(isDialog())
                    .perform(replaceText("Môn lỗi"), closeSoftKeyboard());
            onView(withId(R.id.edtGradeCredits)).inRoot(isDialog())
                    .perform(replaceText("3"), closeSoftKeyboard());
            onView(withId(R.id.edtGradeScore10)).inRoot(isDialog())
                    .perform(replaceText("10.5"), closeSoftKeyboard());
            onView(withId(android.R.id.button1)).inRoot(isDialog()).perform(click());
            onView(withId(R.id.edtGradeScore10)).inRoot(isDialog())
                    .check(matches(UniLifeTestHelper.hasErrorText(
                            context.getString(R.string.gpa_error_score_invalid))));

            // Thêm đúng môn 1: 3 TC, 9.0 -> A (4.0) (kịch bản Gherkin SRS FR-04)
            onView(withId(R.id.actvGradeSubject)).inRoot(isDialog())
                    .perform(replaceText("Lập trình Android"), closeSoftKeyboard());
            onView(withId(R.id.edtGradeScore10)).inRoot(isDialog())
                    .perform(replaceText("9.0"), closeSoftKeyboard());
            onView(withId(R.id.actvGradeSemester)).inRoot(isDialog())
                    .perform(replaceText("HK1 2026-2027"), closeSoftKeyboard());
            onView(withId(android.R.id.button1)).inRoot(isDialog()).perform(click());

            // Thêm môn 2: 2 TC, 7.5 -> B (3.0)
            onView(withId(R.id.btnAddGrade)).perform(click());
            onView(withId(R.id.actvGradeSubject)).inRoot(isDialog())
                    .perform(replaceText("Xác suất thống kê"), closeSoftKeyboard());
            onView(withId(R.id.edtGradeCredits)).inRoot(isDialog())
                    .perform(replaceText("2"), closeSoftKeyboard());
            onView(withId(R.id.edtGradeScore10)).inRoot(isDialog())
                    .perform(replaceText("7.5"), closeSoftKeyboard());
            onView(withId(R.id.actvGradeSemester)).inRoot(isDialog())
                    .perform(replaceText("HK1 2026-2027"), closeSoftKeyboard());
            onView(withId(android.R.id.button1)).inRoot(isDialog()).perform(click());

            // Đối chiếu đúng Gherkin FR-04: 5 tín chỉ, GPA4 = 3.60, TB10 = 8.40
            onView(withId(R.id.tvGpaCreditsValue)).check(matches(withText("5")));
            onView(withId(R.id.tvGpa4Value)).check(matches(withText("3.60")));
            onView(withId(R.id.tvGpa10Value)).check(matches(withText("8.40")));

            // Thêm môn HK2: 2 TC, 8.2 -> B+ (3.5) rồi lọc lại HK1
            onView(withId(R.id.btnAddGrade)).perform(click());
            onView(withId(R.id.actvGradeSubject)).inRoot(isDialog())
                    .perform(replaceText("Triết học"), closeSoftKeyboard());
            onView(withId(R.id.edtGradeCredits)).inRoot(isDialog())
                    .perform(replaceText("2"), closeSoftKeyboard());
            onView(withId(R.id.edtGradeScore10)).inRoot(isDialog())
                    .perform(replaceText("8.2"), closeSoftKeyboard());
            onView(withId(R.id.actvGradeSemester)).inRoot(isDialog())
                    .perform(replaceText("HK2 2026-2027"), closeSoftKeyboard());
            onView(withId(android.R.id.button1)).inRoot(isDialog()).perform(click());

            onView(withId(R.id.spnGpaSemester)).perform(click());
            onData(allOf(is(instanceOf(String.class)), is("HK1 2026-2027")))
                    .inRoot(isPlatformPopup()).perform(click());
            onView(withId(R.id.tvGpa4Value)).check(matches(withText("3.60")));

            // Xóa môn có xác nhận AlertDialog (FR-04.4, NFR-06)
            onData(anything()).inAdapterView(withId(R.id.lvGrades)).atPosition(0)
                    .perform(UniLifeTestHelper.clickChildViewWithId(R.id.btnGradeDelete));
            onView(withText(R.string.gpa_delete_title)).inRoot(isDialog()).check(matches(isDisplayed()));
            onView(withId(android.R.id.button1)).inRoot(isDialog()).perform(click());

            assertEquals(1, UniLifeTestHelper.countRows(
                    context, UniLifeDbHelper.TABLE_GRADES,
                    UniLifeDbHelper.COL_IS_DELETED + " = 1", null));
        }
    }

    @Test
    public void testNotesTemplateChecklistSearchSqlInjectionAndSoftDelete_FR05_FR06_NFR07() {
        try (ActivityScenario<NoteActivity> ignored = ActivityScenario.launch(NoteActivity.class)) {
            onView(withId(R.id.emptyViewNote)).check(matches(isDisplayed()));

            // Chọn mẫu nhanh "Ghi chép bài giảng" (FR-05.1)
            onView(withId(R.id.btnAddNote)).perform(click());
            onView(withText(R.string.note_template_lecture)).inRoot(isDialog()).perform(click());

            onView(withId(R.id.edtNoteContent)).check(matches(withText(containsString("1. Mục tiêu bài học"))));
            onView(withId(R.id.edtNoteTitle)).perform(replaceText("Ôn tập SQLite Android"), closeSoftKeyboard());
            onView(withId(R.id.actvNoteSubjectTag)).perform(replaceText("Lập trình Android"), closeSoftKeyboard());

            // Thêm 2 checklist và tích chọn 1 (FR-06.1, FR-06.2)
            onView(withId(R.id.edtChecklistInput)).perform(scrollTo(), replaceText("Làm slide"), closeSoftKeyboard());
            onView(withId(R.id.btnAddChecklistItem)).perform(scrollTo(), click());
            onView(withId(R.id.edtChecklistInput)).perform(scrollTo(), replaceText("Viết báo cáo"), closeSoftKeyboard());
            onView(withId(R.id.btnAddChecklistItem)).perform(scrollTo(), click());

            onView(withId(R.id.lvNoteChecklists)).perform(scrollTo());
            onData(anything()).inAdapterView(withId(R.id.lvNoteChecklists)).atPosition(0)
                    .perform(UniLifeTestHelper.clickChildViewWithId(R.id.cbChecklistItem));
            onView(withId(R.id.tvChecklistProgress)).perform(scrollTo()).check(matches(withText("1/2 việc xong")));

            // Ghim ghi chú và lưu (FR-05.2)
            onView(withId(R.id.btnNotePin)).perform(click());
            onView(withId(R.id.btnNoteSave)).perform(click());

            // Kiểm tra tiến độ checklist hiển thị trên danh sách MH-05 (FR-06.3)
            onData(anything()).inAdapterView(withId(R.id.lvNotes)).atPosition(0)
                    .onChildView(withId(R.id.tvNoteChecklistProgress))
                    .check(matches(withText("1/2 việc xong")));

            // Kiểm thử chống SQL Injection NFR-07
            onView(withId(androidx.appcompat.R.id.search_src_text))
                    .perform(replaceText("' OR 1=1 --"), closeSoftKeyboard());
            onView(withId(R.id.emptyViewNote)).check(matches(isDisplayed()));

            // Tìm kiếm không phân biệt hoa thường (FR-05.3)
            onView(withId(androidx.appcompat.R.id.search_src_text))
                    .perform(replaceText("sqlite"), closeSoftKeyboard());
            onData(anything()).inAdapterView(withId(R.id.lvNotes)).atPosition(0)
                    .onChildView(withId(R.id.tvNoteTitle))
                    .check(matches(withText("Ôn tập SQLite Android")));

            // Xóa mềm ghi chú và checklist trực thuộc (FR-05.4, NFR-06)
            onData(anything()).inAdapterView(withId(R.id.lvNotes)).atPosition(0)
                    .perform(UniLifeTestHelper.clickChildViewWithId(R.id.btnNoteItemDelete));
            onView(withText(R.string.note_delete_title)).inRoot(isDialog()).check(matches(isDisplayed()));
            onView(withId(android.R.id.button1)).inRoot(isDialog()).perform(click());

            onView(withId(R.id.emptyViewNote)).check(matches(isDisplayed()));
            assertEquals(1, UniLifeTestHelper.countRows(
                    context, UniLifeDbHelper.TABLE_NOTES,
                    UniLifeDbHelper.COL_IS_DELETED + " = 1", null));
            assertEquals(2, UniLifeTestHelper.countRows(
                    context, UniLifeDbHelper.TABLE_NOTE_CHECKLISTS,
                    UniLifeDbHelper.COL_IS_DELETED + " = 1", null));
        }
    }

    @Test
    public void testMainDashboardLimitsUpcomingDeadlinesToThreeAndShowsNextSchedule_FR01() {
        ScheduleDao scheduleDao = new ScheduleDao(context);
        scheduleDao.insert(new Schedule("Cấu trúc dữ liệu", 2, "07:30", "09:30",
                "P.401", "Cô Lan", Schedule.DEFAULT_COLOR_HEX));

        DeadlineDao deadlineDao = new DeadlineDao(context);
        deadlineDao.insert(new Deadline("Bài đã xong", "Android", "2026-12-07",
                Deadline.PRIORITY_HIGH, Deadline.STATUS_DONE, ""));
        deadlineDao.insert(new Deadline("Bài tập 1", "Android", "2026-12-08",
                Deadline.PRIORITY_HIGH, Deadline.STATUS_TODO, ""));
        deadlineDao.insert(new Deadline("Bài tập 2", "Android", "2026-12-10",
                Deadline.PRIORITY_MEDIUM, Deadline.STATUS_TODO, ""));
        deadlineDao.insert(new Deadline("Bài tập 3", "Android", "2026-12-12",
                Deadline.PRIORITY_LOW, Deadline.STATUS_DOING, ""));
        deadlineDao.insert(new Deadline("Bài tập 4", "Android", "2026-12-15",
                Deadline.PRIORITY_LOW, Deadline.STATUS_TODO, ""));

        NoteDao noteDao = new NoteDao(context);
        noteDao.insert(new Note("Ghi chú ghim", "Nội dung", "Android",
                "#FFF9C4", 1, Note.TEMPLATE_BLANK));

        try (ActivityScenario<MainActivity> ignored = ActivityScenario.launch(MainActivity.class)) {
            onView(withId(R.id.tvNextScheduleSubject)).check(matches(withText("Cấu trúc dữ liệu")));
            onView(withId(R.id.llUpcomingDeadlines)).check(matches(UniLifeTestHelper.hasChildCount(3)));
            onView(withId(R.id.llPinnedNotes)).check(matches(UniLifeTestHelper.hasChildCount(1)));
        }
    }
}
