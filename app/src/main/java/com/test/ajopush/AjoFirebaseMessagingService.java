package com.test.ajopush;

import com.google.firebase.messaging.FirebaseMessagingService;

public class AjoFirebaseMessagingService extends FirebaseMessagingService {
    @Override
    public void onNewToken(String token) {
        super.onNewToken(token);
        AjoPushApplication.updatePushToken(token);
    }
}
