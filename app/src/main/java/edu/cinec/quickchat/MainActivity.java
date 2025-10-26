package edu.cinec.quickchat;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import androidx.appcompat.app.AppCompatActivity;
import edu.cinec.quickchat.utils.SessionManager;

public class MainActivity extends AppCompatActivity {
    private static final int SPLASH_DELAY = 2000; // 2 seconds
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize SessionManager
        sessionManager = new SessionManager(this);

        // Navigate after delay
        new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
            @Override
            public void run() {
                navigateToNextScreen();
            }
        }, SPLASH_DELAY);
    }

    private void navigateToNextScreen() {
        if (sessionManager.isLoggedIn()) {
            // User is logged in, go to Home
            startActivity(new Intent(MainActivity.this, HomeActivity.class));
        } else {
            // User not logged in, go to Login
            startActivity(new Intent(MainActivity.this, LoginActivity.class));
        }
        finish();
    }
}