package com.driveflow.app;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

public class SplashActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.splash_screen);
        new Handler(Looper.getMainLooper()).postDelayed(() -> {

        Intent intent = new Intent(this, LoginActivity.class);
        startActivity(intent);

        finish();

        }, 1000);
    }
}