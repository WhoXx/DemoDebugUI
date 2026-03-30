package com.demo.mockdashboard.presenter;

import com.demo.mockdashboard.contract.MockContract;
import com.demo.mockdashboard.model.AudioFile;
import com.demo.mockdashboard.model.MockState;
import com.demo.mockdashboard.service.AudioPlayerService;

public class MediaPresenter implements MockContract.MediaPresenter {
    private final MockContract.MediaView view;
    private final MockState state;
    private AudioPlayerService audioService;
    private AudioFile currentAudio;
    private boolean shouldResume;

    public MediaPresenter(MockContract.MediaView view) {
        this.view = view;
        this.state = new MockState();
    }

    public void bindService(AudioPlayerService service) {
        this.audioService = service;
    }

    @Override
    public void onPickAudioRequested() {
        // Handled by Activity.
    }

    @Override
    public void onPlayPauseRequested() {
        if (audioService == null) {
            return;
        }
        if (state.isPlaying()) {
            audioService.pause();
            state.setPlaying(false);
            shouldResume = false;
        } else if (currentAudio != null) {
            audioService.play(currentAudio.getUri());
            state.setPlaying(true);
            shouldResume = true;
        }
        view.updatePlayState(state.isPlaying());
    }

    @Override
    public void onSeekRequested(int progress) {
        if (audioService != null) {
            audioService.seekTo(progress);
        }
    }

    @Override
    public void onAudioSelected(AudioFile audioFile) {
        currentAudio = audioFile;
        view.showAudioTitle(audioFile.getTitle());
        if (audioService != null) {
            audioService.stop();
            audioService.play(audioFile.getUri());
            state.setPlaying(true);
            shouldResume = true;
            view.updatePlayState(true);
        }
    }

    public void resumeIfNeeded() {
        if (!shouldResume || currentAudio == null || audioService == null) {
            return;
        }
        if (audioService.isPlaying()) {
            return;
        }
        audioService.play(currentAudio.getUri());
        state.setPlaying(true);
        view.updatePlayState(true);
    }

    public int getDuration() {
        return audioService == null ? 0 : audioService.getDuration();
    }

    public int getCurrentPosition() {
        return audioService == null ? 0 : audioService.getCurrentPosition();
    }

    public boolean isPlaying() {
        return state.isPlaying();
    }

    public void stop() {
        if (audioService != null) {
            audioService.stop();
        }
        state.setPlaying(false);
        shouldResume = false;
    }
}
