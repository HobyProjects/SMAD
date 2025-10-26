package edu.cinec.quickchat;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {

    private EditText inputEmail;
    private EditText inputPassword;
    private View btnLogin;
    private TextView btnRegister;
    private TextView btnForgotPassword;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        inputEmail = findViewById(R.id.inputEmail);
        inputPassword = findViewById(R.id.inputPassword);
        btnLogin = findViewById(R.id.btnLogin);
        btnRegister = findViewById(R.id.btnRegister);
        btnForgotPassword = findViewById(R.id.btnForgotPassword);

        btnLogin.setOnClickListener(v -> doLogin());
        btnRegister.setOnClickListener(v -> startActivity(new Intent(this, RegistrationActivity.class)));
        btnForgotPassword.setOnClickListener(v -> { /* optional flow */ });
    }

    private void doLogin() {
        String email = inputEmail.getText().toString().trim();
        String pass = inputPassword.getText().toString();

        if (TextUtils.isEmpty(email)) { inputEmail.setError("Email required"); return; }
        if (TextUtils.isEmpty(pass)) { inputPassword.setError("Password required"); return; }

        startActivity(new Intent(this, HomeActivity.class));
        finish();
    }
}
