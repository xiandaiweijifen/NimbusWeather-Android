package edu.uiuc.cs427app;

import android.accounts.Account;
import android.accounts.AccountManager;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

public class RegisterActivity extends AppCompatActivity {

    private EditText editTextUserName, editTextPassword;
    LinearLayout colorThemeGroup;
    private Button buttonRegister;
    private AccountManager accountManager;
    private static final String ACCOUNT_TYPE = "edu.uiuc.cs427app.account";
    private int selectedTheme = R.style.Theme_MyFirstApp;
    private FloatingActionButton selectedColorButton;
    private SharedPreferences themePreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Retrieve the last stored theme or the default and set the theme
        themePreferences = getSharedPreferences("colorTheme", MODE_PRIVATE);
        int themeId = themePreferences.getInt("dynamicTheme", R.style.Theme_MyFirstApp);
        setTheme(themeId);

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        editTextUserName = findViewById(R.id.editTextUsername);
        editTextPassword = findViewById(R.id.editTextPassword);

        colorThemeGroup = findViewById(R.id.themeGroup);

        // Add check mark to selected button
        selectedColorButton = findViewById(getButtonIdFromThemeId(themeId));
        selectedColorButton.setImageResource(R.drawable.ic_check);
        // Add click listeners to all theme buttons and handle logic
        getSelectedColor();

        buttonRegister = findViewById(R.id.buttonRegister);
        accountManager = AccountManager.get(this);

        buttonRegister.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String userName = editTextUserName.getText().toString().trim();
                String password = editTextPassword.getText().toString().trim();

                if (userName.isEmpty() || password.isEmpty()) {
                    Toast.makeText(RegisterActivity.this, "Please fill in all the fields", Toast.LENGTH_SHORT).show();
                    return;
                }

                Account account = new Account(userName, ACCOUNT_TYPE);

                boolean accountCreated = accountManager.addAccountExplicitly(account, password, null);

                if (accountCreated) {
                    selectedTheme = themePreferences.getInt("dynamicTheme", R.style.Theme_MyFirstApp);
                    accountManager.setUserData(account, "designTheme", String.valueOf(selectedTheme));

                    // Save the selected theme
                    SharedPreferences.Editor editor = themePreferences.edit();
                    editor.putInt(userName, selectedTheme);
                    editor.apply();

                    Toast.makeText(RegisterActivity.this, "Registration Successful", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(RegisterActivity.this, MainActivity.class);
                    intent.putExtra("username", userName);
                    startActivity(intent);
                    finish();
                } else {
                    Toast.makeText(RegisterActivity.this, "Account already exists or registration failed", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    public void getSelectedColor() {
        for (int i = 0; i < colorThemeGroup.getChildCount(); i++) {
            FloatingActionButton button = (FloatingActionButton) colorThemeGroup.getChildAt(i);
            button.setOnClickListener(color -> {
                if (selectedColorButton != null) {
                    // Remove check mark from previous selected button
                    selectedColorButton.setImageDrawable(null);
                }
                // Add check mark to newly selected button
                button.setImageResource(R.drawable.ic_check);
                selectedColorButton = button;

                switch (color.getId()) {
                    case R.id.blueBtn:
                        selectedTheme = R.style.Theme1;
                        break;
                    case R.id.purpleBtn:
                        selectedTheme = R.style.Theme_MyFirstApp;
                        break;
                    case R.id.greenBtn:
                        selectedTheme = R.style.Theme2;
                        break;
                    case R.id.redBtn:
                        selectedTheme = R.style.Theme3;
                        break;
                    case R.id.orangeBtn:
                        selectedTheme = R.style.Theme4;
                        break;
                }
                // Save selected theme to dynamicTheme key
                SharedPreferences.Editor editor = themePreferences.edit();
                editor.putInt("dynamicTheme", selectedTheme);
                editor.apply();
                // Recreate page so theme is applied
                recreate();
            });
        }
    }

    private int getButtonIdFromThemeId(int themeId) {
        switch (themeId) {
            case R.style.Theme1:
                return R.id.blueBtn;
            case R.style.Theme_MyFirstApp:
                return R.id.purpleBtn;
            case R.style.Theme2:
                return R.id.greenBtn;
            case R.style.Theme3:
                return R.id.redBtn;
            case R.style.Theme4:
                return R.id.orangeBtn;
            default:
                return R.style.Theme_MyFirstApp;
        }
    }
}
