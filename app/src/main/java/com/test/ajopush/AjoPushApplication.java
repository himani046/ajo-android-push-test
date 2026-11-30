package com.test.ajopush;

import android.app.Application;
import android.util.Log;

import com.adobe.marketing.mobile.AdobeCallback;
import com.adobe.marketing.mobile.Edge;
import com.adobe.marketing.mobile.EdgeIdentity;
import com.adobe.marketing.mobile.Identity;
import com.adobe.marketing.mobile.Lifecycle;
import com.adobe.marketing.mobile.Messaging;
import com.adobe.marketing.mobile.MobileCore;
import com.google.firebase.messaging.FirebaseMessaging;

import java.util.Arrays;

public class AjoPushApplication extends Application {
    private static final String TAG = "AjoPushTest";
    private static volatile boolean adobeExtensionsReady = false;

    @Override
    public void onCreate() {
        super.onCreate();
        MobileCore.setApplication(this);

        MobileCore.registerExtensions(
            Arrays.asList(Identity.EXTENSION, Lifecycle.EXTENSION,
                          Edge.EXTENSION, EdgeIdentity.EXTENSION, Messaging.EXTENSION),
            new AdobeCallback<Object>() {
                @Override
                public void call(Object value) {
                    String environmentId = BuildConfig.AEP_ENVIRONMENT_FILE_ID;
                    if (environmentId == null || environmentId.trim().isEmpty()) {
                        Log.w(TAG, "Adobe environment file ID not configured yet. Add AEP_ENVIRONMENT_FILE_ID as a GitHub Actions variable.");
                    } else {
                        MobileCore.configureWithAppID(environmentId);
                        adobeExtensionsReady = true;
                        syncFcmToken();
                    }
                }
            }
        );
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
            Log.w(TAG, "Firebase is not configured. Add google-services.json through GitHub Actions secret.", e);
        }
    }

    public static void updatePushToken(String token) {
        if (adobeExtensionsReady && token != null && !token.isEmpty()) {
            MobileCore.setPushIdentifier(token);
            Log.i(TAG, "Refreshed FCM token sent to Adobe Mobile SDK.");
        }
    }
}
