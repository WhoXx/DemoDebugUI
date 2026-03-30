package com.demo.mockdashboard.presenter;

import android.content.Context;

import com.demo.mockdashboard.contract.MockContract;
import com.demo.mockdashboard.model.EnvironmentConfig;
import com.demo.mockdashboard.util.AiKeyManager;
import com.demo.mockdashboard.util.SharedPreferencesUtil;

public class EnvironmentPresenter implements MockContract.EnvironmentPresenter {
    public interface AiKeyWriter {
        void save(EnvironmentConfig config);
    }

    private final Context context;
    private final AiKeyWriter aiKeyWriter;

    public EnvironmentPresenter(Context context) {
        this(context, AiKeyManager::saveEnvironment);
    }

    public EnvironmentPresenter(Context context, AiKeyWriter aiKeyWriter) {
        this.context = context.getApplicationContext();
        this.aiKeyWriter = aiKeyWriter;
    }

    @Override
    public void onEnvironmentChanged(EnvironmentConfig config) {
        SharedPreferencesUtil.saveEnvironment(context, config);
        if (aiKeyWriter != null) {
            aiKeyWriter.save(config);
        }
    }

    @Override
    public EnvironmentConfig loadConfig() {
        return SharedPreferencesUtil.loadEnvironment(context);
    }
}
