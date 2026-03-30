package com.demo.mockdashboard.model;

public class EnvironmentConfig {
    public enum TimeOfDay { MORNING, NORMAL, EVENING, LATE_NIGHT }
    public enum Weather { SUNNY, HEAVY_RAIN, SNOW }
    public enum Traffic { CLEAR, SEVERE_CONGESTION }
    public enum Language { ENGLISH, GERMAN, FRENCH, SPANISH }

    private final TimeOfDay timeOfDay;
    private final Weather weather;
    private final Traffic traffic;
    private final Language language;
    private final String audioTitle;

    public EnvironmentConfig(TimeOfDay timeOfDay, Weather weather, Traffic traffic, Language language, String audioTitle) {
        this.timeOfDay = timeOfDay;
        this.weather = weather;
        this.traffic = traffic;
        this.language = language;
        this.audioTitle = audioTitle;
    }

    public static EnvironmentConfig defaults() {
        return new EnvironmentConfig(TimeOfDay.NORMAL, Weather.SUNNY, Traffic.CLEAR, Language.ENGLISH, "");
    }

    public TimeOfDay getTimeOfDay() {
        return timeOfDay;
    }

    public Weather getWeather() {
        return weather;
    }

    public Traffic getTraffic() {
        return traffic;
    }

    public Language getLanguage() {
        return language;
    }

    public String getAudioTitle() {
        return audioTitle;
    }
}
