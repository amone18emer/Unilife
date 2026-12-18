package com.unilife.app.reminder;

import android.app.TimePickerDialog;
import android.content.Context;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;

import com.unilife.app.R;
import com.unilife.app.utils.DateTimeUtils;

/**
 * Hiển thị hộp thoại cấu hình Báo cáo đầu ngày (mặc định 06:00) và đọc thông báo thành tiếng (TTS).
 */
public final class ReminderSettingsDialogHelper {

    private ReminderSettingsDialogHelper() {
    }

    public static void show(Context context) {
        ReminderPrefs prefs = new ReminderPrefs(context);
        final int[] chosenHour = {prefs.getDailyDigestHour()};
        final int[] chosenMinute = {prefs.getDailyDigestMinute()};

        int pad = Math.round(16 * context.getResources().getDisplayMetrics().density);
        LinearLayout container = new LinearLayout(context);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(pad, pad / 2, pad, 0);

        CheckBox cbDigest = new CheckBox(context);
        cbDigest.setText(R.string.reminder_settings_digest_enable);
        cbDigest.setChecked(prefs.isDailyDigestEnabled());
        container.addView(cbDigest);

        Button btnPickTime = new Button(context);
        btnPickTime.setText(context.getString(
                R.string.reminder_settings_digest_time,
                DateTimeUtils.formatTime(chosenHour[0], chosenMinute[0])));
        btnPickTime.setOnClickListener(v -> new TimePickerDialog(
                context,
                (view, hourOfDay, minute) -> {
                    chosenHour[0] = hourOfDay;
                    chosenMinute[0] = minute;
                    btnPickTime.setText(context.getString(
                            R.string.reminder_settings_digest_time,
                            DateTimeUtils.formatTime(hourOfDay, minute)));
                },
                chosenHour[0], chosenMinute[0], true).show());
        container.addView(btnPickTime);

        CheckBox cbTts = new CheckBox(context);
        cbTts.setText(R.string.reminder_settings_tts_enable);
        cbTts.setChecked(prefs.isTtsEnabled());
        container.addView(cbTts);

        TextView tvNote = new TextView(context);
        tvNote.setText(R.string.reminder_settings_tts_note);
        tvNote.setTextSize(12f);
        tvNote.setPadding(0, pad / 2, 0, 0);
        container.addView(tvNote);

        new AlertDialog.Builder(context)
                .setTitle(R.string.reminder_settings_title)
                .setView(container)
                .setPositiveButton(R.string.action_save, (dialog, which) -> {
                    prefs.setDailyDigestEnabled(cbDigest.isChecked());
                    prefs.setDailyDigestTime(chosenHour[0], chosenMinute[0]);
                    prefs.setTtsEnabled(cbTts.isChecked());
                    ReminderScheduler.scheduleDailyDigest(context);
                    Toast.makeText(context, R.string.reminder_settings_saved, Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(R.string.action_cancel, null)
                .show();
    }
}
