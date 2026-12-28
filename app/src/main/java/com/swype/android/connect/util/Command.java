package com.swype.android.connect.util;

import com.swype.android.connect.manager.AbstractCommandManager;
import java.util.HashMap;

/* JADX INFO: loaded from: classes.dex */
public class Command {
    public String callbackClass;
    public AbstractCommandManager callbackManager;
    public String command;
    public String commandFamily;
    public int delayedFor;
    public String deviceId;
    public String fileLocation;
    public String identifier;
    public HashMap<String, Object> parameters;
    public String thirdPartyURL;
    public String transactionId;
    public int version;
    public static String POST = "POST";
    public static String GET = "GET";
    public static String PUT = "PUT";
    public static String DELETE = "DELETE";
    public boolean requireDevice = false;
    public boolean needDevice = true;
    public boolean requireSession = true;
    public String method = POST;
    public boolean hasBody = true;
    public boolean handleIOException = true;
    public boolean allowDuplicateOfCommand = true;
    public boolean notifyDownloadStatus = false;
    public int retryCount = 3;
    public boolean persistCommand = false;

    public String toString() {
        StringBuilder responseString = new StringBuilder();
        responseString.append("Command\n");
        responseString.append("commandFamily = " + this.commandFamily + "\n");
        responseString.append("version = " + String.valueOf(this.version) + "\n");
        responseString.append("command = " + this.command + "\n");
        responseString.append("deviceId = " + this.requireDevice + "\n");
        responseString.append("sessionId = " + this.requireSession + "\n");
        responseString.append("delayedFor = " + this.delayedFor + "\n");
        responseString.append("fileLocation = " + this.fileLocation + "\n");
        responseString.append("thirdPartyURL = " + this.thirdPartyURL + "\n");
        responseString.append("retryCount = " + this.retryCount + "\n");
        responseString.append("identifier = " + this.identifier + "\n");
        return responseString.toString();
    }
}
