package edu.uiuc.cs427app;

import android.accounts.Account;
import android.accounts.AccountManager;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class RegisterActivity extends AppCompatActivity {

    private EditText editTextUserName, editTextPassword, editTextDesignTheme;
    private Button buttonRegister;
    private AccountManager accountManager;
    private static final String ACCOUNT_TYPE = "edu.uiuc.cs427app.account";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        editTextUserName = findViewById(R.id.editTextUsername);
        editTextPassword = findViewById(R.id.editTextPassword);
        editTextDesignTheme = findViewById(R.id.editTextDesignTheme);
        buttonRegister = findViewById(R.id.buttonRegister);

        accountManager = AccountManager.get(this);

        buttonRegister.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String userName = editTextUserName.getText().toString().trim();
                String password = editTextPassword.getText().toString().trim();
                String designTheme = editTextDesignTheme.getText().toString().trim();

                if (userName.isEmpty() || password.isEmpty() || designTheme.isEmpty()) {
                    Toast.makeText(RegisterActivity.this, "Please fill in all the fields", Toast.LENGTH_SHORT).show();
                    return;
                }

                Account account = new Account(userName, ACCOUNT_TYPE);

                boolean accountCreated = accountManager.addAccountExplicitly(account, password, null);

                if (accountCreated) {
                    accountManager.setUserData(account, "designTheme", designTheme);
                    Toast.makeText(RegisterActivity.this, "Registration Successful", Toast.LENGTH_SHORT).show();
                    finish();
                }
                else {
                    Toast.makeText(
                            RegisterActivity.this,
                            "Account already exists or registration failed",
                            Toast.LENGTH_SHORT
                    ).show();
                }
            }
        });
    }
}
