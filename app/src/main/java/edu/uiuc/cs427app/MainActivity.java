package edu.uiuc.cs427app;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.LinearLayout;


import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.DialogFragment;

import java.util.ArrayList;
import java.util.Arrays;

public class MainActivity extends AppCompatActivity implements NewCityDialogFragment.NewCityDialogListener,
                                                                RemoveLocationDialogFragment.RemoveLocationDialogListener {
    private TextView textViewWelcome;
    private Button buttonTest;
    private SharedPreferences themePreferences;

    private LinearLayout locationContainer;
    private SharedPreferences locationPreferences;
    private ArrayList<String> savedLocations;
    private String username;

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
        if(!stringLocations.equals("")){
            String[] locations = stringLocations.split(",");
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


    // User clicks Confirm button to add new city in dialog -> city added to locations on main screen
    public void onNewCityDialogPositiveClick(DialogFragment dialog, String cityName) {
        // Save new cityName
        savedLocations.add(cityName);
        String locationString = String.join(",", savedLocations);
        locationPreferences = getSharedPreferences("userLocations", MODE_PRIVATE);
        SharedPreferences.Editor editor = locationPreferences.edit();
        editor.putString(username, locationString);
        editor.apply();

        LinearLayout newLocation = createLocationRow(cityName);
        locationContainer.addView(newLocation);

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
        String locationString = String.join(",", savedLocations);
        locationPreferences = getSharedPreferences("userLocations", MODE_PRIVATE);
        SharedPreferences.Editor editor = locationPreferences.edit();
        editor.putString(username, locationString);
        editor.apply();


    }

    // User clicks cancel in dialog for remove location, do nothing
    public void onRemoveLocationDialogNegativeClick(DialogFragment dialog) {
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
                startActivity(intent);
            }
        });

        Button buttonCityDetails = new Button(MainActivity.this);
        buttonCityDetails.setText("Show details");
        LinearLayout.LayoutParams buttonCityDetailsParams = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT,
                (int) (45 * scale + 0.5f));
        buttonCityDetails.setLayoutParams(buttonCityDetailsParams);
        buttonCityDetails.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view){
                Intent intent = new Intent(MainActivity.this, DetailsActivity.class);
                intent.putExtra("city", cityName);
                intent.putExtra("username", username);
                startActivity(intent);
            }
        });

        newLocation.addView(textCity);
        newLocation.addView(buttonWeather);
        newLocation.addView(buttonCityDetails);

        return newLocation;
    }


}
