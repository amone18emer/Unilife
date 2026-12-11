package com.unilife.app.activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;

import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.unilife.app.R;
import com.unilife.app.sync.FirebaseSyncManager;
import com.unilife.app.sync.SyncPrefs;
import com.unilife.app.utils.DateTimeUtils;
import com.unilife.app.utils.ThemeManager;
import com.unilife.app.utils.UiUtils;

/**
 * MH-08: Màn hình Cài đặt & Đồng bộ đám mây Firebase (FR-08.3, FR-08.4, FR-08.5, SF-05, LG-05).
 */
public class SyncActivity extends AppCompatActivity {

    private TextView tvEmail;
    private TextView tvStatusBadge;
    private TextView tvLastTime;
    private TextView tvPendingCount;
    private TextView tvCurrentTheme;
    private SwitchCompat swAutoSync;
    private ProgressBar pbLoading;
    private MaterialButton btnSyncNow;
    private MaterialButton btnLogout;

    private FirebaseSyncManager syncManager;
    private SyncPrefs syncPrefs;
    private String appliedThemeKey;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        appliedThemeKey = ThemeManager.applyTheme(this, false);
        super.onCreate(savedInstanceState);

        if (FirebaseAuth.getInstance().getCurrentUser() == null) {
            redirectToAuth();
            return;
        }

        setContentView(R.layout.activity_sync);

        syncManager = new FirebaseSyncManager(this);
        syncPrefs = syncManager.getSyncPrefs();

        bindViews();
        setupActions();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (ThemeManager.syncThemeIfChanged(this, appliedThemeKey)) {
            return;
        }
        if (FirebaseAuth.getInstance().getCurrentUser() == null) {
            redirectToAuth();
            return;
        }
        refreshSyncStatus();
    }

    private void bindViews() {
        tvEmail = findViewById(R.id.tvSyncEmail);
        tvStatusBadge = findViewById(R.id.tvSyncStatusBadge);
        tvLastTime = findViewById(R.id.tvSyncLastTime);
        tvPendingCount = findViewById(R.id.tvSyncPendingCount);
        tvCurrentTheme = findViewById(R.id.tvSyncCurrentTheme);
        swAutoSync = findViewById(R.id.swAutoSync);
        pbLoading = findViewById(R.id.pbSyncLoading);
        btnSyncNow = findViewById(R.id.btnSyncNow);
        btnLogout = findViewById(R.id.btnSyncLogout);

        swAutoSync.setChecked(syncPrefs.isAutoSyncEnabled());
    }

    private void setupActions() {
        findViewById(R.id.btnSyncBack).setOnClickListener(v -> finish());
        findViewById(R.id.cardSyncTheme).setOnClickListener(v -> ThemeManager.showThemePickerDialog(this));
        findViewById(R.id.btnSyncChangeTheme).setOnClickListener(v -> ThemeManager.showThemePickerDialog(this));

        swAutoSync.setOnCheckedChangeListener((buttonView, isChecked) ->
                syncPrefs.setAutoSyncEnabled(isChecked));

        btnSyncNow.setOnClickListener(v -> triggerManualSync());
        btnLogout.setOnClickListener(v -> confirmAndLogout());
    }

    private void refreshSyncStatus() {
        if (tvCurrentTheme != null) {
            tvCurrentTheme.setText(ThemeManager.getCurrentThemeTitleRes(this));
        }
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            return;
        }
        String email = user.getEmail();
        tvEmail.setText((email != null && !email.trim().isEmpty())
                ? email : getString(R.string.sync_account_unknown));

        long lastSyncAt = syncPrefs.getLastSyncAt(user.getUid());
        tvLastTime.setText(lastSyncAt > 0L
                ? DateTimeUtils.formatSyncDateTime(lastSyncAt)
                : getString(R.string.sync_last_sync_never));

        int pendingCount = syncManager.getPendingCount();
        tvPendingCount.setText(getString(R.string.sync_pending_count_value, pendingCount));

        boolean online = syncManager.isNetworkAvailable();
        if (!online) {
            tvStatusBadge.setText(R.string.sync_status_offline);
            UiUtils.applyThemedChipStyle(tvStatusBadge, R.attr.unilifeStatusWarning, R.attr.unilifeStatusWarningBg);
        } else if (pendingCount > 0) {
            tvStatusBadge.setText(getString(R.string.sync_status_pending, pendingCount));
            UiUtils.applyThemedChipStyle(tvStatusBadge, R.attr.unilifePrimary, R.attr.unilifePrimaryLight);
        } else if (lastSyncAt > 0L) {
            tvStatusBadge.setText(getString(R.string.sync_status_synced_at,
                    DateTimeUtils.formatTimestampHHmm(lastSyncAt)));
            UiUtils.applyThemedChipStyle(tvStatusBadge, R.attr.unilifeStatusSuccess, R.attr.unilifeStatusSuccessBg);
        } else {
            tvStatusBadge.setText(R.string.sync_status_ready);
            UiUtils.applyThemedChipStyle(tvStatusBadge, R.attr.unilifePrimary, R.attr.unilifePrimaryLight);
        }
    }

    private void triggerManualSync() {
        if (!syncManager.isNetworkAvailable()) {
            Toast.makeText(this, R.string.sync_error_no_network, Toast.LENGTH_LONG).show();
            refreshSyncStatus();
            return;
        }

        setSyncingState(true);
        syncManager.syncNow(new FirebaseSyncManager.SyncCallback() {
            @Override
            public void onSuccess(FirebaseSyncManager.SyncResult result) {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                setSyncingState(false);
                refreshSyncStatus();
                Toast.makeText(SyncActivity.this,
                        getString(R.string.sync_success_summary,
                                result.getPushedCount(), result.getPulledCount()),
                        Toast.LENGTH_LONG).show();
            }

            @Override
            public void onError(FirebaseSyncManager.SyncErrorType errorType, String message) {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                setSyncingState(false);
                refreshSyncStatus();
                Toast.makeText(SyncActivity.this, message, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void confirmAndLogout() {
        int pendingCount = syncManager.getPendingCount();
        if (pendingCount > 0) {
            new AlertDialog.Builder(this)
                    .setTitle(R.string.sync_logout_warning_title)
                    .setMessage(getString(R.string.sync_logout_warning_message, pendingCount))
                    .setPositiveButton(R.string.sync_logout_confirm_btn, (dialog, which) -> performLogout())
                    .setNegativeButton(R.string.action_cancel, null)
                    .show();
        } else {
            performLogout();
        }
    }

    private void performLogout() {
        FirebaseAuth.getInstance().signOut();
        Toast.makeText(this, R.string.sync_logout_success, Toast.LENGTH_SHORT).show();
        finish();
    }

    private void setSyncingState(boolean syncing) {
        pbLoading.setVisibility(syncing ? View.VISIBLE : View.GONE);
        btnSyncNow.setEnabled(!syncing);
        btnSyncNow.setText(syncing ? R.string.sync_btn_syncing : R.string.sync_btn_now);
        btnLogout.setEnabled(!syncing);
    }

    private void redirectToAuth() {
        startActivity(new Intent(this, AuthActivity.class));
        finish();
    }
}
