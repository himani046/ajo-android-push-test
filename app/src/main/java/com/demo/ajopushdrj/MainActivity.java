package com.demo.ajopushdrj;

import android.Manifest;
import android.app.Activity;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

public class MainActivity extends Activity {
    private static final int NOTIFICATION_PERMISSION_REQUEST = 1001;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        showStatus();
        requestNotificationPermissionIfNeeded();
    }

    private void showStatus() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER);
        layout.setPadding(32, 32, 32, 32);

        TextView title = new TextView(this);
        title.setText("AJO Android Push Test");
        title.setTextSize(24);
        title.setGravity(Gravity.CENTER);

        TextView details = new TextView(this);
        details.setTextSize(16);
        details.setGravity(Gravity.CENTER);
        details.setPadding(0, 24, 0, 0);
        String adobeStatus = BuildConfig.AEP_ENVIRONMENT_FILE_ID.isEmpty()
            ? "Adobe SDK: waiting for Data Collection environment ID"
            : "Adobe SDK: environment ID configured";
        details.setText(adobeStatus + "\n\nPackage: " + getPackageName()
            + "\n\nFCM: Firebase configuration is supplied during the GitHub Actions build.");

        layout.addView(title);
        layout.addView(details);
        setContentView(layout);
    }

    private void requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                new String[]{Manifest.permission.POST_NOTIFICATIONS},
                NOTIFICATION_PERMISSION_REQUEST);
        }
    }
}
