package com.example.hisabkitab;

import android.app.Application;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.os.LocaleListCompat;

public class HisabApp extends Application {
    static final String TAG_EN = "en";
    static final String TAG_UR = "ur-Latn";

    @Override
    public void onCreate() {
        super.onCreate();
        android.content.SharedPreferences sp = getSharedPreferences("hisab", MODE_PRIVATE);
        AppCompatDelegate.setDefaultNightMode(sp.getInt("theme", AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM));
    }
}