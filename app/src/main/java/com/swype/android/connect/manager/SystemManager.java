package com.swype.android.connect.manager;

import android.os.Bundle;
import com.swype.android.connect.ConnectClient;
import com.swype.android.connect.ConnectManager;
import com.swype.android.connect.util.Command;
import com.swype.android.connect.util.Logger;
import com.swype.android.connect.util.Response;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public class SystemManager extends AbstractCommandManager {
    public static final String COMMAND_FAMILY = "system";

    public enum ValidCommands {
        ping("ping", new String[]{ConnectManager.SUCCESS});

        private List<String> expectedResponses;
        private String name;

        ValidCommands(String name, String[] allowedResponses) {
            this.name = name;
            this.expectedResponses = Arrays.asList(allowedResponses);
        }

        @Override // java.lang.Enum
        public String toString() {
            return this.name;
        }

        public boolean isExpectedResponse(String responseStatus) {
            return this.expectedResponses.contains(responseStatus);
        }
    }

    public SystemManager(ConnectClient ctx) {
        super(ctx);
        this.version = 2;
        this.commandFamily = COMMAND_FAMILY;
        this.alarmUniqueId = 417169231;
    }

    @Override // com.swype.android.connect.manager.AbstractCommandManager
    public void start() {
        this.managerStartState = AbstractCommandManager.managerState.STARTED;
        this.client.managerStartComplete(SystemManager.class.toString());
    }

    @Override // com.swype.android.connect.manager.AbstractCommandManager
    public void destroy() {
    }

    @Override // com.swype.android.connect.manager.AbstractCommandManager
    public void onResponse(Response response) {
        if (response.command.equals(ValidCommands.ping.toString())) {
            processPingResponse(response);
        } else {
            Logger.d("unknown command sent to SystemManager");
        }
    }

    @Override // com.swype.android.connect.manager.AbstractCommandManager
    public void alarmNotification(String type, Bundle data) {
    }

    public void sendPing() {
        HashMap<String, Object> parameters = new HashMap<>();
        parameters.put("timestamp", String.valueOf(System.currentTimeMillis()));
        Command command = createCommand(ValidCommands.ping.toString(), parameters);
        command.requireDevice = false;
        command.requireSession = false;
        sendCommand(command);
    }

    private void processPingResponse(Response response) {
        Logger.d("Received Ping Response from Server");
        this.client.postMessage(1);
    }
}
