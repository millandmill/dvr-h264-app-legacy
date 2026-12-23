package com.dvrold.viewer;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Window;
import android.widget.ImageView;

public final class SplashActivity extends Activity {
    private static final long SPLASH_DURATION_MS = 900;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        getWindow().setStatusBarColor(Color.BLACK);
        getWindow().setNavigationBarColor(Color.BLACK);

        ImageView splashImage = new ImageView(this);
        splashImage.setBackgroundColor(Color.BLACK);
        splashImage.setImageResource(R.drawable.splash_image);
        splashImage.setScaleType(ImageView.ScaleType.FIT_CENTER);
        int horizontalInset = (int) (24 * getResources().getDisplayMetrics().density + 0.5f);
        splashImage.setPadding(horizontalInset, 0, horizontalInset, 0);
        setContentView(splashImage);

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            startActivity(new Intent(this, MainActivity.class));
            overridePendingTransition(0, 0);
            finish();
        }, SPLASH_DURATION_MS);
    }
}
