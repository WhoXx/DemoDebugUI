package com.demo.mockdashboard;

import com.demo.mockdashboard.model.EnvironmentConfig;

import org.junit.Assert;
import org.junit.Test;

public class EnvironmentConfigTest {
    @Test
    public void defaultsUseExpectedValues() {
        EnvironmentConfig config = EnvironmentConfig.defaults();
        Assert.assertEquals(EnvironmentConfig.TimeOfDay.NORMAL, config.getTimeOfDay());
        Assert.assertEquals(EnvironmentConfig.Weather.SUNNY, config.getWeather());
        Assert.assertEquals(EnvironmentConfig.Traffic.CLEAR, config.getTraffic());
        Assert.assertEquals(EnvironmentConfig.Language.ENGLISH, config.getLanguage());
        Assert.assertEquals("", config.getAudioTitle());
    }
}
