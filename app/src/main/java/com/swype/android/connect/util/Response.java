package com.swype.android.connect.util;

import java.io.File;
import java.util.HashMap;

/* JADX INFO: loaded from: classes.dex */
public class Response {
    public String command;
    public String commandFamily;
    public int delayedFor;
    public String deviceId;
    public File file;
    public String fileLocation;
    public String identifier;
    public Command initialCommand;
    public HashMap<String, Object> parameters;
    public String sessionId;
    public String status;
    public String thirdPartyURL;
    public String transactionId;
    public int version;

    public String toString() {
        StringBuilder responseString = new StringBuilder();
        responseString.append("Response Object:\n");
        responseString.append("status = " + this.status + "\n");
        responseString.append("commandFamily = " + this.commandFamily + "\n");
        responseString.append("version = " + String.valueOf(this.version) + "\n");
        responseString.append("command = " + this.command + "\n");
        responseString.append("deviceId = " + this.deviceId + "\n");
        responseString.append("sessionId = " + this.sessionId + "\n");
        responseString.append("transactionId = " + this.transactionId + "\n");
        responseString.append("delayedFor = " + this.delayedFor + "\n");
        responseString.append("fileLocation = " + this.fileLocation + "\n");
        responseString.append("thirdPartyURL = " + this.thirdPartyURL + "\n");
        responseString.append("identifier = " + this.identifier + "\n");
        return responseString.toString();
    }
}
