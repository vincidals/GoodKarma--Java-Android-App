package com.example.goodkarma;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.goodkarma.utils.NetworkUtils;

public class NoNetworkActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_no_network);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Button connectionCheck = findViewById(R.id.connectionRety);
        connectionCheck.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                networkCheck();
            }
        });
    }

    private void networkCheck() {
        if (NetworkUtils.isNetworkAvailable(this)) {
            Toast.makeText(this, "Internet Connected", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(NoNetworkActivity.this, SplashActivity.class);
            startActivity(intent);
            finish();
        }else{
            Toast.makeText(this, "No Internet Connection", Toast.LENGTH_SHORT).show();
        }
    }
}