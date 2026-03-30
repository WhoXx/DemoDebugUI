package com.demo.mockdashboard.contract;

import com.demo.mockdashboard.model.AudioFile;
import com.demo.mockdashboard.model.EnvironmentConfig;

public interface MockContract {
    interface MediaView {
        void showAudioTitle(String title);
        void updatePlayState(boolean isPlaying);
        void updateProgress(int progress, int duration);
    }

    interface MediaPresenter {
        void onPickAudioRequested();
        void onPlayPauseRequested();
        void onSeekRequested(int progress);
        void onAudioSelected(AudioFile audioFile);
    }

    interface EnvironmentView {
        void showConfig(EnvironmentConfig config);
    }

    interface EnvironmentPresenter {
        void onEnvironmentChanged(EnvironmentConfig config);
        EnvironmentConfig loadConfig();
    }
}
