package com.demo.mockdashboard.service;

public class MockDataProvider {
    public static String[] timeOfDayOptions() {
        return new String[] {"08:30", "13:00", "19:00", "23:30"};
    }

    public static String[] weatherOptions() {
        return new String[] {"Sunny", "Heavy Rain", "Snow"};
    }

    public static String[] trafficOptions() {
        return new String[] {"Clear", "Severe Congestion"};
    }

    public static String[] languageOptions() {
        return new String[] {"English", "German", "French", "Spanish"};
    }
}
