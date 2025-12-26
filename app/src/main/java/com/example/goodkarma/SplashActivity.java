package com.example.goodkarma;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.goodkarma.utils.NetworkUtils;

public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);
        ImageView heartLogo = findViewById(R.id.heartLogo);
        Animation zoomInAnimation = AnimationUtils.loadAnimation(this, R.anim.zoom_in);
        Animation heartbeatAnimation = AnimationUtils.loadAnimation(this, R.anim.heartbeat);
        heartLogo.startAnimation(zoomInAnimation);

        zoomInAnimation.setAnimationListener(new Animation.AnimationListener() {
            @Override
            public void onAnimationStart(Animation animation) {}

            @Override
            public void onAnimationEnd(Animation animation) {
                heartLogo.startAnimation(heartbeatAnimation);
            }

            @Override
            public void onAnimationRepeat(Animation animation) {}
        });


        new Handler().postDelayed(() -> {
            if (NetworkUtils.isNetworkAvailable(this)) {
                Intent intent = new Intent(SplashActivity.this, MainActivity.class);
                startActivity(intent);
                finish();
            } else {
                Intent intent = new Intent(SplashActivity.this, NoNetworkActivity.class);
                startActivity(intent);
                finish();
            }
        }, 3000);
    }
}