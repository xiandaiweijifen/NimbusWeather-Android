package edu.uiuc.cs427app;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class WeatherActivity extends AppCompatActivity {


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_weather);

        // Retrieve the username from the Intent and update the title accordingly
        String username = getIntent().getStringExtra("username");
        if (getSupportActionBar() != null) {
            if (username != null && !username.isEmpty()) {
                getSupportActionBar().setTitle("Team 32 - " + username);
            } else {
                getSupportActionBar().setTitle("Team 32");
            }
        }


    }
}
