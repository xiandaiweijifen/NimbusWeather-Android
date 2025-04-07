package edu.uiuc.cs427app;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

// Volley - handle API calls
import android.widget.Toast;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.Volley;

// JSON - handle JSON parsing
import org.json.JSONArray;
import org.json.JSONObject;

import androidx.appcompat.app.AppCompatActivity;

public class WeatherActivity extends AppCompatActivity {

    String cityName;

    double latitude;
    double longitude;
    TextView textCity;
    TextView textDate;
    TextView textTemperature;
    TextView textWeather;
    TextView textHumidity;
    TextView textWind;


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

        cityName = getIntent().getStringExtra("city");
        latitude = getIntent().getDoubleExtra("latitude", 0);
        longitude = getIntent().getDoubleExtra("longitude", 0);

        if(getIntent().getStringExtra("city") != null){
            textCity = findViewById(R.id.cityname);
            textCity.setText(cityName);
        }


        // TODO: use weather API to set the text for these values
        textDate = findViewById(R.id.date); // Need date and time included
        textTemperature = findViewById(R.id.temperature);
        textWeather = findViewById(R.id.weather);
        textHumidity = findViewById(R.id.humidity);
        textWind = findViewById(R.id.wind);

    }
}
