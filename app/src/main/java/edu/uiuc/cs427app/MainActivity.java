package edu.uiuc.cs427app;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.LinearLayout;
import android.widget.Toast;


import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.DialogFragment;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;

public class MainActivity extends AppCompatActivity implements NewCityDialogFragment.NewCityDialogListener,
                                                                RemoveLocationDialogFragment.RemoveLocationDialogListener,
                                                                SelectLocationDialogFragment.SelectLocationDialogListener {
    private TextView textViewWelcome;
    private SharedPreferences themePreferences;

    private LinearLayout locationContainer;
    private SharedPreferences locationPreferences;
    private ArrayList<String> savedLocations;

    private SharedPreferences latitudeLongitudePreferences;
    private String username;

    private ArrayList<String> cityMatches;
    private HashMap<String, String> cityMatchesCoordinates = new HashMap<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        themePreferences = getSharedPreferences("colorTheme", MODE_PRIVATE);

        // Remove dynamicTheme so default is selected
        if (themePreferences.contains("dynamicTheme")) {
            themePreferences.edit().remove("dynamicTheme").apply();
        }
        // Set the welcome message with team number
        username = getIntent().getStringExtra("username");

        // Retrieve selected theme for user
        int selectedTheme = themePreferences.getInt(username, R.style.Theme_MyFirstApp);
        // Set the theme
        setTheme(selectedTheme);

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        textViewWelcome = findViewById(R.id.textViewWelcome);


        // Set the welcome message
        // textViewWelcome.setText("Welcome to the App!");
        username = getIntent().getStringExtra("username");

        if (username != null && !username.isEmpty()) {
            textViewWelcome.setText("Welcome to the App, " + username + "！");
        } else {
            textViewWelcome.setText("Welcome to the App!");
        }

        // Set the APP title with username
        if (username != null && !username.isEmpty()) {
            setTitle("Team 32 - " + username);
        } else {
            setTitle("Team 32");
        }


        // deprecated button: click to navigate to the registration page
        // now only the login page can navigate to the registration page
        //Button buttonRegister = findViewById(R.id.buttonRegister);
        //buttonRegister.setOnClickListener(new View.OnClickListener() {
        //    @Override
        //    public void onClick(View view) {
        //        Intent intent = new Intent(MainActivity.this, RegisterActivity.class);
        //        startActivity(intent);
        //    }
        //});

        // Container to store all locations
        locationContainer = findViewById(R.id.locationContainer);

        // Get user saved locations
        locationPreferences = getSharedPreferences("userLocations", MODE_PRIVATE);
        String stringLocations = locationPreferences.getString(username, "");
        if((username!= null) && (!stringLocations.equals(""))){
            String[] locations = stringLocations.split("#");
            savedLocations = new ArrayList<String>(Arrays.asList(locations));
        }
        else{
            savedLocations = new ArrayList<>();
        }

        // Add all saved cities to main page
        for(String city : savedLocations){
            LinearLayout newLocation = createLocationRow(city);
            locationContainer.addView(newLocation);
        }

        // Click to open dialog to add new location
        Button buttonAddLocation = findViewById(R.id.buttonAddLocation);
        buttonAddLocation.setOnClickListener(new View.OnClickListener(){
            @Override
            public void onClick(View view){
                DialogFragment dialog = new NewCityDialogFragment();
                dialog.show(getSupportFragmentManager(), "NewCityDialogFragment");
            }

        });

        cityMatches = new ArrayList<>();

        // Click to open dialog to remove a location
        Button buttonRemoveLocation = findViewById(R.id.buttonRemoveLocation);
        Bundle args = new Bundle();
        args.putStringArrayList("saved_locations", savedLocations);
        buttonRemoveLocation.setOnClickListener(new View.OnClickListener(){
            @Override
            public  void onClick(View view){
                DialogFragment dialog = new RemoveLocationDialogFragment();
                dialog.setArguments(args);
                dialog.show(getSupportFragmentManager(), "RemoveCityDialogFragment");
            }
        });

        // Click to return to the login page
        Button buttonLogout = findViewById(R.id.buttonLogout);
        buttonLogout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(MainActivity.this, LoginActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
                finish();
            }
        });
    }


    // User clicks Confirm button to add new city in dialog -> opens new dialog to select city from matching cities
    public void onNewCityDialogPositiveClick(DialogFragment dialog, String cityName) {
        matchCityName(cityName);

    }

    // User clicks cancel in dialog for new city, do nothing
    public void onNewCityDialogNegativeClick(DialogFragment dialog) {
    }

    // User clicks confirm in dialog for remove locations -> location is removed
    public void onRemoveLocationDialogPositiveClick(DialogFragment dialog, ArrayList<String> removed_locations){
        for (int i=locationContainer.getChildCount() - 1; i >= 0; i--){ // Iterate backwards because deleting locations from locationContainer
            LinearLayout locationLayout = (LinearLayout) locationContainer.getChildAt(i);
            TextView locationName = (TextView) locationLayout.getChildAt(0);
            if(removed_locations.contains(locationName.getText().toString())){
                locationContainer.removeView(locationLayout);
            }
        }

        // Save updated locations
        for (String location : removed_locations){
            savedLocations.remove(location);
        }
        String locationString = String.join("#", savedLocations);
        locationPreferences = getSharedPreferences("userLocations", MODE_PRIVATE);
        SharedPreferences.Editor editor = locationPreferences.edit();
        editor.putString(username, locationString);
        editor.apply();


    }

    // User clicks cancel in dialog for remove location, do nothing
    public void onRemoveLocationDialogNegativeClick(DialogFragment dialog) {
    }

    // User clicks confirm in dialog for select locations -> specific location is added
    public void onSelectLocationDialogPositiveClick(DialogFragment dialog, String cityName){

        // Check if city already saved
        if(savedLocations.contains(cityName)){
            Toast.makeText(MainActivity.this, "City already saved.", Toast.LENGTH_SHORT).show();
        }
        else {
            // Save new cityName
            savedLocations.add(cityName);
            String locationString = String.join("#", savedLocations);
            locationPreferences = getSharedPreferences("userLocations", MODE_PRIVATE);
            SharedPreferences.Editor editor = locationPreferences.edit();
            editor.putString(username, locationString);
            editor.apply();

            // Save latitude and longitude
            latitudeLongitudePreferences = getSharedPreferences("locationLatitudeLongitude", MODE_PRIVATE);
            SharedPreferences.Editor latlongeditor = latitudeLongitudePreferences.edit();
            String latitude = cityMatchesCoordinates.get(cityName).split(",")[0];
            String longitude = cityMatchesCoordinates.get(cityName).split(",")[1];
            latlongeditor.putString(cityName, latitude + "," + longitude);
            latlongeditor.apply();

            LinearLayout newLocation = createLocationRow(cityName);
            locationContainer.addView(newLocation);
        }

    }

    // User clicks cancel in dialog for select location, do nothing
    public void onSelectLocationDialogNegativeClick(DialogFragment dialog) {
    }

    // Creates new row of city name and buttons to be added
    public LinearLayout createLocationRow(String cityName){
        float scale = getResources().getDisplayMetrics().density;

        LinearLayout newLocation = new LinearLayout(MainActivity.this);
        newLocation.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams newLocationParams = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        newLocation.setLayoutParams(newLocationParams);

        TextView textCity = new TextView(MainActivity.this);
        textCity.setText(cityName);
        LinearLayout.LayoutParams textCityParams = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        textCityParams.weight = 1;
        textCity.setLayoutParams(textCityParams);

        Button buttonWeather = new Button(MainActivity.this);
        buttonWeather.setText("Weather");
        LinearLayout.LayoutParams buttonWeatherParams = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT,
                (int) (45 * scale + 0.5f));
        buttonWeather.setLayoutParams(buttonWeatherParams);
        buttonWeather.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view){
                Intent intent = new Intent(MainActivity.this, WeatherActivity.class);
                intent.putExtra("city", cityName);
                intent.putExtra("username", username);

                latitudeLongitudePreferences = getSharedPreferences("locationLatitudeLongitude", MODE_PRIVATE);
                String latitudeLongitude = latitudeLongitudePreferences.getString(cityName, "");
                if(!latitudeLongitude.equals("")){
                    intent.putExtra("latitude", Double.parseDouble(latitudeLongitude.split(",")[0]));
                    intent.putExtra("longitude", Double.parseDouble(latitudeLongitude.split(",")[1]));
                }

                startActivity(intent);
            }
        });

        Button buttonCityDetails = new Button(MainActivity.this);
        buttonCityDetails.setText("Map");
        LinearLayout.LayoutParams buttonCityDetailsParams = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT,
                (int) (45 * scale + 0.5f));
        buttonCityDetails.setLayoutParams(buttonCityDetailsParams);
        buttonCityDetails.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view){
                Intent intent = new Intent(MainActivity.this, MapActivity.class);
                intent.putExtra("city", cityName);
                intent.putExtra("username", username);

                latitudeLongitudePreferences = getSharedPreferences("locationLatitudeLongitude", MODE_PRIVATE);
                String latitudeLongitude = latitudeLongitudePreferences.getString(cityName, "");
                intent.putExtra("latitude", Double.parseDouble(latitudeLongitude.split(",")[0]));
                intent.putExtra("longitude", Double.parseDouble(latitudeLongitude.split(",")[1]));

                startActivity(intent);
            }
        });

        newLocation.addView(textCity);
        newLocation.addView(buttonWeather);
        newLocation.addView(buttonCityDetails);

        return newLocation;
    }


    // JSON request to get matches for cityName, opens dialog for user to select from matches
    public void matchCityName(String cityName){
        // Create a new Volley request queue for network requests
        RequestQueue requestQueue = Volley.newRequestQueue(this);

        cityMatches = new ArrayList<>();

        // Geocoding api for getting latitude and longitude.
        String url = "https://geocoding-api.open-meteo.com/v1/search?name=" + cityName + "&count=10&language=en&format=json";

        // Create a JSON request to fetch the city data.
        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(Request.Method.GET, url, null, new Response.Listener<JSONObject>() {
            @Override
            public void onResponse(JSONObject response) {
                try {
                    // Gets results array.
                    JSONArray res = response.getJSONArray("results");
                    if (res.length() > 0) {
                        for(int i=0; i < res.length(); i++){
                            JSONObject cityData = res.getJSONObject(i);

                            String name = cityData.getString("name");
                            String state = cityData.getString("admin1");
                            String country = cityData.getString("country");
                            double latitude = cityData.getDouble("latitude");
                            double longitude = cityData.getDouble("longitude");

                            cityMatches.add(name + ", " + state + ", " + country);
                            cityMatchesCoordinates.put(name + ", " + state + ", " + country, latitude + ", " + longitude);

                        }


                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                Bundle args = new Bundle();
                                args.putStringArrayList("cityMatches", cityMatches);
                                DialogFragment dialogSelectCity = new SelectLocationDialogFragment();
                                dialogSelectCity.setArguments(args);
                                dialogSelectCity.show(getSupportFragmentManager(), "SelectCityDialogFragment");
                            }
                        });

                    }
                } catch (Exception e) {
                    // Parsing error
                    Toast.makeText(MainActivity.this, "Error in parsing the data given. ", Toast.LENGTH_SHORT).show();
                }
            }
        }, new Response.ErrorListener() {
            // If api request fails
            @Override
            public void onErrorResponse(VolleyError error) {
                Toast.makeText(MainActivity.this, "Failed to fetch the coordinates. Please try again.", Toast.LENGTH_SHORT).show();
            }
        });

        // Add the JSON request to the queue to execute it.
        requestQueue.add(jsonObjectRequest);
    }



}
