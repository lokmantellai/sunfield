package com.example.sunfieldapp.ui.splash;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

import com.example.sunfieldapp.R;
import com.example.sunfieldapp.ui.auth.AuthActivity;
import com.example.sunfieldapp.ui.main.client.ClientMainActivity;
import com.example.sunfieldapp.ui.main.worker.WorkerMainActivity;
import com.example.sunfieldapp.utils.PrefManager;
import com.example.sunfieldapp.utils.TokenManager;

public class SplashActivity extends AppCompatActivity {

    private static final int SPLASH_DELAY = 1500;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            TokenManager tokenManager = new TokenManager(this);
            PrefManager prefManager = new PrefManager(this);
            Intent intent;

            if (tokenManager.isLoggedIn()) {
                String role = prefManager.getUserRole();
                if ("CLIENT".equals(role)) {
                    intent = new Intent(SplashActivity.this, ClientMainActivity.class);
                } else if ("WORKER".equals(role)) {
                    intent = new Intent(SplashActivity.this, WorkerMainActivity.class);
                } else {
                    intent = new Intent(SplashActivity.this, AuthActivity.class);
                }
            } else {
                intent = new Intent(SplashActivity.this, AuthActivity.class);
            }
            
            startActivity(intent);
            finish();
        }, SPLASH_DELAY);
    }
}
