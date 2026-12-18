package com.unilife.app.reminder;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.unilife.app.R;

/**
 * Dialog nổi gọn nhẹ cho phép chọn nhanh 4 mốc nhắc lại (15p / 30p / 1h / 2h)
 * khi người dùng bấm nút "Nhắc lại…" trên thanh thông báo.
 */
public class SnoozePickerActivity extends AppCompatActivity {

    private static final int[] SNOOZE_MINUTES = {15, 30, 60, 120};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Intent src = getIntent();
        String type = src.getStringExtra(ReminderAlarmReceiver.EXTRA_TYPE);
        long itemId = src.getLongExtra(ReminderAlarmReceiver.EXTRA_ITEM_ID, -1L);
        String title = src.getStringExtra(ReminderAlarmReceiver.EXTRA_TITLE);
        String body = src.getStringExtra(ReminderAlarmReceiver.EXTRA_BODY);
        int notifId = src.getIntExtra(ReminderAlarmReceiver.EXTRA_NOTIFICATION_ID, -1);

        String[] labels = {
                getString(R.string.reminder_snooze_15m),
                getString(R.string.reminder_snooze_30m),
                getString(R.string.reminder_snooze_1h),
                getString(R.string.reminder_snooze_2h)
        };

        new AlertDialog.Builder(this)
                .setTitle(R.string.reminder_snooze_picker_title)
                .setItems(labels, (dialog, which) -> {
                    Intent snoozeIntent = new Intent(this, ReminderAlarmReceiver.class);
                    snoozeIntent.setAction(ReminderAlarmReceiver.ACTION_SNOOZE);
                    snoozeIntent.putExtra(ReminderAlarmReceiver.EXTRA_TYPE, type);
                    snoozeIntent.putExtra(ReminderAlarmReceiver.EXTRA_ITEM_ID, itemId);
                    snoozeIntent.putExtra(ReminderAlarmReceiver.EXTRA_TITLE, title);
                    snoozeIntent.putExtra(ReminderAlarmReceiver.EXTRA_BODY, body);
                    snoozeIntent.putExtra(ReminderAlarmReceiver.EXTRA_NOTIFICATION_ID, notifId);
                    snoozeIntent.putExtra(ReminderAlarmReceiver.EXTRA_SNOOZE_MINUTES, SNOOZE_MINUTES[which]);
                    sendBroadcast(snoozeIntent);
                    finish();
                })
                .setNegativeButton(R.string.action_cancel, (dialog, which) -> finish())
                .setOnCancelListener(dialog -> finish())
                .show();
    }
}
