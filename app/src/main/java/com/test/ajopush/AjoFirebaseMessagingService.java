package com.demo.ajopushdrj;

import com.google.firebase.messaging.FirebaseMessagingService;

public class AjoFirebaseMessagingService extends FirebaseMessagingService {
    @Override
    public void onNewToken(String token) {
        super.onNewToken(token);
        AjoPushApplication.updatePushToken(token);
    }
}
