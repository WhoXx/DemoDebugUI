package com.demo.mockdashboard.service;

import android.app.Service;
import android.content.Intent;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Binder;
import android.os.IBinder;

import java.io.IOException;

public class AudioPlayerService extends Service {
    private final IBinder binder = new LocalBinder();
    private MediaPlayer mediaPlayer;
    private Uri currentUri;
    private boolean prepared;
    private boolean autoPlay;
    private int prepareToken;
    private AudioManager audioManager;
    private boolean hasAudioFocus;
    private boolean resumeOnFocusGain;
    private final AudioManager.OnAudioFocusChangeListener focusChangeListener =
        focusChange -> {
            if (focusChange == AudioManager.AUDIOFOCUS_GAIN) {
                if (resumeOnFocusGain && mediaPlayer != null && prepared) {
                    mediaPlayer.start();
                }
                resumeOnFocusGain = false;
                hasAudioFocus = true;
                return;
            }
            if (focusChange == AudioManager.AUDIOFOCUS_LOSS_TRANSIENT) {
                if (mediaPlayer != null && mediaPlayer.isPlaying()) {
                    mediaPlayer.pause();
                    resumeOnFocusGain = true;
                }
                hasAudioFocus = false;
                return;
            }
            if (focusChange == AudioManager.AUDIOFOCUS_LOSS) {
                resumeOnFocusGain = false;
                stop();
                hasAudioFocus = false;
            }
        };

    public class LocalBinder extends Binder {
        public AudioPlayerService getService() {
            return AudioPlayerService.this;
        }
    }

    @Override
    public IBinder onBind(Intent intent) {
        return binder;
    }

    public void prepare(Uri uri) {
        autoPlay = false;
        prepareInternal(uri);
    }

    public void play(Uri uri) {
        autoPlay = true;
        if (!requestAudioFocus()) {
            autoPlay = false;
            return;
        }
        if (mediaPlayer == null || currentUri == null || !currentUri.equals(uri) || !prepared) {
            prepareInternal(uri);
            return;
        }
        mediaPlayer.start();
    }

    public void pause() {
        if (mediaPlayer != null && mediaPlayer.isPlaying()) {
            mediaPlayer.pause();
        }
        resumeOnFocusGain = false;
        abandonAudioFocus();
    }

    public void stop() {
        autoPlay = false;
        currentUri = null;
        resumeOnFocusGain = false;
        releasePlayer();
        abandonAudioFocus();
    }

    public void seekTo(int progress) {
        if (mediaPlayer != null && prepared) {
            mediaPlayer.seekTo(progress);
        }
    }

    public int getDuration() {
        return mediaPlayer != null && prepared ? mediaPlayer.getDuration() : 0;
    }

    public int getCurrentPosition() {
        return mediaPlayer != null && prepared ? mediaPlayer.getCurrentPosition() : 0;
    }

    public boolean isPlaying() {
        return mediaPlayer != null && prepared && mediaPlayer.isPlaying();
    }

    private void prepareInternal(Uri uri) {
        prepareToken++;
        int token = prepareToken;
        releasePlayer();
        currentUri = uri;
        mediaPlayer = new MediaPlayer();
        MediaPlayer player = mediaPlayer;
        mediaPlayer.setOnPreparedListener(mp -> {
            if (token != prepareToken || mp != player) {
                return;
            }
            prepared = true;
            if (autoPlay && hasAudioFocus) {
                mp.start();
            }
        });
        mediaPlayer.setOnCompletionListener(mp -> {
            if (token != prepareToken || mp != player) {
                return;
            }
            autoPlay = false;
        });
        try {
            mediaPlayer.setDataSource(this, uri);
            mediaPlayer.prepareAsync();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void releasePlayer() {
        prepared = false;
        if (mediaPlayer != null) {
            try {
                if (mediaPlayer.isPlaying()) {
                    mediaPlayer.stop();
                }
            } catch (IllegalStateException e) {
                e.printStackTrace();
            }
            mediaPlayer.reset();
            mediaPlayer.release();
            mediaPlayer = null;
        }
    }

    private boolean requestAudioFocus() {
        if (audioManager == null) {
            audioManager = (AudioManager) getSystemService(AUDIO_SERVICE);
        }
        if (audioManager == null) {
            return false;
        }
        int result = audioManager.requestAudioFocus(
            focusChangeListener,
            AudioManager.STREAM_MUSIC,
            AudioManager.AUDIOFOCUS_GAIN
        );
        hasAudioFocus = result == AudioManager.AUDIOFOCUS_REQUEST_GRANTED;
        return hasAudioFocus;
    }

    private void abandonAudioFocus() {
        if (audioManager == null || !hasAudioFocus) {
            return;
        }
        audioManager.abandonAudioFocus(focusChangeListener);
        hasAudioFocus = false;
    }

    @Override
    public void onDestroy() {
        releasePlayer();
        super.onDestroy();
    }
}
