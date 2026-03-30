package com.demo.mockdashboard.ui;

import android.content.Context;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.SeekBar;

import android.widget.TextView;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.demo.mockdashboard.R;
import com.demo.mockdashboard.model.AudioFile;
import com.demo.mockdashboard.ui.adapter.AudioListAdapter;

import java.util.List;

public class MediaControlView extends LinearLayout {
    public interface Listener {
        void onPickAudio();
        void onPlayPause();
        void onSeek(int progress);
        void onTitleChanged(String title);
        void onAudioSelected(AudioFile audioFile, int position);
    }

    private Listener listener;
    private ImageButton playPauseButton;
    private ImageView discImage;
    private ImageView toneArm;
    private EditText titleEdit;
    private SeekBar seekBar;
    private TextView textCurrentTime;
    private TextView textDuration;
    private RecyclerView recyclerView;
    private AudioListAdapter adapter;
    private boolean suppressTitleCallback;
    private Animation discAnimation;
    private static final float TONEARM_PLAY_ROTATION = 0f;
    private static final float TONEARM_PAUSE_ROTATION = -12f;

    public MediaControlView(Context context) {
        super(context);
        init();
    }

    public MediaControlView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public MediaControlView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        LayoutInflater.from(getContext()).inflate(R.layout.layout_media_control, this, true);
        Button pickButton = findViewById(R.id.buttonPickAudio);
        playPauseButton = findViewById(R.id.buttonPlayPause);
        discImage = findViewById(R.id.imageAlbumArt);
        toneArm = findViewById(R.id.imageToneArm);
        titleEdit = findViewById(R.id.editAudioTitle);
        seekBar = findViewById(R.id.seekBar);
        textCurrentTime = findViewById(R.id.textCurrentTime);
        textDuration = findViewById(R.id.textDuration);
        recyclerView = findViewById(R.id.audioListRecyclerView);

        discAnimation = AnimationUtils.loadAnimation(getContext(), R.anim.disc_rotate);

        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()) {
            @Override
            public boolean canScrollVertically() {
                return false;
            }
        });
        adapter = new AudioListAdapter();
        recyclerView.setAdapter(adapter);

        adapter.setListener((audioFile, position) -> {
            adapter.setSelectedPosition(position);
            titleEdit.setText(audioFile.getTitle());
            if (listener != null) {
                listener.onAudioSelected(audioFile, position);
            }
        });

        pickButton.setOnClickListener(v -> {
            if (listener != null) {
                listener.onPickAudio();
            }
        });

        playPauseButton.setOnClickListener(v -> {
            if (listener != null) {
                listener.onPlayPause();
            }
        });

        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser && listener != null) {
                    listener.onSeek(progress);
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
            }
        });

        titleEdit.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                if (suppressTitleCallback) {
                    return;
                }
                if (listener != null) {
                    listener.onTitleChanged(s.toString());
                }
            }
        });

    }

    public void setListener(Listener listener) {
        this.listener = listener;
    }

    public void updatePlayState(boolean isPlaying) {
        playPauseButton.setImageResource(isPlaying ? R.drawable.ic_pause : R.drawable.ic_play);
        playPauseButton.setContentDescription(getContext().getString(isPlaying ? R.string.pause : R.string.play));
        adapter.setPlaying(isPlaying);
        if (discImage != null) {
            if (isPlaying) {
                discImage.startAnimation(discAnimation);
            } else {
                discImage.clearAnimation();
            }
        }
        updateToneArm(isPlaying);
    }

    public void updateProgress(int progress, int duration) {
        seekBar.setMax(Math.max(duration, 0));
        seekBar.setProgress(Math.max(progress, 0));
        textCurrentTime.setText(formatTime(progress));
        textDuration.setText(formatTime(duration));
    }

    private String formatTime(int milliseconds) {
        int seconds = milliseconds / 1000;
        int minutes = seconds / 60;
        seconds = seconds % 60;
        return String.format("%d:%02d", minutes, seconds);
    }

    public void showAudioTitle(String title) {
        suppressTitleCallback = true;
        titleEdit.setText(title);
        titleEdit.setSelection(titleEdit.getText().length());
        suppressTitleCallback = false;
    }

    public String getAudioTitle() {
        return titleEdit.getText().toString();
    }

    public void setAudioList(List<AudioFile> audioList) {
        adapter.setAudioList(audioList);
        recyclerView.setVisibility(audioList != null && !audioList.isEmpty() ? View.VISIBLE : View.GONE);
    }

    public void addAudioFiles(List<AudioFile> newFiles) {
        adapter.addAudioFiles(newFiles);
        recyclerView.setVisibility(View.VISIBLE);
    }

    public void setSelectedPosition(int position) {
        adapter.setSelectedPosition(position);
    }

    public void notifySelectedChanged() {
        adapter.notifySelectedChanged();
    }

    public List<AudioFile> getAudioList() {
        return adapter.getAudioList();
    }

    public AudioFile getSelectedAudio() {
        return adapter.getSelectedAudio();
    }

    private void updateToneArm(boolean isPlaying) {
        if (toneArm == null) {
            return;
        }
        float target = isPlaying ? TONEARM_PLAY_ROTATION : TONEARM_PAUSE_ROTATION;
        toneArm.animate()
            .rotation(target)
            .setDuration(200)
            .start();
    }
}
