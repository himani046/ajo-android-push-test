package com.test.ajopush;

import android.app.Application;
import android.util.Log;

import com.adobe.marketing.mobile.AdobeCallback;
import com.adobe.marketing.mobile.Edge;
import com.adobe.marketing.mobile.Identity;
import com.adobe.marketing.mobile.Lifecycle;
import com.adobe.marketing.mobile.Messaging;
import com.adobe.marketing.mobile.MobileCore;
import com.adobe.marketing.mobile.edge.identity.Identity;
import com.google.firebase.messaging.FirebaseMessaging;

public class AjoPushApplication extends Application {
    private static final String TAG = "AjoPushTest";
    private static volatile boolean adobeExtensionsReady = false;

    @Override
    public void onCreate() {
        super.onCreate();
        MobileCore.setApplication(this);

        try {
            // Android uses registerExtension() on each extension, followed by MobileCore.start().
            Identity.registerExtension();
            Lifecycle.registerExtension();
            Edge.registerExtension();
            com.adobe.marketing.mobile.edge.identity.Identity.registerExtension();
            Messaging.registerExtension();

            MobileCore.start(new AdobeCallback<Object>() {
                @Override
                public void call(Object value) {
                    String environmentId = BuildConfig.AEP_ENVIRONMENT_FILE_ID;
                    if (environmentId == null || environmentId.trim().isEmpty()) {
                        Log.w(TAG, "Adobe environment file ID is not configured. Add AEP_ENVIRONMENT_FILE_ID as a GitHub Actions variable.");
                        return;
                    }
                    MobileCore.configureWithAppID(environmentId);
                    adobeExtensionsReady = true;
                    syncFcmToken();
                }
            });
        } catch (Exception e) {
            Log.e(TAG, "Adobe Mobile SDK initialization failed", e);
        }
    }

    public static void syncFcmToken() {
        if (!adobeExtensionsReady) return;
        try {
            FirebaseMessaging.getInstance().getToken().addOnCompleteListener(task -> {
                if (!task.isSuccessful()) {
                    Log.w(TAG, "FCM token retrieval failed", task.getException());
                    return;
                }
                String token = task.getResult();
                if (token != null && !token.isEmpty()) {
                    MobileCore.setPushIdentifier(token);
                    Log.i(TAG, "FCM token registered with Adobe Mobile SDK.");
                }
            });
        } catch (IllegalStateException e) {
            Log.w(TAG, "Firebase is not configured. Add google-services.json through the GitHub Actions secret.", e);
        }
    }

    public static void updatePushToken(String token) {
        if (adobeExtensionsReady && token != null && !token.isEmpty()) {
            MobileCore.setPushIdentifier(token);
            Log.i(TAG, "Refreshed FCM token sent to Adobe Mobile SDK.");
        }
    }
}
