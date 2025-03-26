package edu.uiuc.cs427app;

import android.accounts.Account;
import android.accounts.AccountManager;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.content.Intent;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {
    private EditText editTextUsername, editTextPassword;
    //private ImageButton togglePassword;
    private AccountManager accountManager;
    private static final String ACCOUNT_TYPE = "edu.uiuc.cs427app.account";


    // load xml resource, ui/listeners
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // Initialize views (ui elements): login
        editTextUsername = findViewById(R.id.editTextUsername);
        editTextPassword = findViewById(R.id.editTextPassword);
        accountManager = AccountManager.get(this);

        // Initialize views (ui elements): buttons and links
        Button buttonLogin = findViewById(R.id.buttonLogin);
        TextView textViewRegister = findViewById(R.id.textViewRegister);

        // On Click Event listeners
        buttonLogin.setOnClickListener(v -> loginUser());
        textViewRegister.setOnClickListener(v -> startActivity(new Intent(this, RegisterActivity.class)));

    }

    // validate input credentials for login
    private void loginUser() {
        String username = editTextUsername.getText().toString().trim();
        String password = editTextPassword.getText().toString().trim();

        if (username.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, R.string.input_error, Toast.LENGTH_SHORT).show();
            return;
        }

        // check if credentials are valid
        Account[] accounts = accountManager.getAccountsByType(ACCOUNT_TYPE);
        for (Account account : accounts) {
            // if valid move to main activity
            if (account.name.equals(username) && accountManager.getPassword(account).equals(password)) {
                Toast.makeText(this,R.string.login_success, Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                intent.putExtra("username", username); // pass to Main, maybe it will be user later?
                startActivity(intent);
                finish();
                return;
            }
        }
        // invalid account credentials
        Toast.makeText(this, R.string.login_failure, Toast.LENGTH_SHORT).show();
    }

}