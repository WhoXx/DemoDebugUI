package com.demo.mockdashboard;

import android.content.Context;

import androidx.test.core.app.ApplicationProvider;

import com.demo.mockdashboard.model.EnvironmentConfig;
import com.demo.mockdashboard.util.SharedPreferencesUtil;

import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;

@RunWith(RobolectricTestRunner.class)
public class SharedPreferencesUtilTest {
    @Test
    public void saveAndLoadEnvironmentRoundTrips() {
        Context context = ApplicationProvider.getApplicationContext();
        EnvironmentConfig config = new EnvironmentConfig(
            EnvironmentConfig.TimeOfDay.EVENING,
            EnvironmentConfig.Weather.SNOW,
            EnvironmentConfig.Traffic.SEVERE_CONGESTION,
            EnvironmentConfig.Language.FRENCH
        );

        SharedPreferencesUtil.saveEnvironment(context, config);
        EnvironmentConfig loaded = SharedPreferencesUtil.loadEnvironment(context);

        Assert.assertEquals(config.getTimeOfDay(), loaded.getTimeOfDay());
        Assert.assertEquals(config.getWeather(), loaded.getWeather());
        Assert.assertEquals(config.getTraffic(), loaded.getTraffic());
        Assert.assertEquals(config.getLanguage(), loaded.getLanguage());
    }
}
