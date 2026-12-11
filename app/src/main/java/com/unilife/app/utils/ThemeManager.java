package com.unilife.app.utils;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.util.TypedValue;

import androidx.appcompat.app.AlertDialog;

import com.unilife.app.R;

/**
 * Quản lý hệ thống đa giao diện kiểu Notion cho UniLife (Offline-First):
 * Light, Dark, Thời tiết Nắng, Thời tiết Mưa, Phong cách IT và Phong cách Game.
 */
public final class ThemeManager {

    private static final String PREF_NAME = "unilife_theme_prefs";
    private static final String KEY_SELECTED_THEME = "selected_theme";

    public static final String THEME_NOTION_LIGHT = "notion_light";
    public static final String THEME_NOTION_DARK = "notion_dark";
    public static final String THEME_WEATHER_SUNNY = "weather_sunny";
    public static final String THEME_WEATHER_RAINY = "weather_rainy";
    public static final String THEME_STYLE_IT = "style_it";
    public static final String THEME_STYLE_GAME = "style_game";

    public static final class ThemeOption {
        public final String key;
        public final int titleRes;
        public final int descRes;

        ThemeOption(String key, int titleRes, int descRes) {
            this.key = key;
            this.titleRes = titleRes;
            this.descRes = descRes;
        }
    }

    private static final ThemeOption[] OPTIONS = {
            new ThemeOption(THEME_NOTION_LIGHT, R.string.theme_notion_light, R.string.theme_desc_notion_light),
            new ThemeOption(THEME_NOTION_DARK, R.string.theme_notion_dark, R.string.theme_desc_notion_dark),
            new ThemeOption(THEME_WEATHER_SUNNY, R.string.theme_weather_sunny, R.string.theme_desc_weather_sunny),
            new ThemeOption(THEME_WEATHER_RAINY, R.string.theme_weather_rainy, R.string.theme_desc_weather_rainy),
            new ThemeOption(THEME_STYLE_IT, R.string.theme_style_it, R.string.theme_desc_style_it),
            new ThemeOption(THEME_STYLE_GAME, R.string.theme_style_game, R.string.theme_desc_style_game),
    };

    private ThemeManager() {
    }

    public static String getCurrentThemeKey(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        return prefs.getString(KEY_SELECTED_THEME, THEME_NOTION_LIGHT);
    }

    public static void setCurrentThemeKey(Context context, String themeKey) {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_SELECTED_THEME, themeKey)
                .apply();
    }

    /**
     * Áp dụng theme đã chọn trước khi gọi {@code setContentView(...)}.
     * Trả về khóa theme vừa áp dụng để Activity đối chiếu trong {@code onResume()}.
     */
    public static String applyTheme(Activity activity, boolean isTabActivity) {
        String key = getCurrentThemeKey(activity);
        activity.setTheme(getStyleResId(key, isTabActivity));
        return key;
    }

    public static boolean isDarkTheme(Context context) {
        TypedValue tv = new TypedValue();
        if (context.getTheme().resolveAttribute(R.attr.unilifeIsDark, tv, true)) {
            return tv.data != 0;
        }
        return false;
    }

    /**
     * Đọc màu thực tế từ attribute của Theme hiện đang áp dụng.
     */
    public static int resolveColor(Context context, int attrResId) {
        TypedValue tv = new TypedValue();
        if (context.getTheme().resolveAttribute(attrResId, tv, true)) {
            if (tv.resourceId != 0) {
                return context.getColor(tv.resourceId);
            }
            return tv.data;
        }
        return context.getColor(R.color.text_primary);
    }

    /**
     * Kiểm tra nếu người dùng đã đổi giao diện ở màn hình khác thì tự động làm mới Activity.
     */
    public static boolean syncThemeIfChanged(Activity activity, String appliedThemeKey) {
        if (appliedThemeKey != null && !appliedThemeKey.equals(getCurrentThemeKey(activity))) {
            activity.recreate();
            return true;
        }
        return false;
    }

    /**
     * Trả về {@code true} nếu ghi chú có màu pastel tùy chỉnh (khác nền mặc định #FFFFFF).
     */
    public static boolean isCustomNoteColor(String colorHex) {
        return colorHex != null
                && !colorHex.trim().isEmpty()
                && !"#FFFFFF".equalsIgnoreCase(colorHex.trim());
    }

    public static int getCurrentThemeTitleRes(Context context) {
        String key = getCurrentThemeKey(context);
        for (ThemeOption option : OPTIONS) {
            if (option.key.equals(key)) {
                return option.titleRes;
            }
        }
        return R.string.theme_notion_light;
    }

    /**
     * Hiển thị hộp thoại chọn nhanh giao diện (Notion Sáng/Tối, Thời tiết, IT, Game)
     * và làm mới Activity ngay khi người dùng chọn chế độ mới.
     */
    public static void showThemePickerDialog(Activity activity) {
        String currentKey = getCurrentThemeKey(activity);
        CharSequence[] labels = new CharSequence[OPTIONS.length];
        int checkedIndex = 0;

        for (int i = 0; i < OPTIONS.length; i++) {
            ThemeOption opt = OPTIONS[i];
            labels[i] = activity.getString(opt.titleRes) + "\n" + activity.getString(opt.descRes);
            if (opt.key.equals(currentKey)) {
                checkedIndex = i;
            }
        }

        new AlertDialog.Builder(activity)
                .setTitle(R.string.theme_picker_title)
                .setSingleChoiceItems(labels, checkedIndex, (dialog, which) -> {
                    String selectedKey = OPTIONS[which].key;
                    dialog.dismiss();
                    if (!selectedKey.equals(currentKey)) {
                        setCurrentThemeKey(activity, selectedKey);
                        activity.recreate();
                    }
                })
                .setNegativeButton(R.string.action_close, null)
                .show();
    }

    private static int getStyleResId(String key, boolean isTabActivity) {
        switch (key) {
            case THEME_NOTION_DARK:
                return isTabActivity ? R.style.Theme_UniLife_Dark_Tab : R.style.Theme_UniLife_Dark;
            case THEME_WEATHER_SUNNY:
                return isTabActivity ? R.style.Theme_UniLife_Sunny_Tab : R.style.Theme_UniLife_Sunny;
            case THEME_WEATHER_RAINY:
                return isTabActivity ? R.style.Theme_UniLife_Rainy_Tab : R.style.Theme_UniLife_Rainy;
            case THEME_STYLE_IT:
                return isTabActivity ? R.style.Theme_UniLife_IT_Tab : R.style.Theme_UniLife_IT;
            case THEME_STYLE_GAME:
                return isTabActivity ? R.style.Theme_UniLife_Game_Tab : R.style.Theme_UniLife_Game;
            case THEME_NOTION_LIGHT:
            default:
                return isTabActivity ? R.style.Theme_UniLife_Tab : R.style.Theme_UniLife;
        }
    }
}
