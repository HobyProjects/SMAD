package edu.cinec.quickchat;

import android.os.Bundle;
import android.view.View;
import android.widget.Switch;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

public class SettingsActivity extends AppCompatActivity {

    private Switch enterToSendSwitch;
    private Switch notificationsSwitch;
    private TextView themeValue;
    private TextView languageValue;
    private View privacySettings;
    private View helpSettings;
    private View appInfo;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        enterToSendSwitch = findViewById(R.id.enterToSendSwitch);
        notificationsSwitch = enterToSendSwitch; // single switch in this sample

        themeValue = findViewById(R.id.themeValue);
        languageValue = findViewById(R.id.languageValue);
        privacySettings = findViewById(R.id.privacySettings);
        helpSettings = findViewById(R.id.helpSettings);
        appInfo = findViewById(R.id.appInfo);

        enterToSendSwitch.setOnCheckedChangeListener((b, isChecked) -> {});
        notificationsSwitch.setOnCheckedChangeListener((b, isChecked) -> {});
        privacySettings.setOnClickListener(v -> {});
        helpSettings.setOnClickListener(v -> {});
        appInfo.setOnClickListener(v -> {});
    }
}
