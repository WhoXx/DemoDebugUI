package com.demo.mockdashboard;

import android.content.Context;

import androidx.test.core.app.ApplicationProvider;

import com.demo.mockdashboard.model.EnvironmentConfig;
import com.demo.mockdashboard.presenter.EnvironmentPresenter;
import com.demo.mockdashboard.util.SharedPreferencesUtil;

import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;

@RunWith(RobolectricTestRunner.class)
public class EnvironmentPresenterTest {
    @Test
    public void presenterWritesAndReadsConfig() {
        Context context = ApplicationProvider.getApplicationContext();
        EnvironmentPresenter presenter = new EnvironmentPresenter(context, configToSave -> {
        });
        EnvironmentConfig config = new EnvironmentConfig(
            EnvironmentConfig.TimeOfDay.MORNING,
            EnvironmentConfig.Weather.HEAVY_RAIN,
            EnvironmentConfig.Traffic.CLEAR,
            EnvironmentConfig.Language.SPANISH,
            "test_audio"
        );

        presenter.onEnvironmentChanged(config);
        EnvironmentConfig loaded = SharedPreferencesUtil.loadEnvironment(context);

        Assert.assertEquals(config.getTimeOfDay(), loaded.getTimeOfDay());
        Assert.assertEquals(config.getWeather(), loaded.getWeather());
        Assert.assertEquals(config.getTraffic(), loaded.getTraffic());
        Assert.assertEquals(config.getLanguage(), loaded.getLanguage());
        Assert.assertEquals(config.getAudioTitle(), loaded.getAudioTitle());
    }
}
