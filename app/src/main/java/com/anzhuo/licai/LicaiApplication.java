package com.anzhuo.licai;

import android.app.Application;

import com.anzhuo.licai.data.db.DatabaseHelper;

public class LicaiApplication extends Application {

    private static LicaiApplication instance;

    @Override
    public void onCreate() {
        super.onCreate();
        instance = this;
        DatabaseHelper.getInstance(this);
    }

    public static LicaiApplication getInstance() {
        return instance;
    }
}
