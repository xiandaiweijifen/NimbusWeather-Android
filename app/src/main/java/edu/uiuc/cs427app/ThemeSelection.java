package edu.uiuc.cs427app;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

public class ThemeSelection extends AppCompatActivity {

    private FloatingActionButton selectedColor;
    private Button selectedAppearance;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.theme_selection);

        FloatingActionButton blueBtn = findViewById(R.id.blueBtn);
        FloatingActionButton purpleBtn = findViewById(R.id.purpleBtn);
        FloatingActionButton greenBtn = findViewById(R.id.greenBtn);
        FloatingActionButton redBtn = findViewById(R.id.redBtn);
        FloatingActionButton orangeBtn = findViewById(R.id.orangeBtn);

        Button lightMode = findViewById(R.id.lightMode);
        Button darkMode = findViewById(R.id.darkMode);

        Button submit = findViewById(R.id.submit);
    }

    public void onSubmit() {
        
    }
}
