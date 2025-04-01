package edu.uiuc.cs427app;


import android.os.Bundle;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.RequestQueue;
import com.android.volley.toolbox.Volley;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONArray; // For handling JSON arrays from the API response
import org.json.JSONObject; // For handling JSON objects from the API response

public class MapActivity extends AppCompatActivity {
    // My Google Maps API key (hidden for security)
    String GOOGLE_MAPS_API_KEY = "AIzaSyAQc2wjvZIERD6kVI3CVgaGqnB191DWGbc";

    // Declared TextViews to show the city name, latitude, and longitude on the screen
    private TextView latitudeView, longitudeView, cityView;

    // Variables to store the latitude, longitude, and city name from the API
    double latitude, longitude;
    String name;

    // Volley request queue to manage network requests
    private RequestQueue requestQueue;

    // WebView to display the Google Map
    private WebView MapView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_map);

        // Getting username and city from detailsActivity.
        String username = getIntent().getStringExtra("username");
        String cityName = getIntent().getStringExtra("city");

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

        // Create a new Volley request queue for network requests
        requestQueue = Volley.newRequestQueue(this);

        // Geocoding api for getting latitude and longitude.
        String url = "https://geocoding-api.open-meteo.com/v1/search?name=" + cityName + "&count=1&language=en&format=json";

        // Create a JSON request to fetch the city data.
        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(Request.Method.GET, url, null, new Response.Listener<JSONObject>() {
            @Override
            public void onResponse(JSONObject response) {
                try {
                    // Gets results array.
                    JSONArray res = response.getJSONArray("results");

                    if (res.length() > 0) {
                        // Get the first result as a JSON object
                        JSONObject cityData = res.getJSONObject(0);

                        name = cityData.getString("name");
                        latitude = cityData.getDouble("latitude");
                        longitude = cityData.getDouble("longitude");

                        cityView.setText("City: " + name);
                        latitudeView.setText("Latitude: " + latitude);
                        longitudeView.setText("Longitude: " + longitude);

                        // Load the map with the fetched coordinates
                        loadMap(latitude, longitude);
                    }
                } catch (Exception e) {
                    // Parsing error
                    Toast.makeText(MapActivity.this, "Error in parsing the data given. ", Toast.LENGTH_SHORT).show();
                }
            }
        }, new Response.ErrorListener() {
//          // If api request fails
            @Override
            public void onErrorResponse(VolleyError error) {
                Toast.makeText(MapActivity.this, "Failed to fetch the coordinates. Please try again.", Toast.LENGTH_SHORT).show();
            }
        });

        // Add the JSON request to the queue to execute it
        requestQueue.add(jsonObjectRequest);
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