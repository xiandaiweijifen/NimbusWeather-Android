package edu.uiuc.cs427app;

import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {

    private EditText editTextUsername, editTextPassword;
    private Spinner spinnerTheme;
    private Button buttonLogin, buttonRegister;
    private String selectedTheme = "Light";

    private static final Uri USER_CONTENT_URI = Uri.parse("content://edu.uiuc.cs427app.provider/users");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        editTextUsername = findViewById(R.id.editTextUsername);
        editTextPassword = findViewById(R.id.editTextPassword);
        spinnerTheme = findViewById(R.id.spinnerTheme);
        buttonLogin = findViewById(R.id.buttonLogin);
        buttonRegister = findViewById(R.id.buttonRegister);

        // Populate theme selection dropdown
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(this,
                R.array.theme_options, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerTheme.setAdapter(adapter);

        spinnerTheme.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedTheme = parent.getItemAtPosition(position).toString();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        // Handle login button click
        buttonLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                performLogin();
            }
        });

        // Handle registration button click
        buttonRegister.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(LoginActivity.this, RegisterActivity.class));
            }
        });
    }

    private void performLogin() {
        String username = editTextUsername.getText().toString().trim();
        String password = editTextPassword.getText().toString().trim();

        if (validateUser(username, password)) {
            saveThemeForUser(username, selectedTheme);
            Intent intent = new Intent(LoginActivity.this, MainActivity.class);
            intent.putExtra("username", username);
            startActivity(intent);
            finish();
        } else {
            Toast.makeText(this, "Invalid credentials. Please try again!", Toast.LENGTH_SHORT).show();
        }
    }

    private boolean validateUser(String username, String password) {
        ContentResolver resolver = getContentResolver();
        String[] projection = {"username", "password"};
        String selection = "username = ? AND password = ?";
        String[] selectionArgs = {username, password};

        Cursor cursor = resolver.query(USER_CONTENT_URI, projection, selection, selectionArgs, null);
        boolean userExists = (cursor != null && cursor.getCount() > 0);
        if (cursor != null) cursor.close();

        return userExists;
    }

    private void saveThemeForUser(String username, String theme) {
        ContentResolver resolver = getContentResolver();
        ContentValues values = new ContentValues();
        values.put("theme", theme);
        resolver.update(USER_CONTENT_URI, values, "username = ?", new String[]{username});
    }
}
