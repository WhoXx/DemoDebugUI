package com.demo.mockdashboard.util;

import com.aispeech.integrate.contract.business.setting.SettingKeys;
import com.demo.mockdashboard.constant.MySettingKeys;
import com.demo.mockdashboard.model.EnvironmentConfig;

import org.json.JSONException;
import org.json.JSONObject;

import com.aispeech.integrate.api.business.AiLitBusiness;

public class AiKeyManager {
    public static void saveEnvironment(EnvironmentConfig config) {
        try {
            JSONObject json = new JSONObject();
            json.put(MySettingKeys.TIME_OF_DAY, config.getTimeOfDay().name());
            json.put(MySettingKeys.WEATHER, config.getWeather().name());
            json.put(MySettingKeys.TRAFFIC, config.getTraffic().name());
            json.put(MySettingKeys.LANGUAGE, config.getLanguage().name());
            json.put(MySettingKeys.AUDIO_TITLE, config.getAudioTitle());

            AiLitBusiness.getSettingManager().setString(
                SettingKeys.SPEECH_CINFO_CONFIG,
                json.toString()
            );
        } catch (JSONException e) {
            e.printStackTrace();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
