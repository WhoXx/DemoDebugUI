package com.demo.mockdashboard.ui.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.demo.mockdashboard.R;
import com.demo.mockdashboard.model.AudioFile;

import java.util.ArrayList;
import java.util.List;

public class AudioListAdapter extends RecyclerView.Adapter<AudioListAdapter.ViewHolder> {
    private final List<AudioFile> audioList = new ArrayList<>();
    private int selectedPosition = -1;
    private boolean isPlaying;
    private OnAudioClickListener listener;

    public interface OnAudioClickListener {
        void onAudioClick(AudioFile audioFile, int position);
    }

    public void setListener(OnAudioClickListener listener) {
        this.listener = listener;
    }

    public void setAudioList(List<AudioFile> list) {
        audioList.clear();
        if (list != null) {
            audioList.addAll(list);
        }
        selectedPosition = -1;
        notifyDataSetChanged();
    }

    public void addAudioFiles(List<AudioFile> newFiles) {
        int startPos = audioList.size();
        audioList.addAll(newFiles);
        notifyItemRangeInserted(startPos, newFiles.size());
    }

    public void setSelectedPosition(int position) {
        int oldPos = selectedPosition;
        selectedPosition = position;
        if (oldPos >= 0) {
            notifyItemChanged(oldPos);
        }
        if (position >= 0) {
            notifyItemChanged(position);
        }
    }

    public void setPlaying(boolean playing) {
        if (isPlaying == playing) {
            return;
        }
        isPlaying = playing;
        if (selectedPosition >= 0 && selectedPosition < audioList.size()) {
            notifyItemChanged(selectedPosition);
        }
    }

    public void notifySelectedChanged() {
        if (selectedPosition >= 0 && selectedPosition < audioList.size()) {
            notifyItemChanged(selectedPosition);
        }
    }

    public List<AudioFile> getAudioList() {
        return new ArrayList<>(audioList);
    }

    public AudioFile getSelectedAudio() {
        if (selectedPosition >= 0 && selectedPosition < audioList.size()) {
            return audioList.get(selectedPosition);
        }
        return null;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
            .inflate(R.layout.item_audio, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        AudioFile audio = audioList.get(position);
        boolean selected = position == selectedPosition;
        holder.bind(audio, selected, selected && isPlaying);
    }

    @Override
    public int getItemCount() {
        return audioList.size();
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        private final ImageView iconPlay;
        private final TextView textTitle;
        private final ImageView selectedIndicator;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            iconPlay = itemView.findViewById(R.id.iconPlay);
            textTitle = itemView.findViewById(R.id.textAudioTitle);
            selectedIndicator = itemView.findViewById(R.id.selectedIndicator);
        }

        void bind(AudioFile audio, boolean isSelected, boolean showPause) {
            textTitle.setText(audio.getTitle());
            textTitle.setTextColor(itemView.getContext().getResources().getColor(
                isSelected ? R.color.accent : R.color.text_primary));
            iconPlay.setImageResource(showPause ? R.drawable.ic_pause : R.drawable.ic_play);
            iconPlay.setColorFilter(itemView.getContext().getResources().getColor(
                isSelected ? R.color.accent : R.color.text_secondary));
            iconPlay.setAlpha(isSelected ? 1.0f : 0.6f);
            selectedIndicator.setVisibility(isSelected ? View.VISIBLE : View.GONE);

            itemView.setSelected(isSelected);
            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onAudioClick(audio, getAdapterPosition());
                }
            });
        }
    }
}
