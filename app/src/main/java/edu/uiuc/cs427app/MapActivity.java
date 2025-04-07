package edu.uiuc.cs427app;


import android.os.Bundle;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;



public class MapActivity extends AppCompatActivity {
    // My Google Maps API key (hidden for security)
    String GOOGLE_MAPS_API_KEY = "AIzaSyAQc2wjvZIERD6kVI3CVgaGqnB191DWGbc";

    // Declared TextViews to show the city name, latitude, and longitude on the screen
    private TextView latitudeView, longitudeView, cityView;

    // Variables to store the latitude, longitude, and city name from the API
    double latitude, longitude;


    // WebView to display the Google Map
    private WebView MapView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_map);

        // Getting username and city from detailsActivity.
        String username = getIntent().getStringExtra("username");
        String cityName = getIntent().getStringExtra("city");
        latitude = 0.0;
        longitude = 0.0;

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
        webSettings.setDisplayZoomControls(false);
        webSettings.setSupportZoom(true);
        webSettings.setUseWideViewPort(true);

        loadMap(latitude,longitude);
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