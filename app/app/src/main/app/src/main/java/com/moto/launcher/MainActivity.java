package com.moto.launcher;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.KeyEvent;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends Activity {

    private TextView clockText;
    private TextView speedText;
    private Button btnNav, btnSettings, btnBack;
    private Handler handler = new Handler();
    private SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm", Locale.getDefault());
    private SpeedProvider speedProvider;
    private int focusIndex = 0;
    private Button[] menuButtons;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        clockText = (TextView) findViewById(R.id.clockText);
        speedText = (TextView) findViewById(R.id.speedText);
        btnNav = (Button) findViewById(R.id.btnNav);
        btnSettings = (Button) findViewById(R.id.btnSettings);
        btnBack = (Button) findViewById(R.id.btnBack);
        menuButtons = new Button[]{btnNav, btnSettings, btnBack};

        btnNav.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { launchNav(); }
        });
        btnSettings.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { launchSettings(); }
        });
        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { finish(); }
        });

        speedProvider = new SpeedProvider(this);
        speedProvider.start();

        updateFocus();
        handler.post(tick);
    }

    private Runnable tick = new Runnable() {
        @Override
        public void run() {
            clockText.setText(timeFormat.format(new Date()));
            float speed = speedProvider.getSpeedKmh();
            speedText.setText(String.format(Locale.US, "%.0f", speed));
            handler.postDelayed(this, 500);
        }
    };

    private void updateFocus() {
        for (int i = 0; i < menuButtons.length; i++) {
            Button b = menuButtons[i];
            if (i == focusIndex) {
                b.setBackgroundColor(0xFFFF6600);
                b.setTextColor(0xFF000000);
            } else {
                b.setBackgroundColor(0xFF333333);
                b.setTextColor(0xFFFFFFFF);
            }
        }
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        if (intent != null && intent.hasExtra("key_action")) {
            String action = intent.getStringExtra("key_action");
            if ("UP".equals(action)) {
                focusIndex = (focusIndex + menuButtons.length - 1) % menuButtons.length;
                updateFocus();
            } else if ("DOWN".equals(action)) {
                focusIndex = (focusIndex + 1) % menuButtons.length;
                updateFocus();
            } else if ("SELECT".equals(action)) {
                menuButtons[focusIndex].performClick();
            }
        }
    }

    private void launchNav() {
        Intent i = getPackageManager().getLaunchIntentForPackage("net.osmand");
        if (i != null) startActivity(i);
    }

    private void launchSettings() {
        startActivity(new Intent(android.provider.Settings.ACTION_SETTINGS));
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_VOLUME_UP) {
            focusIndex = (focusIndex + menuButtons.length - 1) % menuButtons.length;
            updateFocus();
            return true;
        }
        if (keyCode == KeyEvent.KEYCODE_VOLUME_DOWN) {
            focusIndex = (focusIndex + 1) % menuButtons.length;
            updateFocus();
            return true;
        }
        return super.onKeyDown(keyCode, event);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacks(tick);
        if (speedProvider != null) speedProvider.stop();
    }
}
