package com.unilife.app.reminder;

import android.content.Context;
import android.media.AudioManager;
import android.os.Handler;
import android.os.Looper;
import android.speech.tts.TextToSpeech;
import android.speech.tts.UtteranceProgressListener;

import java.util.Locale;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Quản lý đọc thông báo thành tiếng bằng {@link TextToSpeech} tiếng Việt ({@code vi-VN}),
 * tự động tôn trọng khung giờ yên tĩnh (22:00–06:30) và chế độ im lặng/rung của thiết bị.
 */
public final class TtsSpeakerManager {

    private static final long SAFETY_TIMEOUT_MS = 12_000L;

    private TtsSpeakerManager() {
    }

    /**
     * Đọc văn bản một lần rồi tự giải phóng {@link TextToSpeech}.
     *
     * @param onFinished Callback luôn được gọi tối đa 1 lần (khi đọc xong, lỗi, hoặc bị bỏ qua)
     *                   để {@code BroadcastReceiver.PendingResult.finish()} không bị treo.
     */
    public static void speakOnce(Context context, String text, Runnable onFinished) {
        Context appContext = context.getApplicationContext();
        AtomicBoolean completed = new AtomicBoolean(false);
        Runnable finishOnce = () -> {
            if (completed.compareAndSet(false, true) && onFinished != null) {
                onFinished.run();
            }
        };

        if (text == null || text.trim().isEmpty() || !shouldSpeakNow(appContext)) {
            finishOnce.run();
            return;
        }

        Handler mainHandler = new Handler(Looper.getMainLooper());
        final TextToSpeech[] ttsHolder = new TextToSpeech[1];

        Runnable cleanup = () -> {
            if (ttsHolder[0] != null) {
                try {
                    ttsHolder[0].stop();
                    ttsHolder[0].shutdown();
                } catch (Exception ignored) {
                }
                ttsHolder[0] = null;
            }
            finishOnce.run();
        };

        mainHandler.postDelayed(cleanup, SAFETY_TIMEOUT_MS);

        try {
            ttsHolder[0] = new TextToSpeech(appContext, status -> {
                TextToSpeech tts = ttsHolder[0];
                if (tts == null || status != TextToSpeech.SUCCESS) {
                    mainHandler.removeCallbacks(cleanup);
                    cleanup.run();
                    return;
                }

                Locale viLocale = new Locale("vi", "VN");
                int langResult = tts.setLanguage(viLocale);
                if (langResult == TextToSpeech.LANG_MISSING_DATA
                        || langResult == TextToSpeech.LANG_NOT_SUPPORTED) {
                    int fallbackResult = tts.setLanguage(Locale.getDefault());
                    if (fallbackResult == TextToSpeech.LANG_MISSING_DATA
                            || fallbackResult == TextToSpeech.LANG_NOT_SUPPORTED) {
                        mainHandler.removeCallbacks(cleanup);
                        cleanup.run();
                        return;
                    }
                }

                String utteranceId = UUID.randomUUID().toString();
                tts.setOnUtteranceProgressListener(new UtteranceProgressListener() {
                    @Override
                    public void onStart(String id) {
                    }

                    @Override
                    public void onDone(String id) {
                        mainHandler.removeCallbacks(cleanup);
                        mainHandler.post(cleanup);
                    }

                    @Override
                    public void onError(String id) {
                        mainHandler.removeCallbacks(cleanup);
                        mainHandler.post(cleanup);
                    }
                });

                int speakStatus = tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, utteranceId);
                if (speakStatus == TextToSpeech.ERROR) {
                    mainHandler.removeCallbacks(cleanup);
                    cleanup.run();
                }
            });
        } catch (Exception e) {
            mainHandler.removeCallbacks(cleanup);
            cleanup.run();
        }
    }

    public static boolean shouldSpeakNow(Context context) {
        ReminderPrefs prefs = new ReminderPrefs(context);
        if (!prefs.isTtsEnabled()) {
            return false;
        }
        if (ReminderTimeCalculator.isQuietHours(System.currentTimeMillis())) {
            return false;
        }
        AudioManager audioManager = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
        if (audioManager != null && audioManager.getRingerMode() != AudioManager.RINGER_MODE_NORMAL) {
            return false;
        }
        return true;
    }
}
