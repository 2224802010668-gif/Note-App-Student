package com.hahuuquoc.Account.activities;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;

import com.hahuuquoc.hahuuquoc.R;
import com.hahuuquoc.hahuuquoc.models.Notification;

public class NotificationPreviewActivity extends AppCompatActivity {

    private static final String EXTRA_OBJECT = "key.EXTRA_OBJECT";
    private static final String EXTRA_FROM_NOTIF = "key.EXTRA_FROM_NOTIF";

    public static Intent navigateBase(Context context, Notification obj, Boolean from_notif) {
        Intent intent = new Intent(context, NotificationPreviewActivity.class);
        intent.putExtra(EXTRA_OBJECT, obj);
        intent.putExtra(EXTRA_FROM_NOTIF, from_notif);
        return intent;
    }
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notification_preview);
    }
}