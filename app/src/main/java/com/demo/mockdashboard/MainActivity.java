package com.demo.mockdashboard;

import android.content.ComponentName;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.media.AudioManager;
import android.provider.DocumentsContract;
import android.provider.OpenableColumns;

import android.view.View;
import android.view.WindowInsets;
import android.view.WindowInsetsController;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.demo.mockdashboard.contract.MockContract;
import com.demo.mockdashboard.model.AudioFile;
import com.demo.mockdashboard.model.EnvironmentConfig;
import com.demo.mockdashboard.presenter.EnvironmentPresenter;
import com.demo.mockdashboard.presenter.MediaPresenter;
import com.demo.mockdashboard.service.AudioPlayerService;
import com.demo.mockdashboard.ui.EnvironmentSandboxView;
import com.demo.mockdashboard.ui.MediaControlView;
import com.demo.mockdashboard.util.AiKeyManager;
import com.demo.mockdashboard.util.AiLitBusinessInitializer;
import com.demo.mockdashboard.util.SharedPreferencesUtil;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity implements MockContract.MediaView {
    private static final int REQUEST_PICK_AUDIO = 1001;

    private MediaControlView mediaControlView;
    private MediaPresenter mediaPresenter;
    private EnvironmentPresenter environmentPresenter;
    private AudioPlayerService audioService;
    private boolean isBound;
    private int currentSelectedIndex = -1;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable progressUpdater = new Runnable() {
        @Override
        public void run() {
            if (mediaPresenter != null) {
                int duration = mediaPresenter.getDuration();
                int position = mediaPresenter.getCurrentPosition();
                mediaControlView.updateProgress(position, duration);
            }
            handler.postDelayed(this, 500);
        }
    };

    private final ServiceConnection connection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            AudioPlayerService.LocalBinder binder = (AudioPlayerService.LocalBinder) service;
            audioService = binder.getService();
            mediaPresenter.bindService(audioService);
            isBound = true;
            loadSavedAudioList();
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            audioService = null;
            isBound = false;
        }
    };

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        hideSystemUI();

        AiLitBusinessInitializer.init(getApplication());

        mediaControlView = findViewById(R.id.mediaControlView);
        EnvironmentSandboxView environmentSandboxView = findViewById(R.id.environmentSandboxView);

        mediaPresenter = new MediaPresenter(this);
        mediaControlView.setListener(new MediaControlView.Listener() {
            @Override
            public void onPickAudio() {
                stopAllAudioPlayback();
                openAudioPicker();
            }

            @Override
            public void onPlayPause() {
                mediaPresenter.onPlayPauseRequested();
            }

            @Override
            public void onSeek(int progress) {
                mediaPresenter.onSeekRequested(progress);
            }

            @Override
    public void onTitleChanged(String title) {
        AudioFile selectedAudio = mediaControlView.getSelectedAudio();
        if (selectedAudio != null) {
            renameSelectedAudioFile(selectedAudio, title);
        }
        updateAudioTitle(title);
        saveAudioList();
    }

            @Override
            public void onAudioSelected(AudioFile audioFile, int position) {
                currentSelectedIndex = position;
                playAudio(audioFile);
                saveAudioList();
            }
        });

        EnvironmentPresenter environmentPresenter = new EnvironmentPresenter(this);
        environmentSandboxView.setPresenter(environmentPresenter);
        this.environmentPresenter = environmentPresenter;
    }

    private void loadSavedAudioList() {
        List<AudioFile> savedList = SharedPreferencesUtil.loadAudioList(this);
        int savedIndex = SharedPreferencesUtil.loadAudioSelectedIndex(this);

        List<AudioFile> validList = new ArrayList<>();
        int validIndex = -1;
        int validCount = 0;

        for (int i = 0; i < savedList.size(); i++) {
            AudioFile audio = savedList.get(i);
            if (checkUriPermission(audio.getUri())) {
                validList.add(audio);
                if (i == savedIndex) {
                    validIndex = validCount;
                }
                validCount++;
            }
        }

        if (!validList.isEmpty()) {
            mediaControlView.setAudioList(validList);
            if (validIndex >= 0 && validIndex < validList.size()) {
                currentSelectedIndex = validIndex;
                mediaControlView.setSelectedPosition(validIndex);
                AudioFile audio = validList.get(validIndex);
                mediaControlView.showAudioTitle(audio.getTitle());
                mediaPresenter.onAudioSelected(audio);
            }
        }
    }

    private boolean checkUriPermission(Uri uri) {
        try {
            getContentResolver().openInputStream(uri).close();
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private void saveAudioList() {
        List<AudioFile> audioList = mediaControlView.getAudioList();
        SharedPreferencesUtil.saveAudioList(this, audioList, currentSelectedIndex);
    }

    private void updateAudioTitle(String title) {
        if (environmentPresenter != null) {
            EnvironmentConfig currentConfig = environmentPresenter.loadConfig();
            EnvironmentConfig newConfig = new EnvironmentConfig(
                currentConfig.getTimeOfDay(),
                currentConfig.getWeather(),
                currentConfig.getTraffic(),
                currentConfig.getLanguage(),
                title != null ? title : ""
            );
            environmentPresenter.onEnvironmentChanged(newConfig);
        }
    }

    private void playAudio(AudioFile audioFile) {
        mediaPresenter.onAudioSelected(audioFile);
        updateAudioTitle(audioFile.getTitle());
    }

    @Override
    protected void onStart() {
        super.onStart();
        startService(new Intent(this, AudioPlayerService.class));
        bindService(new Intent(this, AudioPlayerService.class), connection, Context.BIND_AUTO_CREATE);
        handler.post(progressUpdater);
    }

    @Override
    protected void onStop() {
        super.onStop();
        handler.removeCallbacks(progressUpdater);
        saveAudioList();
        if (isBound) {
            unbindService(connection);
            isBound = false;
        }
    }

    private void openAudioPicker() {
        stopAllAudioPlayback();
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("audio/*");
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        intent.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
        intent.addFlags(Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
        intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
        startActivityForResult(intent, REQUEST_PICK_AUDIO);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_PICK_AUDIO && resultCode == RESULT_OK && data != null) {
            stopAllAudioPlayback();
            List<AudioFile> newFiles = new ArrayList<>();

            if (data.getClipData() != null) {
                int count = data.getClipData().getItemCount();
                for (int i = 0; i < count; i++) {
                    Uri uri = data.getClipData().getItemAt(i).getUri();
                    takePersistablePermission(uri, data);
                    String title = resolveDisplayName(uri);
                    newFiles.add(new AudioFile(uri, title));
                }
            } else if (data.getData() != null) {
                Uri uri = data.getData();
                takePersistablePermission(uri, data);
                String title = resolveDisplayName(uri);
                newFiles.add(new AudioFile(uri, title));
            }

            if (!newFiles.isEmpty()) {
                mediaControlView.setAudioList(newFiles);
                currentSelectedIndex = 0;
                mediaControlView.setSelectedPosition(0);
                AudioFile firstNew = newFiles.get(0);
                mediaControlView.showAudioTitle(firstNew.getTitle());
                stopAllAudioPlayback();
                playAudio(firstNew);
                saveAudioList();
            }
        }
    }

    private void takePersistablePermission(Uri uri, Intent data) {
        int flags = data.getFlags()
            & (Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
        try {
            getContentResolver().takePersistableUriPermission(uri, flags);
        } catch (SecurityException e) {
            e.printStackTrace();
        }
    }

    private String resolveDisplayName(Uri uri) {
        ContentResolver resolver = getContentResolver();
        String name = "audio";
        try (Cursor cursor = resolver.query(uri, null, null, null, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                int nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                if (nameIndex >= 0) {
                    name = cursor.getString(nameIndex);
                }
            }
        }
        return name;
    }

    private void renameSelectedAudioFile(AudioFile audioFile, String title) {
        if (audioFile == null || title == null) {
            return;
        }
        String trimmed = title.trim();
        if (trimmed.isEmpty()) {
            return;
        }
        Uri uri = audioFile.getUri();
        String currentName = resolveDisplayName(uri);
        String adjustedName = normalizeToMp3(trimmed);
        if (adjustedName.equals(currentName)) {
            audioFile.setTitle(adjustedName);
            mediaControlView.notifySelectedChanged();
            return;
        }
        try {
            Uri newUri = DocumentsContract.renameDocument(getContentResolver(), uri, adjustedName);
            if (newUri != null) {
                audioFile.setUri(newUri);
            }
            audioFile.setTitle(adjustedName);
            mediaControlView.notifySelectedChanged();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private String normalizeToMp3(String desiredName) {
        String baseName = desiredName;
        int dotIndex = desiredName.lastIndexOf('.');
        if (dotIndex > 0) {
            baseName = desiredName.substring(0, dotIndex);
        }
        return baseName + ".mp3";
    }

    @Override
    public void showAudioTitle(String title) {
        mediaControlView.showAudioTitle(title);
    }

    @Override
    public void updatePlayState(boolean isPlaying) {
        mediaControlView.updatePlayState(isPlaying);
    }

    @Override
    public void updateProgress(int progress, int duration) {
        mediaControlView.updateProgress(progress, duration);
    }

    private void stopAllAudioPlayback() {
        mediaPresenter.stop();
        if (audioService != null) {
            audioService.stop();
        }
        updatePlayState(false);
        AudioManager audioManager = (AudioManager) getSystemService(Context.AUDIO_SERVICE);
        if (audioManager != null) {
            audioManager.requestAudioFocus(null, AudioManager.STREAM_MUSIC,
                AudioManager.AUDIOFOCUS_GAIN_TRANSIENT);
            audioManager.abandonAudioFocus(null);
        }
    }

    private void hideSystemUI() {
        getWindow().setDecorFitsSystemWindows(false);
        WindowInsetsController controller = getWindow().getInsetsController();
        if (controller != null) {
            controller.hide(WindowInsets.Type.statusBars() | WindowInsets.Type.navigationBars());
            controller.setSystemBarsBehavior(WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
        }
    }
}
