package com.unilife.app;

import android.content.Context;
import android.os.SystemClock;

import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.espresso.Espresso;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.unilife.app.activity.MainActivity;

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
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.hamcrest.Matchers.anything;
import static org.hamcrest.Matchers.containsString;

/**
 * Kịch bản kiểm thử E2E liên hoàn trong 1 phiên mở ứng dụng duy nhất (không đóng/mở lại giữa chừng):
 * Trang chủ (trạng thái trống) -> Lịch học -> Deadline -> Trang chủ -> Tính điểm GPA ->
 * Ghi chú & Checklist -> Liên kết môn học (Subject Hub) -> Trang chủ -> Đồng bộ Offline.
 */
@RunWith(AndroidJUnit4.class)
public class UniLifeContinuousWalkthroughTest {

    private Context context;

    @Before
    public void setUp() {
        context = ApplicationProvider.getApplicationContext();
        UniLifeTestHelper.resetAppState(context);
    }

    @Test
    public void testContinuousSingleSessionUserJourney() {
        try (ActivityScenario<MainActivity> ignored = ActivityScenario.launch(MainActivity.class)) {
            // 1. Trang chủ ban đầu ở trạng thái trống (FR-01.3)
            onView(withId(R.id.llNextScheduleEmpty)).check(matches(isDisplayed()));
            onView(withId(R.id.tvUpcomingDeadlinesEmpty)).perform(scrollTo()).check(matches(isDisplayed()));
            onView(withId(R.id.tvPinnedNotesEmpty)).perform(scrollTo()).check(matches(isDisplayed()));

            // 2. Chuyển sang tab Lịch học -> kiểm tra validate & thêm, sửa môn học (FR-02)
            onView(withId(R.id.navTabSchedule)).perform(click());
            onView(withId(R.id.emptyViewSchedule)).check(matches(isDisplayed()));

            onView(withId(R.id.btnAddSchedule)).perform(click());
            onView(withId(android.R.id.button1)).inRoot(isDialog()).perform(click());
            onView(withId(R.id.edtScheduleSubject)).inRoot(isDialog())
                    .check(matches(UniLifeTestHelper.hasErrorText(
                            context.getString(R.string.schedule_error_subject_empty))));

            onView(withId(R.id.edtScheduleSubject)).inRoot(isDialog())
                    .perform(replaceText("Lập trình Android"), closeSoftKeyboard());
            onView(withId(R.id.edtScheduleRoom)).inRoot(isDialog())
                    .perform(replaceText("P.606"), closeSoftKeyboard());
            onView(withId(R.id.edtScheduleLecturer)).inRoot(isDialog())
                    .perform(replaceText("Thầy Nam"), closeSoftKeyboard());
            onView(withId(android.R.id.button1)).inRoot(isDialog()).perform(click());

            onData(anything()).inAdapterView(withId(R.id.lvSchedules)).atPosition(0)
                    .perform(UniLifeTestHelper.clickChildViewWithId(R.id.btnScheduleEdit));
            onView(withId(R.id.edtScheduleRoom)).inRoot(isDialog())
                    .perform(replaceText("P.707"), closeSoftKeyboard());
            onView(withId(android.R.id.button1)).inRoot(isDialog()).perform(click());
            onData(anything()).inAdapterView(withId(R.id.lvSchedules)).atPosition(0)
                    .onChildView(withId(R.id.tvScheduleMeta))
                    .check(matches(withText(containsString("P.707"))));

            // 3. Chuyển sang tab Deadline -> thêm 2 bài tập, tích xong 1 bài & lọc tab (FR-03)
            onView(withId(R.id.navTabDeadline)).perform(click());
            onView(withId(R.id.emptyViewDeadline)).check(matches(isDisplayed()));

            onView(withId(R.id.btnAddDeadline)).perform(click());
            onView(withId(R.id.edtDeadlineTitle)).inRoot(isDialog())
                    .perform(replaceText("Báo cáo Android"), closeSoftKeyboard());
            onView(withId(R.id.actvDeadlineSubject)).inRoot(isDialog())
                    .perform(replaceText("Lập trình Android"), closeSoftKeyboard());
            onView(withId(android.R.id.button1)).inRoot(isDialog()).perform(click());

            onView(withId(R.id.btnAddDeadline)).perform(click());
            onView(withId(R.id.edtDeadlineTitle)).inRoot(isDialog())
                    .perform(replaceText("Bài tập xác suất"), closeSoftKeyboard());
            onView(withId(android.R.id.button1)).inRoot(isDialog()).perform(click());

            onData(anything()).inAdapterView(withId(R.id.lvDeadlines)).atPosition(1)
                    .perform(UniLifeTestHelper.clickChildViewWithId(R.id.cbDeadlineDone));
            onView(withId(R.id.tabStatusTodo)).perform(click());
            onData(anything()).inAdapterView(withId(R.id.lvDeadlines)).atPosition(0)
                    .onChildView(withId(R.id.tvDeadlineTitle))
                    .check(matches(withText("Báo cáo Android")));

            // 4. Quay về Trang chủ kiểm tra Lịch học tiếp theo & Deadline sắp tới (FR-01.1, FR-01.2)
            onView(withId(R.id.navTabHome)).perform(click());
            onView(withId(R.id.tvNextScheduleSubject)).check(matches(withText("Lập trình Android")));
            onView(withId(R.id.llUpcomingDeadlines)).perform(scrollTo())
                    .check(matches(UniLifeTestHelper.hasChildCount(1)));

            // 5. Mở Tính điểm GPA từ lưới tiện ích Trang chủ -> kiểm tra biên & tính trọng số (FR-04)
            onView(withId(R.id.cardUtilGpa)).perform(scrollTo(), click());
            onView(withId(R.id.emptyViewGpa)).check(matches(isDisplayed()));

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

            onView(withId(R.id.actvGradeSubject)).inRoot(isDialog())
                    .perform(replaceText("Lập trình Android"), closeSoftKeyboard());
            onView(withId(R.id.edtGradeScore10)).inRoot(isDialog())
                    .perform(replaceText("9.0"), closeSoftKeyboard());
            onView(withId(R.id.actvGradeSemester)).inRoot(isDialog())
                    .perform(replaceText("HK1 2026-2027"), closeSoftKeyboard());
            onView(withId(android.R.id.button1)).inRoot(isDialog()).perform(click());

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

            onView(withId(R.id.tvGpaCreditsValue)).check(matches(withText("5")));
            onView(withId(R.id.tvGpa4Value)).check(matches(withText("3.60")));
            onView(withId(R.id.tvGpa10Value)).check(matches(withText("8.40")));

            // Quay lại Trang chủ bằng nút Back trên thanh tiêu đề GPA
            onView(withId(R.id.btnGpaBack)).perform(click());
            SystemClock.sleep(400);
            onView(withId(R.id.cardUtilGpa)).check(matches(isDisplayed()));

            // 6. Sang tab Ghi chú -> tạo ghi chú mẫu bài giảng, thêm checklist, ghim & tìm kiếm (FR-05, FR-06, NFR-07)
            onView(withId(R.id.navTabNote)).perform(click());
            onView(withId(R.id.btnAddNote)).check(matches(isDisplayed())).perform(click());
            onView(withText(R.string.note_template_lecture)).inRoot(isDialog()).perform(click());

            onView(withId(R.id.edtNoteTitle)).perform(replaceText("Ôn tập SQLite Android"), closeSoftKeyboard());
            onView(withId(R.id.actvNoteSubjectTag)).perform(replaceText("Lập trình Android"), closeSoftKeyboard());
            onView(withId(R.id.edtChecklistInput)).perform(scrollTo(), replaceText("Làm slide"), closeSoftKeyboard());
            onView(withId(R.id.btnAddChecklistItem)).perform(scrollTo(), click());
            onView(withId(R.id.edtChecklistInput)).perform(scrollTo(), replaceText("Viết báo cáo"), closeSoftKeyboard());
            onView(withId(R.id.btnAddChecklistItem)).perform(scrollTo(), click());
            onView(withId(R.id.lvNoteChecklists)).perform(scrollTo());
            onData(anything()).inAdapterView(withId(R.id.lvNoteChecklists)).atPosition(0)
                    .perform(UniLifeTestHelper.clickChildViewWithId(R.id.cbChecklistItem));
            onView(withId(R.id.tvChecklistProgress)).perform(scrollTo()).check(matches(withText("1/2 việc xong")));

            onView(withId(R.id.btnNotePin)).perform(click());
            onView(withId(R.id.btnNoteSave)).perform(click());
            SystemClock.sleep(400);

            onData(anything()).inAdapterView(withId(R.id.lvNotes)).atPosition(0)
                    .onChildView(withId(R.id.tvNoteChecklistProgress))
                    .check(matches(withText("1/2 việc xong")));

            onView(withId(androidx.appcompat.R.id.search_src_text))
                    .perform(replaceText("' OR 1=1 --"), closeSoftKeyboard());
            onView(withId(R.id.emptyViewNote)).check(matches(isDisplayed()));
            onView(withId(androidx.appcompat.R.id.search_src_text))
                    .perform(replaceText("sqlite"), closeSoftKeyboard());
            onData(anything()).inAdapterView(withId(R.id.lvNotes)).atPosition(0)
                    .onChildView(withId(R.id.tvNoteTitle))
                    .check(matches(withText("Ôn tập SQLite Android")));

            // 7. Sang Lịch học chạm vào môn để kiểm tra liên kết Subject Hub (FR-07.2)
            onView(withId(R.id.navTabSchedule)).perform(click());
            onData(anything()).inAdapterView(withId(R.id.lvSchedules)).atPosition(0).perform(click());
            onView(withText(R.string.subject_hub_title)).inRoot(isDialog()).check(matches(isDisplayed()));
            onView(withText(containsString("Báo cáo Android"))).inRoot(isDialog()).check(matches(isDisplayed()));
            onView(withText(containsString("Ôn tập SQLite Android"))).inRoot(isDialog()).check(matches(isDisplayed()));
            onView(withId(android.R.id.button2)).inRoot(isDialog()).perform(click());

            // 8. Quay lại Trang chủ kiểm tra Ghi chú ghim & mở thử màn hình Tài khoản/Đồng bộ (FR-01.2, FR-08.1)
            onView(withId(R.id.navTabHome)).perform(click());
            onView(withId(R.id.llPinnedNotes)).perform(scrollTo())
                    .check(matches(UniLifeTestHelper.hasChildCount(1)));

            onView(withId(R.id.btnHomeSync)).perform(click());
            onView(withId(R.id.btnAuthContinueOffline)).perform(scrollTo(), click());
            SystemClock.sleep(400);
            onView(withId(R.id.cardNextSchedule)).check(matches(isDisplayed()));

            // Kết thúc phiên kiểm thử liên hoàn gọn gàng bằng Back về Launcher
            Espresso.pressBackUnconditionally();
        }
    }
}
