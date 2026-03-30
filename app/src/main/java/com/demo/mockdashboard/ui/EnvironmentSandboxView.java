package com.demo.mockdashboard.ui;

import android.content.Context;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.widget.LinearLayout;
import android.widget.Spinner;

import com.demo.mockdashboard.R;
import com.demo.mockdashboard.model.EnvironmentConfig;
import com.demo.mockdashboard.presenter.EnvironmentPresenter;
import com.demo.mockdashboard.ui.adapter.EnvironmentAdapter;

public class EnvironmentSandboxView extends LinearLayout {
    private static final String[] TIME_LABELS = {"08:30", "13:00", "19:00", "23:30"};
    private static final EnvironmentConfig.TimeOfDay[] TIME_VALUES = {
        EnvironmentConfig.TimeOfDay.MORNING,
        EnvironmentConfig.TimeOfDay.NORMAL,
        EnvironmentConfig.TimeOfDay.EVENING,
        EnvironmentConfig.TimeOfDay.LATE_NIGHT
    };

    private static final String[] WEATHER_LABELS = {"Sunny", "Heavy Rain", "Snow"};
    private static final EnvironmentConfig.Weather[] WEATHER_VALUES = {
        EnvironmentConfig.Weather.SUNNY,
        EnvironmentConfig.Weather.HEAVY_RAIN,
        EnvironmentConfig.Weather.SNOW
    };

    private static final String[] TRAFFIC_LABELS = {"Clear", "Severe Congestion"};
    private static final EnvironmentConfig.Traffic[] TRAFFIC_VALUES = {
        EnvironmentConfig.Traffic.CLEAR,
        EnvironmentConfig.Traffic.SEVERE_CONGESTION
    };

    private static final String[] LANGUAGE_LABELS = {"English", "German", "French", "Spanish"};
    private static final EnvironmentConfig.Language[] LANGUAGE_VALUES = {
        EnvironmentConfig.Language.ENGLISH,
        EnvironmentConfig.Language.GERMAN,
        EnvironmentConfig.Language.FRENCH,
        EnvironmentConfig.Language.SPANISH
    };

    private Spinner spinnerTimeOfDay;
    private Spinner spinnerWeather;
    private Spinner spinnerTraffic;
    private Spinner spinnerLanguage;
    private EnvironmentPresenter presenter;
    private boolean isBinding;

    public EnvironmentSandboxView(Context context) {
        super(context);
        init();
    }

    public EnvironmentSandboxView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public EnvironmentSandboxView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        LayoutInflater.from(getContext()).inflate(R.layout.layout_environment_sandbox, this, true);
        spinnerTimeOfDay = findViewById(R.id.spinnerTimeOfDay);
        spinnerWeather = findViewById(R.id.spinnerWeather);
        spinnerTraffic = findViewById(R.id.spinnerTraffic);
        spinnerLanguage = findViewById(R.id.spinnerLanguage);

        spinnerTimeOfDay.setAdapter(new EnvironmentAdapter(getContext(), TIME_LABELS));
        spinnerWeather.setAdapter(new EnvironmentAdapter(getContext(), WEATHER_LABELS));
        spinnerTraffic.setAdapter(new EnvironmentAdapter(getContext(), TRAFFIC_LABELS));
        spinnerLanguage.setAdapter(new EnvironmentAdapter(getContext(), LANGUAGE_LABELS));

        setupListener(spinnerTimeOfDay);
        setupListener(spinnerWeather);
        setupListener(spinnerTraffic);
        setupListener(spinnerLanguage);
    }

    private void setupListener(Spinner spinner) {
        spinner.setOnItemSelectedListener(new SimpleSelectionListener(() -> {
            if (presenter != null && !isBinding) {
                presenter.onEnvironmentChanged(getCurrentConfig());
            }
        }));
    }

    public void setPresenter(EnvironmentPresenter presenter) {
        this.presenter = presenter;
        if (presenter != null) {
            bindConfig(presenter.loadConfig());
        }
    }

    public void bindConfig(EnvironmentConfig config) {
        isBinding = true;
        spinnerTimeOfDay.setSelection(indexOf(TIME_VALUES, config.getTimeOfDay()));
        spinnerWeather.setSelection(indexOf(WEATHER_VALUES, config.getWeather()));
        spinnerTraffic.setSelection(indexOf(TRAFFIC_VALUES, config.getTraffic()));
        spinnerLanguage.setSelection(indexOf(LANGUAGE_VALUES, config.getLanguage()));
        isBinding = false;
    }

    private EnvironmentConfig getCurrentConfig() {
        EnvironmentConfig.TimeOfDay timeOfDay = TIME_VALUES[spinnerTimeOfDay.getSelectedItemPosition()];
        EnvironmentConfig.Weather weather = WEATHER_VALUES[spinnerWeather.getSelectedItemPosition()];
        EnvironmentConfig.Traffic traffic = TRAFFIC_VALUES[spinnerTraffic.getSelectedItemPosition()];
        EnvironmentConfig.Language language = LANGUAGE_VALUES[spinnerLanguage.getSelectedItemPosition()];
        String audioTitle = presenter != null ? presenter.loadConfig().getAudioTitle() : "";
        return new EnvironmentConfig(timeOfDay, weather, traffic, language, audioTitle);
    }

    private <T> int indexOf(T[] values, T target) {
        for (int i = 0; i < values.length; i++) {
            if (values[i] == target) {
                return i;
            }
        }
        return 0;
    }
}
