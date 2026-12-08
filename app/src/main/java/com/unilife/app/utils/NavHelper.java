package com.unilife.app.utils;

import android.app.Activity;
import android.content.Intent;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import com.unilife.app.R;
import com.unilife.app.activity.DeadlineActivity;
import com.unilife.app.activity.MainActivity;
import com.unilife.app.activity.NoteActivity;
import com.unilife.app.activity.ScheduleActivity;

/**
 * Điều hướng thống nhất giữa các màn hình chính bằng {@link Intent#FLAG_ACTIVITY_REORDER_TO_FRONT}
 * để tránh chồng chất Activity trong Back Stack (mục 3.2.1 & Bảng FMEA SRS UniLife v1.0).
 */
public final class NavHelper {

    public static final int TAB_HOME = 0;
    public static final int TAB_SCHEDULE = 1;
    public static final int TAB_DEADLINE = 2;
    public static final int TAB_NOTE = 3;

    private NavHelper() {
    }

    /**
     * Chuyển sang màn hình đích nếu khác màn hình hiện tại, giữ nguyên ngăn xếp Activity gọn nhẹ.
     */
    public static void navigateTo(Activity currentActivity, Class<? extends Activity> targetClass) {
        if (currentActivity == null || targetClass == null) {
            return;
        }
        if (currentActivity.getClass().equals(targetClass)) {
            return;
        }
        Intent intent = new Intent(currentActivity, targetClass);
        intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
        currentActivity.startActivity(intent);
        currentActivity.overridePendingTransition(0, 0);
    }

    /**
     * Gắn sự kiện chuyển tab và tô sáng tab đang hoạt động cho {@code layout_bottom_nav.xml}.
     */
    public static void setupBottomNav(Activity activity, int activeTab) {
        View tabHome = activity.findViewById(R.id.navTabHome);
        View tabSchedule = activity.findViewById(R.id.navTabSchedule);
        View tabDeadline = activity.findViewById(R.id.navTabDeadline);
        View tabNote = activity.findViewById(R.id.navTabNote);

        if (tabHome != null) {
            tabHome.setOnClickListener(v -> navigateTo(activity, MainActivity.class));
        }
        if (tabSchedule != null) {
            tabSchedule.setOnClickListener(v -> navigateTo(activity, ScheduleActivity.class));
        }
        if (tabDeadline != null) {
            tabDeadline.setOnClickListener(v -> navigateTo(activity, DeadlineActivity.class));
        }
        if (tabNote != null) {
            tabNote.setOnClickListener(v -> navigateTo(activity, NoteActivity.class));
        }

        UiUtils.styleBottomNavTab(activity,
                (ImageView) activity.findViewById(R.id.navIconHome),
                (TextView) activity.findViewById(R.id.navLabelHome),
                activeTab == TAB_HOME);
        UiUtils.styleBottomNavTab(activity,
                (ImageView) activity.findViewById(R.id.navIconSchedule),
                (TextView) activity.findViewById(R.id.navLabelSchedule),
                activeTab == TAB_SCHEDULE);
        UiUtils.styleBottomNavTab(activity,
                (ImageView) activity.findViewById(R.id.navIconDeadline),
                (TextView) activity.findViewById(R.id.navLabelDeadline),
                activeTab == TAB_DEADLINE);
        UiUtils.styleBottomNavTab(activity,
                (ImageView) activity.findViewById(R.id.navIconNote),
                (TextView) activity.findViewById(R.id.navLabelNote),
                activeTab == TAB_NOTE);
    }
}
