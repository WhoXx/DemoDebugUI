package com.demo.mockdashboard.util;

import android.content.Context;
import android.content.SharedPreferences;
import android.net.Uri;

import com.demo.mockdashboard.model.AudioFile;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import com.demo.mockdashboard.model.EnvironmentConfig;

import java.util.ArrayList;
import java.util.List;

public class SharedPreferencesUtil {
    private static final String PREFS_NAME = "mock_config";

    public static void saveEnvironment(Context context, EnvironmentConfig config) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit()
            .putString("time_of_day", config.getTimeOfDay().name())
            .putString("weather", config.getWeather().name())
            .putString("traffic", config.getTraffic().name())
            .putString("language", config.getLanguage().name())
            .putString("audio_title", config.getAudioTitle() != null ? config.getAudioTitle() : "")
            .apply();
    }

    public static EnvironmentConfig loadEnvironment(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        EnvironmentConfig.TimeOfDay timeOfDay = EnvironmentConfig.TimeOfDay.valueOf(
            prefs.getString("time_of_day", EnvironmentConfig.TimeOfDay.NORMAL.name())
        );
        EnvironmentConfig.Weather weather = EnvironmentConfig.Weather.valueOf(
            prefs.getString("weather", EnvironmentConfig.Weather.SUNNY.name())
        );
        EnvironmentConfig.Traffic traffic = EnvironmentConfig.Traffic.valueOf(
            prefs.getString("traffic", EnvironmentConfig.Traffic.CLEAR.name())
        );
        EnvironmentConfig.Language language = EnvironmentConfig.Language.valueOf(
            prefs.getString("language", EnvironmentConfig.Language.ENGLISH.name())
        );
        String audioTitle = prefs.getString("audio_title", "");
        return new EnvironmentConfig(timeOfDay, weather, traffic, language, audioTitle);
    }

    public static void saveAudioList(Context context, List<AudioFile> audioList, int selectedIndex) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        JSONArray jsonArray = new JSONArray();
        for (AudioFile audio : audioList) {
            JSONObject json = new JSONObject();
            try {
                json.put("uri", audio.getUri().toString());
                json.put("title", audio.getTitle());
                jsonArray.put(json);
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }
        prefs.edit()
            .putString("audio_list", jsonArray.toString())
            .putInt("audio_selected_index", selectedIndex)
            .apply();
    }

    public static List<AudioFile> loadAudioList(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        String jsonStr = prefs.getString("audio_list", null);
        if (jsonStr == null) {
            return new ArrayList<>();
        }
        List<AudioFile> list = new ArrayList<>();
        try {
            JSONArray jsonArray = new JSONArray(jsonStr);
            for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject json = jsonArray.getJSONObject(i);
                Uri uri = Uri.parse(json.getString("uri"));
                String title = json.optString("title", "");
                list.add(new AudioFile(uri, title));
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
        return list;
    }

    public static int loadAudioSelectedIndex(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        return prefs.getInt("audio_selected_index", -1);
    }
}
