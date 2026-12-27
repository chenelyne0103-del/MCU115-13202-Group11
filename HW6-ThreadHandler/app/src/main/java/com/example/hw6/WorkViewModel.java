package com.example.hw6;

import android.app.Application;
import android.content.Context;
import android.database.Cursor;
import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.provider.OpenableColumns;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

public class WorkViewModel extends AndroidViewModel {
    // Demo: 5 seconds preparing, then 100 steps at 200 ms per step.
    static final long PREPARE_MS = 5000L, STEP_MS = 200L;

    private final HandlerThread thread = new HandlerThread("HW6-Worker");
    private final Handler worker;
    private final Handler main = new Handler(Looper.getMainLooper());
    private final MutableLiveData<WorkState> state =
            new MutableLiveData<>(new WorkState(WorkState.Phase.IDLE, 0));
    private final MutableLiveData<String> musicLabel = new MutableLiveData<>("尚未選擇音檔");
    private final MutableLiveData<String> audioStatus = new MutableLiveData<>("");
    // All state and media operations run on the main thread.
    private int runId = 0;
    private Uri musicUri;
    private MediaPlayer player;

    public WorkViewModel(@NonNull Application app) {
        super(app);
        thread.start();
        worker = new Handler(thread.getLooper());
        String saved = app.getSharedPreferences("hw6_settings", Context.MODE_PRIVATE).getString("musicUri", "");
        if (!saved.isEmpty()) {
            musicUri = Uri.parse(saved);
            musicLabel.setValue(displayName(musicUri));
        }
    }

    LiveData<WorkState> state() { return state; }
    LiveData<String> musicLabel() { return musicLabel; }
    LiveData<String> audioStatus() { return audioStatus; }
    private WorkState now() { return state.getValue(); }

    boolean start() {
        if (now().active()) return false;
        final int thisRun = ++runId;
        stopAudio();
        state.setValue(new WorkState(WorkState.Phase.PREPARING, 0));
        audioStatus.setValue("準備完成後開始播放");
        // HandlerThread schedules work without blocking or sleeping on the UI.
        worker.postDelayed(() -> main.post(() -> beginWork(thisRun)), PREPARE_MS);
        return true;
    }

    private void beginWork(int id) {
        if (id != runId || now().phase != WorkState.Phase.PREPARING) return;
        state.setValue(new WorkState(WorkState.Phase.WORKING, 0));
        startAudio(id);
        scheduleStep(id, 1);
    }

    private void scheduleStep(int id, int percent) {
        worker.postDelayed(() -> main.post(() -> {
            if (id != runId || now().phase != WorkState.Phase.WORKING) return;
            if (percent == 100) {
                stopAudio();
                audioStatus.setValue("音樂已停止");
                state.setValue(new WorkState(WorkState.Phase.FINISHED, 100));
            } else {
                state.setValue(new WorkState(WorkState.Phase.WORKING, percent));
                scheduleStep(id, percent + 1);
            }
        }), STEP_MS);
    }

    void cancel() {
        if (!now().active()) return;
        ++runId; // Reject callbacks already queued by a previous run.
        worker.removeCallbacksAndMessages(null);
        main.removeCallbacksAndMessages(null);
        stopAudio();
        audioStatus.setValue("音樂已停止");
        state.setValue(new WorkState(WorkState.Phase.CANCELED, now().progress));
    }

    void setMusic(Uri uri) {
        if (now().active()) return;
        musicUri = uri;
        getApplication().getSharedPreferences("hw6_settings", Context.MODE_PRIVATE)
                .edit().putString("musicUri", uri.toString()).apply();
        musicLabel.setValue(displayName(uri));
        audioStatus.setValue("已選擇音檔");
    }

    private String displayName(Uri uri) {
        try (Cursor c = getApplication().getContentResolver()
                .query(uri, new String[]{OpenableColumns.DISPLAY_NAME}, null, null, null)) {
            if (c != null && c.moveToFirst()) return c.getString(0);
        } catch (RuntimeException ignored) { }
        return "已選擇音檔";
    }

    void reportAudio(String status) { audioStatus.setValue(status); }

    private void startAudio(int id) {
        if (musicUri == null) {
            audioStatus.setValue("未選擇音樂，背景工作仍會執行");
            return;
        }
        try {
            MediaPlayer current = new MediaPlayer();
            player = current;
            current.setAudioAttributes(new AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build());
            current.setDataSource(getApplication(), musicUri);
            current.setLooping(true);
            current.setOnPreparedListener(mp -> {
                if (id != runId || player != mp || now().phase != WorkState.Phase.WORKING) return;
                try {
                    mp.start();
                    audioStatus.setValue("♫ 背景音樂播放中");
                } catch (IllegalStateException ex) {
                    stopAudio();
                    audioStatus.setValue("音樂無法播放");
                }
            });
            current.setOnErrorListener((mp, what, extra) -> {
                if (player == mp) {
                    stopAudio();
                    audioStatus.setValue("音檔無法播放，請重新選擇");
                }
                return true;
            });
            audioStatus.setValue("讀取背景音樂中…");
            current.prepareAsync();
        } catch (Exception ex) {
            stopAudio();
            audioStatus.setValue("音檔無法讀取，請重新選擇");
        }
    }

    private void stopAudio() {
        MediaPlayer old = player;
        player = null;
        if (old != null) {
            old.setOnPreparedListener(null);
            old.setOnErrorListener(null);
            old.release();
        }
    }

    @Override protected void onCleared() {
        ++runId;
        worker.removeCallbacksAndMessages(null);
        main.removeCallbacksAndMessages(null);
        stopAudio();
        thread.quitSafely();
        super.onCleared();
    }
}
