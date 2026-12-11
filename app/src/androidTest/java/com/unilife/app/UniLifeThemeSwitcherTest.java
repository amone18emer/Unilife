package com.unilife.app;

import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.unilife.app.activity.MainActivity;
import com.unilife.app.utils.ThemeManager;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import static androidx.test.espresso.Espresso.onData;
import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.RootMatchers.isDialog;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.hamcrest.Matchers.anything;

/**
 * Kiểm thử chuyển đổi 6 chế độ giao diện: Notion Sáng/Tối, Thời tiết Nắng/Mưa, IT & Game.
 */
@RunWith(AndroidJUnit4.class)
public class UniLifeThemeSwitcherTest {

    @Before
    public void resetThemeToDefault() {
        ThemeManager.setCurrentThemeKey(
                androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().getTargetContext(),
                ThemeManager.THEME_NOTION_LIGHT);
    }

    @Test
    public void switchAllSixThemes_updatesMainDashboardCleanly() {
        int[][] steps = {
                {1, R.string.theme_notion_dark},
                {2, R.string.theme_weather_sunny},
                {3, R.string.theme_weather_rainy},
                {4, R.string.theme_style_it},
                {5, R.string.theme_style_game},
                {0, R.string.theme_notion_light}
        };

        try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class)) {
            onView(withId(R.id.tvHomeThemeBadge))
                    .check(matches(withText(R.string.theme_notion_light)));

            for (int[] step : steps) {
                int position = step[0];
                int titleRes = step[1];

                onView(withId(R.id.btnHomeTheme)).perform(click());
                onView(withText(R.string.theme_picker_title)).inRoot(isDialog()).check(matches(isDisplayed()));
                onData(anything()).inRoot(isDialog()).atPosition(position).perform(click());

                onView(withId(R.id.tvHomeThemeBadge)).check(matches(withText(titleRes)));
                onView(withId(R.id.cardNextSchedule)).check(matches(isDisplayed()));
            }
        }
    }
}
