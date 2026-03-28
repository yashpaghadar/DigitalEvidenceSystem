package com.example.digitalevidencesystem;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        // Views
        ImageView logo = findViewById(R.id.logo);
        TextView name = findViewById(R.id.appName);
        TextView tagline = findViewById(R.id.tagline);
        ProgressBar loader = findViewById(R.id.loader);

        // Fade-in animations for logo and texts
        logo.setAlpha(0f);
        name.setAlpha(0f);
        tagline.setAlpha(0f);

        logo.animate().alpha(1f).setDuration(800).start();
        name.animate().alpha(1f).setDuration(1000).setStartDelay(400).start();
        tagline.animate().alpha(1f).setDuration(1000).setStartDelay(800).start();

        // ProgressBar is already visible by default, optional animation
        loader.setAlpha(0f);
        loader.animate().alpha(1f).setDuration(800).setStartDelay(1200).start();

        // Navigate to Dashboard after 3 seconds
        new Handler().postDelayed(() -> {
            startActivity(new Intent(SplashActivity.this, DashboardActivity.class));
            finish();
        }, 5000);
    }
}