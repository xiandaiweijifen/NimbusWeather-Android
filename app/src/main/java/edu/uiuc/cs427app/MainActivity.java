package edu.uiuc.cs427app;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.DialogFragment;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity implements NewCityDialogFragment.NewCityDialogListener,
                                                                RemoveLocationDialogFragment.RemoveLocationDialogListener{

    private TextView textViewWelcome;
    private Button buttonTest;

    private LinearLayout locationContainer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        textViewWelcome = findViewById(R.id.textViewWelcome);
        buttonTest = findViewById(R.id.buttonTest);

        // Set welcome message
        textViewWelcome.setText("Welcome to the App!");

        // Test button click event
        buttonTest.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(MainActivity.this, "Button Clicked!", Toast.LENGTH_SHORT).show();
            }
        });

        // click to navigate to the registration page
        Button buttonRegister = findViewById(R.id.buttonRegister);
        buttonRegister.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(MainActivity.this, RegisterActivity.class);
                startActivity(intent);
            }
        });

        // Container to store all locations
        locationContainer = findViewById(R.id.locationContainer);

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
        // Temporarily hard-code city names:
        ArrayList<String> saved_locations = new ArrayList<>();
        saved_locations.add("Chicago");
        saved_locations.add("Champaign");
        Bundle args = new Bundle();
        args.putStringArrayList("saved_locations", saved_locations);

        Button buttonRemoveLocation = findViewById(R.id.buttonRemoveLocation);
        buttonRemoveLocation.setOnClickListener(new View.OnClickListener(){
            @Override
            public  void onClick(View view){
                DialogFragment dialog = new RemoveLocationDialogFragment();
                dialog.setArguments(args);
                dialog.show(getSupportFragmentManager(), "RemoveCityDialogFragment");
            }
        });


    }


    // User confirms new city name in dialog
    public void onNewCityDialogPositiveClick(DialogFragment dialog, String cityName) {
        LinearLayout newLocation = new LinearLayout(MainActivity.this);
        newLocation.setOrientation(LinearLayout.HORIZONTAL);
        newLocation.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT,
                                                                  LinearLayout.LayoutParams.WRAP_CONTENT));

        TextView textCity = new TextView(MainActivity.this);
        textCity.setText(cityName);
        textCity.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));

        Button buttonCityDetails = new Button(MainActivity.this);
        buttonCityDetails.setText("Show details");
        buttonCityDetails.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));
        buttonCityDetails.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view){
                Intent intent = new Intent(MainActivity.this, DetailsActivity.class);
                intent.putExtra("city", "Champaign");
                startActivity(intent);
            }
        });

        newLocation.addView(textCity);
        newLocation.addView(buttonCityDetails);
        locationContainer.addView(newLocation);

    }

    // User clicks cancel in dialog for new city, do nothing
    public void onNewCityDialogNegativeClick(DialogFragment dialog) {
    }

    // User clicks confirm in dialog for remove locations
    public void onRemoveLocationDialogPositiveClick(DialogFragment dialog, ArrayList<String> removed_locations){
        for (int i=locationContainer.getChildCount() - 1; i >= 0; i--){ // Iterate backwards because deleting locations from locationContainer
            LinearLayout locationLayout = (LinearLayout) locationContainer.getChildAt(i);
            TextView locationName = (TextView) locationLayout.getChildAt(0);
            if(removed_locations.contains(locationName.getText().toString())){
                locationContainer.removeView(locationLayout);
            }
        }
    }

    // User clicks cancel in dialog for remove location, do nothing
    public void onRemoveLocationDialogNegativeClick(DialogFragment dialog) {
    }


}
