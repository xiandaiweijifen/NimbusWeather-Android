package edu.uiuc.cs427app;

import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.content.SharedPreferences;

// Utilities: api errors
import android.util.Log;

// Volley: handle API calls
import android.widget.Toast;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.RequestQueue;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.Volley;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.JsonObjectRequest;

// JSON: handle JSON parsing
import org.json.JSONObject;

// Text & Utilities: Date/Time formatting
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;
import java.text.SimpleDateFormat;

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

    // For location and weather api
    private static final String ACCUWEATHER_API_KEY = BuildConfig.ACCUWEATHER_API_KEY;
    private static final String REQUEST_TAG = "WeatherRequest";
    private RequestQueue requestQueue;
    private String locationKey;
    private TextView weatherIcon;
    private boolean isFontLoaded = false;

    // added a json object for last weather data
    private JSONObject LastWeatherData;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        // Set theme based on username
        String username = getIntent().getStringExtra("username");
        
        SharedPreferences themePreferences = getSharedPreferences("colorTheme", MODE_PRIVATE);
        int selectedTheme = themePreferences.getInt(username, R.style.Theme_MyFirstApp);
        
        setTheme(selectedTheme);
        
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_weather);

        // Retrieve the username from the Intent and update the title accordingly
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
        Log.d("WeatherActivity", "Received Intent: city=" + cityName + ", lat=" + latitude + ", lon=" + longitude);

        textCity = findViewById(R.id.cityname);
        if (cityName != null && !cityName.isEmpty()) {
            textCity.setText(cityName);
        } else {
            textCity.setText("Unknown City"); // Need to always display something to user
        }

        // reference UI elements
        textDate = findViewById(R.id.date); // Need date and time included
        textTemperature = findViewById(R.id.temperature);
        textWeather = findViewById(R.id.weather);
        textHumidity = findViewById(R.id.humidity);
        textWind = findViewById(R.id.wind);
        weatherIcon = findViewById(R.id.weatherIcon); // Added Weather Icon

        // Load the Weather Icons font
        loadWeatherIconFont();

        // Initialize Volley request queue, fetch location key (req. for weather data)
        requestQueue = Volley.newRequestQueue(this);
        fetchLocationKey();


        // Leads to the Weather Insights page
        Button btnWeatherInsights = findViewById(R.id.btnWeatherInsights);
        btnWeatherInsights.setOnClickListener(v -> {
                    // build a String summarizing the weather info (will be used by the LLM)
                    String weatherInfo = "Temperature: " + textTemperature.getText()
                            + ", Weather: " + textWeather.getText()
                            + ", Humidity: " + textHumidity.getText()
                            + ", Wind: " + textWind.getText();
                    Intent intent = new Intent(WeatherActivity.this, WeatherInsightsActivity.class);
                    intent.putExtra("weatherInfo", weatherInfo);
                    startActivity(intent);
        });

        // Add the Exit button and return to MainActivity
        Button buttonExit = findViewById(R.id.buttonExit);
        buttonExit.setOnClickListener(view -> {
            finish();
        });
    }

    // load weather icon font
    private void loadWeatherIconFont() {
        try {
            Typeface weatherFont = Typeface.createFromAsset(getAssets(), "fonts/weathericons-regular-webfont.ttf");
            if (weatherFont != null) {
                weatherIcon.setTypeface(weatherFont);
                isFontLoaded = true;
                Log.d("WeatherActivity", "Weather Icons font loaded successfully");
            } else {
                Log.e("WeatherActivity", "Weather Icons font is null");
                Toast.makeText(this, "Weather Icon font is null", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Log.e("WeatherActivity", "Failed to load weather Icons font", e);
            Toast.makeText(this, "Failed to load weather Icon font", Toast.LENGTH_SHORT).show();
        }
    }

    // Error handling for API calls
    private void handleAPIError(VolleyError error, String apiName) {
        String msg = apiName + " API Failed";
        if (error.networkResponse != null) {
            msg += " (Code: " + error.networkResponse.statusCode + ")";
            if (error.networkResponse.data != null) {
                try {
                    String responseBody = new String(error.networkResponse.data, "utf-8");
                    Log.e("WeatherActivity", "Error response for " + apiName + ": " + responseBody);
                    msg += " - " + responseBody;
                } catch (Exception e) {
                    Log.e("WeatherActivity", "Error reading " + apiName + " response", e);
                }
            }
        } else {
            msg += " - " + (error.getMessage() != null ? error.getMessage() : "Unknown error");
            Log.e("WeatherActivity", apiName + " Error: " + (error.getMessage() != null ? error.getMessage() : "No message"));
        }
        Toast.makeText(this, msg, Toast.LENGTH_LONG).show();
    }

    // Get location key for weather data
    private void fetchLocationKey() {
        // validate coordinates
        if (latitude == 0 && longitude == 0) {
            Log.d("WeatherActivity", "Latitude: " + latitude + ", Longitude: " + longitude);
            Toast.makeText(this, "Invalid coordinates", Toast.LENGTH_SHORT).show();
            finish(); // invalid coordinates, close activity
            return;
        }

        // Access API
        String url = "https://dataservice.accuweather.com/locations/v1/cities/geoposition/search" +
                "?apikey=" + ACCUWEATHER_API_KEY + "&q=" + latitude + "," + longitude;
        Log.d("WeatherActivity", "Request URL: " + url);

        // GET request
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    Log.d("WeatherActivity", "Locations API Response: " + response.toString());
                    try {
                        // 1: Fetch location key (city, and country) and time zone
                        locationKey = response.getString("Key");
                        String timeZone = response.getJSONObject("TimeZone").getString("Name");

                        // 2: Use locationKey to get WeatherData
                        fetchWeatherData(locationKey, timeZone);
                    } catch (Exception e) {
                        Log.e("WeatherActivity", "Error parsing location response", e);
                        Toast.makeText(this, "Error parsing location", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> handleAPIError(error, "Locations"));

        request.setTag(REQUEST_TAG);
        requestQueue.add(request);
    }

    // Fetch weather data, updated to accept time zone
    private void fetchWeatherData(String locationKey, String timeZone) {
        // Access API
        String url = "https://dataservice.accuweather.com/currentconditions/v1/" + locationKey +
                "?apikey=" + ACCUWEATHER_API_KEY + "&details=true";
        Log.d("WeatherActivity", "Weather Request URL: " + url);

        // GET request
        JsonArrayRequest request = new JsonArrayRequest(Request.Method.GET, url, null,
                response -> {
                    Log.d("WeatherActivity", "Weather API Response: " + response.toString());
                    try {
                        // Parse as a JSONArray; response is array w/one JSONObject
                        JSONObject weatherData = response.getJSONObject(0);
                        LastWeatherData = weatherData;
                        // Parse and format date/time
                        String dateTimeStr = weatherData.getString("LocalObservationDateTime");
                        SimpleDateFormat isoFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssXXX", Locale.getDefault());
                        Date date = isoFormat.parse(dateTimeStr);

                        // Format date using time zone
                        SimpleDateFormat displayFormat = new SimpleDateFormat("MMMM d, yyyy h:mm a", Locale.getDefault());
                        displayFormat.setTimeZone(TimeZone.getTimeZone(timeZone));
                        String formattedDateTime = displayFormat.format(date);

                        // Bind data to UI elements (using Imperial units)
                        textDate.setText(formattedDateTime);
                        textTemperature.setText(getString(R.string.temperature_format,
                                weatherData.getJSONObject("Temperature").getJSONObject("Imperial").getDouble("Value"))
                                .replace("°C", "°F"));
                        textWeather.setText(weatherData.getString("WeatherText"));
                        textHumidity.setText(getString(R.string.humidity_format,
                                weatherData.getInt("RelativeHumidity")));
                        textWind.setText(getString(R.string.wind_format,
                                weatherData.getJSONObject("Wind").getJSONObject("Speed").getJSONObject("Imperial").getDouble("Value"))
                                .replace("km/h", "mph"));

                        // set weather icon, only if font is loaded
                        if (isFontLoaded) {
                            // Accuweather icon id maps to unicode weather icon
                            int weatherIconId = weatherData.getInt("WeatherIcon");
                            Log.d("WeatherActivity", "WeatherIcon ID: " + weatherIconId);
                            String iconCode = getWeatherIcon(weatherIconId);

                            Log.d("WeatherActivity", "Setting weather icon: " + iconCode);
                            weatherIcon.setText(iconCode);
                        } else {
                            Log.w("WeatherActivity", "Skipping weather icon due to font loading failure");
                            weatherIcon.setText("");
                        }
                    } catch (Exception e) {
                        Log.e("WeatherActivity", "Error parsing weather data", e);
                        Toast.makeText(this, "Error parsing weather", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> handleAPIError(error, "Weather"));

        request.setTag(REQUEST_TAG);
        requestQueue.add(request);
    }

    // getter function for LastWeather data for Weather Activity Test
    public JSONObject getLastWeatherData(){
        return LastWeatherData;
    }

    /*
        Weather icons:
            can't get icons from AccuWeather, so map descriptions to Unicode chars
            https://developer.accuweather.com/weather-icons
            https://erikflowers.github.io/weather-icons/
    */
    public String getWeatherIcon(int iconId) {
        switch (iconId) {
            case 1: return "\uf00d"; // Accuweather: Sunny Erickflowers: (wi-day-sunny)
            case 2: return "\uf00c"; // Mostly Sunny (wi-day-sunny-overcast)
            case 3: return "\uf00b"; // Partly Sunny (wi-day-cloudy)
            case 4: return "\uf002"; // Intermittent Clouds (wi-day-cloudy-high)
            case 5: return "\uf003"; // Hazy Sunshine (wi-day-haze)
            case 6: return "\uf013"; // Mostly Cloudy (wi-cloudy)
            case 7: return "\uf013"; // Cloudy (wi-cloudy)
            case 8: return "\uf014"; // Dreary (wi-cloudy-gusts)
            case 11: return "\uf014"; // Fog (wi-fog)
            case 12: return "\uf01a"; // Showers (wi-showers)
            case 13: return "\uf017"; // Mostly Cloudy w/ Showers (wi-day-showers)
            case 14: return "\uf017"; // Partly Sunny w/ Showers (wi-day-showers)
            case 15: return "\uf01e"; // T-Storms (wi-thunderstorm)
            case 16: return "\uf01d"; // Mostly Cloudy w/ T-Storms (wi-day-thunderstorm)
            case 17: return "\uf01d"; // Partly Sunny w/ T-Storms (wi-day-thunderstorm)
            case 18: return "\uf019"; // Rain (wi-rain)
            case 19: return "\uf01b"; // Flurries (wi-snow)
            case 20: return "\uf01b"; // Mostly Cloudy w/ Flurries (wi-day-snow)
            case 21: return "\uf01b"; // Partly Sunny w/ Flurries (wi-day-snow)
            case 22: return "\uf01b"; // Snow (wi-snow)
            case 23: return "\uf01b"; // Mostly Cloudy w/ Snow (wi-day-snow)
            case 24: return "\uf076"; // Ice (wi-snowflake-cold)
            case 25: return "\uf015"; // Sleet (wi-sleet)
            case 26: return "\uf015"; // Freezing Rain (wi-sleet)
            case 29: return "\uf01c"; // Rain and Snow (wi-rain-mix)
            case 30: return "\uf021"; // Hot (wi-hot)
            case 31: return "\uf076"; // Cold (wi-snowflake-cold)
            case 32: return "\uf085"; // Windy (wi-strong-wind)
            case 33: return "\uf02e"; // Clear (wi-night-clear)
            case 34: return "\uf031"; // Mostly Clear (wi-night-alt-partly-cloudy)
            case 35: return "\uf031"; // Partly Cloudy (wi-night-alt-partly-cloudy)
            case 36: return "\uf086"; // Intermittent Clouds (wi-night-alt-cloudy-high)
            case 37: return "\uf04a"; // Hazy Moonlight (wi-night-fog)
            case 38: return "\uf013"; // Mostly Cloudy (wi-cloudy)
            case 39: return "\uf037"; // Partly Cloudy w/ Showers (wi-night-alt-showers)
            case 40: return "\uf037"; // Mostly Cloudy w/ Showers (wi-night-alt-showers)
            case 41: return "\uf039"; // Partly Cloudy w/ T-Storms (wi-night-alt-thunderstorm)
            case 42: return "\uf039"; // Mostly Cloudy w/ T-Storms (wi-night-alt-thunderstorm)
            case 43: return "\uf038"; // Mostly Cloudy w/ Flurries (wi-night-alt-snow)
            case 44: return "\uf038"; // Mostly Cloudy w/ Snow (wi-night-alt-snow)
            default: return "\uf07b"; // Default (wi-na)
        }
    }

    // Cancel all pending request
    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (requestQueue != null) {
            requestQueue.cancelAll(REQUEST_TAG);
        }
    }
}
