package com.hahuuquoc.hahuuquoc;

import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;

import androidx.appcompat.app.AppCompatDelegate;

import com.hahuuquoc.Account.activities.UserProfileActivity;

public class MyApplication extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
        
        // Đọc cấu hình Dark Mode khi App khởi động
        SharedPreferences sharedPreferences = getSharedPreferences("UserProfilePrefs", Context.MODE_PRIVATE);
        boolean isDarkMode = sharedPreferences.getBoolean(UserProfileActivity.KEY_DARK_MODE, false);

        if (isDarkMode) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        }
    }
}
