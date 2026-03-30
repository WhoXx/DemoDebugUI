package com.demo.mockdashboard.util;

import android.app.Application;

import com.aispeech.integrate.api.business.AiLitBusiness;

public class AiLitBusinessInitializer {
    public static void init(Application application) {
        try {
            AiLitBusiness.initialize(application);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
