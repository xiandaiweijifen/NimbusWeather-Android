package edu.uiuc.cs427app;


import android.os.Bundle;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import android.widget.Toast;
import android.content.SharedPreferences;
import android.widget.Button;


public class MapActivity extends AppCompatActivity {
    // My Google Maps API key (hidden for security)
    private static final String GOOGLE_MAPS_API_KEY = BuildConfig.MAPS_API_KEY;

    // Declared TextViews to show the city name, latitude, and longitude on the screen
    private TextView latitudeView, longitudeView, cityView;

    // Variables to store the latitude, longitude, and city name from the API
    double latitude, longitude;


    // WebView to display the Google Map
    private WebView MapView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        // Set theme based on username
        String username = getIntent().getStringExtra("username");
        SharedPreferences themePreferences = getSharedPreferences("colorTheme", MODE_PRIVATE);
        int selectedTheme = themePreferences.getInt(username, R.style.Theme_MyFirstApp);
        setTheme(selectedTheme);
        
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_map);

        // Getting username and city from detailsActivity.
        String cityName = getIntent().getStringExtra("city");
        latitude = getIntent().getDoubleExtra("latitude", 0.0); // Default value if not found
        longitude = getIntent().getDoubleExtra("longitude", 0.0);

        // If no city is provided, a toast message send to convey to user.
        if (cityName == null || cityName.trim().isEmpty()) {
            Toast.makeText(this, "No city provided", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        // check if the latitude & longitude aren't 0. Send toast message if they are.
        if (latitude == 0.0 && longitude == 0.0) {
            Toast.makeText(this, "Invalid coordinates for " + cityName, Toast.LENGTH_SHORT).show();
        }

        // To set title in Action Bar.
        if (getSupportActionBar() != null) {
            if (username != null && !username.isEmpty()) {
                getSupportActionBar().setTitle("Team 32 - " + username);
            } else {
                getSupportActionBar().setTitle("Team 32");
            }
        }

        // Linking Webview and Textview to their layout ids.
        MapView = findViewById(R.id.city_map);
        latitudeView = findViewById(R.id.latitude);
        longitudeView = findViewById(R.id.longitude);
        cityView = findViewById(R.id.city_name);

        // Get the WebView settings to configure it
        WebSettings webSettings = MapView.getSettings();

        // Enabling JS to make map interactive.
        webSettings.setJavaScriptEnabled(true);
        webSettings.setDomStorageEnabled(true);

        // Allow zoom on the map and disable on-screen zoom controls
        webSettings.setBuiltInZoomControls(true);
        webSettings.setDisplayZoomControls(true);
        webSettings.setSupportZoom(true);
        webSettings.setUseWideViewPort(true);

        // Set the text content for the TextViews to show latitude, longitude and city name.
        cityView.setText("City: " + cityName);
        latitudeView.setText("Latitude: " + latitude);
        longitudeView.setText("Longitude: " + longitude);

        // loading the map with given latitude and longitude.
        loadMap(latitude,longitude);

        // Add the Exit button and return to MainActivity
        Button buttonExit = findViewById(R.id.buttonMapExit);
        buttonExit.setOnClickListener(view -> {
            finish();
        });
    }

    // Loading the map with the given latitude and longitude.
    private void loadMap(double latitude, double longitude) {
        // html string containing iframe.
        String htmlContent = "<!DOCTYPE html>" +
                "<html>" +
                "<head>" +
                "<style>" +
                "html, body { height: 100%; margin: 0; padding: 0; }" +
                "#map { height: 100%; width: 100%; }" +
                "</style>" +
                "</head>" +
                "<body>" +
                "<iframe id=\"map\" " +
                "src=\"https://www.google.com/maps/embed/v1/place?" +
                "key=" + GOOGLE_MAPS_API_KEY +
                "&q=" + latitude + "," + longitude +
                "&zoom=15" +
                "center=" + latitude + "," + longitude + "\"" +
                "frameborder=\"0\" style=\"border:0\" allowfullscreen></iframe>" +
                "</body>" +
                "</html>";

        // Load the HTML content into the WebView to display the map
        MapView.loadDataWithBaseURL(null, htmlContent, "text/html", "UTF-8", null);
    }
}
