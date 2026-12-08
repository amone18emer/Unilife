package com.unilife.app.utils;

import android.app.Activity;
import android.content.Intent;

/**
 * Điều hướng thống nhất giữa các màn hình chính bằng {@link Intent#FLAG_ACTIVITY_REORDER_TO_FRONT}
 * để tránh chồng chất Activity trong Back Stack (mục 3.2.1 & Bảng FMEA SRS UniLife v1.0).
 */
public final class NavHelper {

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
}
