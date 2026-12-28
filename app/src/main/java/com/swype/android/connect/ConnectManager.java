package com.swype.android.connect;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Build;
import android.os.Handler;
import android.os.Message;
import android.os.StatFs;
import com.swype.android.connect.manager.AbstractCommandManager;
import com.swype.android.connect.manager.DeviceManager;
import com.swype.android.connect.manager.SessionManager;
import com.swype.android.connect.security.RequestKey;
import com.swype.android.connect.util.Command;
import com.swype.android.connect.util.Logger;
import com.swype.android.connect.util.Response;
import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.lang.ref.WeakReference;
import java.net.HttpURLConnection;
import java.net.ProtocolException;
import java.net.URL;
import java.util.HashMap;
import java.util.Iterator;
import java.util.concurrent.LinkedBlockingQueue;
import javax.net.ssl.HttpsURLConnection;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class ConnectManager extends Thread {
    static final String ACTION = "android.net.conn.CONNECTIVITY_CHANGE";
    public static final String DELAY_REQUEST = "DELAY_REQUEST";
    public static final String EMPTY = "";
    public static final String FAILURE = "FAILURE";
    public static final String INVALID_ARGUMENT = "INVALID_ARGUMENT";
    public static final String INVALID_BUILD = "INVALID_BUILD";
    public static final String INVALID_COMMAND = "INVALID_COMMAND";
    public static final String INVALID_COMMAND_FAMILY = "INVALID_COMMAND_FAMILY";
    public static final String INVALID_DEVICE = "INVALID_DEVICE";
    public static final String INVALID_LANGUAGE = "INVALID_LANGUAGE";
    public static final String INVALID_LICENSE = "INVALID_LICENSE";
    public static final String INVALID_MESSAGE = "INVALID_MESSAGE";
    public static final String INVALID_REQUEST = "INVALID_REQUEST";
    public static final String INVALID_SESSION = "INVALID_SESSION";
    public static final String INVALID_TRANSACTION = "INVALID_TRANSACTION";
    private static final int MESSAGE_DELAY_COMMAND = 0;
    private static final int MESSAGE_DELAY_PROCESS = 1;
    private static final int MESSAGE_HANDLE_CALLBACK = 2;
    private static final int MESSAGE_HANDLE_IOEXCEPTION = 3;
    private static final int MESSAGE_LAST = 3;
    public static final String SUCCESS = "SUCCESS";
    public static final String SYSTEM_ERROR = "SYSTEM_ERROR";
    public static final String VALIDATE_DEVICE = "VALIDATE_DEVICE";
    private ConnectClient client;
    private volatile String deviceId;
    private volatile boolean isRunning;
    private volatile MessageHandler mHandler;
    private volatile boolean quit;
    private String requestKey;
    ConnectClient.ResponseListener responseListener;
    private String serverURL;
    private volatile String sessionId;
    private static int DEFAULT_DELAY_SECONDS = 300;
    private static int MAX_DELAY_SECONDS = 5184000;
    private static int MAX_DELAY_SECONDS_INTERNAL = 900;
    private static int DELAY_BETWEEN_CONNECTIONS = 1000;
    private volatile LinkedBlockingQueue<Command> commandQueue = new LinkedBlockingQueue<>();
    private boolean processingCommand = false;
    private volatile boolean hasConnectivity = false;
    private volatile boolean delayQueueProcessing = false;
    private boolean hasWifi = false;
    private boolean hasMobile = false;
    private boolean isMobileRoaming = false;
    private String encoding = "UTF-8";
    private final BroadcastReceiver mConnectivityCheckReceiver = new BroadcastReceiver() { // from class: com.swype.android.connect.ConnectManager.1
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            String reason = intent.getStringExtra("reason");
            boolean isFailover = intent.getBooleanExtra("isFailover", false);
            NetworkInfo currentNetworkInfo = (NetworkInfo) intent.getParcelableExtra("networkInfo");
            NetworkInfo otherNetworkInfo = (NetworkInfo) intent.getParcelableExtra("otherNetwork");
            Logger.i("mConnectivityCheckReceiver.onReceive(), Reason :" + reason + ", FailOver :" + isFailover + ", Current Network Info : " + currentNetworkInfo + ", OtherNetwork Info :" + otherNetworkInfo);
            ConnectManager.this.checkAvailableNetworkConnections();
        }
    };

    public ConnectManager(ConnectClient connectClient) {
        this.client = connectClient;
    }

    private static class MessageHandler extends Handler {
        static final /* synthetic */ boolean $assertionsDisabled;
        private final WeakReference<ConnectManager> mgrRef;

        static {
            $assertionsDisabled = !ConnectManager.class.desiredAssertionStatus();
        }

        public MessageHandler(ConnectManager mgr) {
            this.mgrRef = new WeakReference<>(mgr);
        }

        public void stop() {
            this.mgrRef.clear();
            for (int what = 0; what <= 3; what++) {
                removeMessages(what);
            }
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            if (!$assertionsDisabled && msg.what > 3) {
                throw new AssertionError();
            }
            ConnectManager ime = this.mgrRef.get();
            if (ime != null) {
                ime.handleMessage(this, msg);
            }
        }

        public void sendMessageDelayedSeconds(Message msg, int seconds) {
            int milliseconds = seconds * 1000;
            sendMessageDelayed(msg, milliseconds);
        }

        public void sendMessageDelayedMinutes(Message msg, int minutes) {
            int milliseconds = minutes * 60 * 1000;
            sendMessageDelayed(msg, milliseconds);
        }
    }

    @Override // java.lang.Thread
    public void start() {
        if (!this.isRunning) {
            this.serverURL = this.client.getConfigurationValue("URL");
            DEFAULT_DELAY_SECONDS = this.client.getConfigurationIntValue("DEFAULT_DELAY");
            this.isRunning = true;
            this.quit = false;
            setPriority(1);
            this.mHandler = new MessageHandler(this);
            checkAvailableNetworkConnections();
            IntentFilter filter = new IntentFilter("android.net.conn.CONNECTIVITY_CHANGE");
            filter.addAction(ConnectClient.REFRESH_CONNECTION_DATA_INTENT);
            this.client.registerReceiver(this.mConnectivityCheckReceiver, filter);
            super.start();
        }
    }

    @Override // java.lang.Thread, java.lang.Runnable
    public void run() {
        while (!this.quit) {
            if (this.hasConnectivity && !this.delayQueueProcessing) {
                processNextCommand(this.mHandler);
            }
            try {
                Thread.sleep(DELAY_BETWEEN_CONNECTIONS);
            } catch (InterruptedException e) {
            }
        }
        this.isRunning = false;
    }

    public void destroy() {
        if (this.isRunning) {
            this.client.unregisterReceiver(this.mConnectivityCheckReceiver);
        }
        if (this.mHandler != null) {
            this.mHandler.stop();
        }
        this.client = null;
        this.mHandler = null;
        this.quit = true;
        this.isRunning = false;
    }

    protected void handleMessage(MessageHandler handle, Message message) {
        Command command;
        AbstractCommandManager manager;
        switch (message.what) {
            case 0:
                if (message.obj instanceof Command) {
                    sendCommand((Command) message.obj);
                }
                break;
            case 1:
                this.delayQueueProcessing = false;
                break;
            case 2:
                if (message.obj instanceof Response) {
                    Response response = (Response) message.obj;
                    Command command2 = response.initialCommand;
                    AbstractCommandManager manager2 = command2.callbackManager;
                    command2.callbackManager = null;
                    if (manager2 != null) {
                        if (response.fileLocation != null) {
                            File tempfile = new File(response.fileLocation);
                            response.file = tempfile;
                            manager2.onFileResponse(response);
                        } else {
                            manager2.onResponse(response);
                        }
                    } else {
                        Logger.e("MESSAGE_HANDLE_CALLBACK callback manager is missing!!! command: " + response.initialCommand.commandFamily + "." + response.initialCommand.command);
                    }
                    if (this.responseListener != null) {
                        this.responseListener.onResponse(response);
                    }
                    break;
                } else if ((message.obj instanceof Command) && (manager = (command = (Command) message.obj).callbackManager) != null) {
                    manager.onDownloadStatusResponse(command, message.arg1, message.arg2);
                    break;
                }
                break;
            case 3:
                if (message.obj instanceof Command) {
                    Command command3 = (Command) message.obj;
                    AbstractCommandManager manager3 = command3.callbackManager;
                    command3.callbackManager = null;
                    manager3.onIOExceptionResponse(command3);
                }
                break;
        }
    }

    public synchronized void sendCommand(Command command) {
        if (command.allowDuplicateOfCommand || !isCommandInQueue(command.commandFamily, command.command)) {
            this.commandQueue.add(command);
        }
        if (command.persistCommand) {
            persistCommand(command);
        }
    }

    protected void processNextCommand(MessageHandler handle) {
        processNextCommand(handle, 0);
    }

    protected void processNextCommand(MessageHandler handle, int location) {
        boolean delay = false;
        Command command = null;
        if (this.hasConnectivity) {
            synchronized (this) {
                try {
                    if (location == 0) {
                        command = this.commandQueue.peek();
                    } else if (location <= this.commandQueue.size()) {
                        int currentCount = 0;
                        Iterator<Command> iter = this.commandQueue.iterator();
                        while (iter.hasNext()) {
                            command = iter.next();
                            if (currentCount == location) {
                                break;
                            } else {
                                currentCount++;
                            }
                        }
                    }
                } catch (Throwable th) {
                    throw th;
                }
            }
            if (command != null) {
                if (this.deviceId == null) {
                    this.deviceId = this.client.getSwypeDeviceId();
                }
                if (command.requireDevice && this.deviceId == null && this.deviceId == null) {
                    if (!isCommandInQueue(DeviceManager.COMMAND_FAMILY, DeviceManager.ValidCommands.register.toString())) {
                        Logger.d("ProcessCommand()  deviceId is null, no queued register device command found -- sending register request");
                        this.client.postMessage(34);
                    }
                    delay = true;
                }
                if (command.needDevice && this.deviceId == null) {
                    delay = true;
                } else if (command.requireSession && this.sessionId == null) {
                    this.sessionId = this.client.getSessionId();
                    if (this.sessionId == null) {
                        if (!isCommandInQueue(SessionManager.COMMAND_FAMILY, SessionManager.ValidCommands.create.toString())) {
                            Logger.d("ProcessCommand()  sessionId is null, no queued create session command found -- sending session create request");
                            this.client.postMessage(38);
                        }
                        delay = true;
                    }
                }
                if (this.requestKey == null) {
                    this.requestKey = RequestKey.getKey();
                }
                if (!delay) {
                    processCommand(handle, command);
                } else {
                    processNextCommand(handle, location + 1);
                }
            }
        }
    }

    private boolean hasSufficientSpace(int length) {
        StatFs stat = new StatFs(this.client.getCacheDir().getPath());
        long blockSize = stat.getBlockSize();
        long availableBlocks = stat.getAvailableBlocks();
        long freeSpace = availableBlocks * blockSize;
        return ((long) length) < freeSpace;
    }

    private boolean allowsOutput() {
        if (Build.VERSION.SDK_INT < 14) {
            return true;
        }
        return false;
    }

    private void processCommand(MessageHandler handle, Command command) {
        HttpURLConnection serverConn = null;
        boolean connectionError = false;
        boolean ioException = false;
        if (!this.processingCommand) {
            this.processingCommand = true;
            try {
                serverConn = connectToUrl(command);
                System.setProperty("http.keepAlive", "false");
                serverConn.setAllowUserInteraction(false);
                if (allowsOutput()) {
                    serverConn.setDoOutput(true);
                }
                serverConn.setUseCaches(false);
                serverConn.setRequestMethod(command.method);
                Logger.d("ConnectManager processCommand()  URL: [" + serverConn.getURL() + "]");
                if (command.hasBody) {
                    serverConn.setDoInput(true);
                    JSONObject json = generateBody(command);
                    String body = json.toString();
                    byte[] encodedBody = body.getBytes(this.encoding);
                    serverConn.setRequestProperty("Content-Type", "text/json");
                    serverConn.setRequestProperty("Content-Length", Integer.toString(encodedBody.length));
                    OutputStream os = serverConn.getOutputStream();
                    os.write(encodedBody);
                    os.close();
                    Logger.d("ConnectManager sendingBody() --- " + body);
                }
                serverConn.connect();
            } catch (ProtocolException ex) {
                Logger.d("ConnectManager.processCommand() - send - ProtocolException " + ex.getMessage());
                statusMessage("Protocol Exception: " + ex.toString());
                connectionError = true;
            } catch (IOException ex2) {
                Logger.d("ConnectManager.processCommand() - send - IOException " + ex2.getMessage());
                statusMessage("IO Exception: " + ex2.toString());
                connectionError = true;
            } catch (JSONException ex3) {
                Logger.d("ConnectManager.processCommand() - send - JSONException " + ex3.getMessage());
                statusMessage("JSON Exception: " + ex3.toString());
                connectionError = true;
            }
            try {
                Logger.d("serverConn.getResponseCode(" + serverConn.getResponseCode() + ")");
                if (serverConn.getResponseCode() == 406 || serverConn.getResponseCode() == 403) {
                    ioException = true;
                }
                if (serverConn.getResponseCode() != 200) {
                    connectionError = true;
                }
            } catch (IOException e) {
                Logger.e("IOException trying to get response code" + e.getMessage());
                connectionError = true;
            } catch (NullPointerException e2) {
                Logger.e("IOException trying to get response code" + e2.getMessage());
                connectionError = true;
            }
            if (!connectionError) {
                File tempfile = null;
                try {
                    int len = serverConn.getContentLength();
                    if (len > 0 && serverConn.getContentType().contains("json")) {
                        InputStream is = serverConn.getInputStream();
                        BufferedReader reader = new BufferedReader(new InputStreamReader(is, this.encoding), 1024);
                        StringBuilder sb = new StringBuilder();
                        sb.append(reader.readLine());
                        is.close();
                        reader.close();
                        String temp = sb.toString();
                        Logger.d("SwypeConnect", "BACK: " + temp);
                        JSONObject result = new JSONObject(temp);
                        processResult(handle, command, result);
                    } else if ((len > 0 || len == -1) && hasSufficientSpace(len)) {
                        boolean reportDownload = command.notifyDownloadStatus;
                        int totalRead = 0;
                        int totalBuffered = 0;
                        int interval = len / 100;
                        Logger.d("Downloading file now. total size is: [" + len + "]");
                        BufferedInputStream is2 = new BufferedInputStream(serverConn.getInputStream());
                        tempfile = File.createTempFile("temp", ".download", this.client.getCacheDir());
                        BufferedOutputStream os2 = new BufferedOutputStream(new FileOutputStream(tempfile));
                        boolean finished = false;
                        while (!finished) {
                            int oneByte = is2.read();
                            if (oneByte != -1) {
                                os2.write(oneByte);
                                totalRead++;
                                totalBuffered++;
                            } else {
                                finished = true;
                            }
                            if (reportDownload && (totalBuffered >= interval || finished)) {
                                processDownloadStatusResult(command, totalRead, len);
                                totalBuffered = 0;
                            }
                            if (!isOnline()) {
                                throw new IOException("Connection lost");
                            }
                        }
                        os2.close();
                        is2.close();
                        processFileResult(handle, command, tempfile);
                    } else if ((len > 0 || len == -1) && !hasSufficientSpace(len)) {
                        boolean reportDownload2 = command.notifyDownloadStatus;
                        if (reportDownload2) {
                            processDownloadStatusResult(command, -1, len);
                        }
                    } else {
                        connectionError = true;
                    }
                } catch (IOException ex4) {
                    Logger.d("ConnectManager.processCommand() - recieve - IOException " + ex4.getMessage());
                    statusMessage("IO Exception: " + ex4.toString());
                    connectionError = true;
                    ioException = true;
                } catch (JSONException ex5) {
                    Logger.d("ConnectManager.processCommand() - recieve - JSONException " + ex5.getMessage());
                    statusMessage("JSON Exception: " + ex5.toString());
                    connectionError = true;
                } catch (Exception ex6) {
                    Logger.d("ConnectManager.processCommand() - recieve - Exception " + ex6.getMessage());
                    statusMessage("Exception: " + ex6.toString());
                    connectionError = true;
                }
                if (connectionError && tempfile != null) {
                    tempfile.delete();
                }
            }
            if (serverConn != null) {
                serverConn.disconnect();
            }
            this.processingCommand = false;
            if (!connectionError) {
                this.delayQueueProcessing = false;
                removeCommand(command);
            } else if (ioException && !command.handleIOException) {
                removeCommand(command);
                processIOException(command);
            } else {
                Logger.d("Connection Error with Connect Servers, retrying in: " + DEFAULT_DELAY_SECONDS + " seconds");
                this.delayQueueProcessing = true;
                Message msg = handle.obtainMessage(1);
                handle.sendMessageDelayedSeconds(msg, DEFAULT_DELAY_SECONDS);
            }
        }
    }

    private JSONObject generateBody(Command command) throws JSONException {
        JSONObject body = new JSONObject();
        if (command.requireDevice) {
            body.put("deviceId", this.deviceId);
        }
        if (command.requireSession) {
            body.put("sessionId", this.sessionId);
        }
        body.put("key", this.requestKey);
        if (command.transactionId != null) {
            body.put("transactionId", command.transactionId);
        }
        String debugResponse = this.client.getDebugResponse();
        if (debugResponse != null && debugResponse.length() > 0) {
            Logger.d("adding debug response request: " + debugResponse);
            command.parameters.put("debug", debugResponse);
        }
        for (String key : command.parameters.keySet()) {
            Object value = command.parameters.get(key);
            if (value instanceof String) {
                body.put(key, value);
            } else if ((value instanceof Long) || (value instanceof Integer) || (value instanceof Boolean)) {
                body.put(key, String.valueOf(value));
            } else if (value instanceof HashMap) {
                JSONObject property = new JSONObject();
                for (String valueKey : ((HashMap<String, ?>) value).keySet()) {
                    String valueValue = (String) ((HashMap) value).get(valueKey);
                    property.put(valueKey, valueValue);
                }
                body.put(key, property);
            } else if (value instanceof JSONObject) {
                body.put(key, value);
            } else if (value instanceof JSONArray) {
                body.put(key, value);
            } else {
                Logger.d("Error: unusable key type key=" + key + " value=" + value);
            }
        }
        return body;
    }

    private void processFileResult(MessageHandler handle, Command command, File filehandler) {
        Response response = new Response();
        response.command = command.command;
        response.commandFamily = command.commandFamily;
        response.deviceId = command.deviceId;
        response.transactionId = command.transactionId;
        response.identifier = command.identifier;
        response.status = SUCCESS;
        response.initialCommand = command;
        response.fileLocation = filehandler.getAbsolutePath();
        response.file = filehandler;
        Message msg = handle.obtainMessage(2);
        msg.obj = response;
        handle.sendMessage(msg);
        String status = "Downloaded File: \n" + filehandler.getAbsolutePath() + "\nSize: " + filehandler.length();
        statusMessage(status);
    }

    private void processDownloadStatusResult(Command command, int downloaded, int total) {
        Message msg = this.mHandler.obtainMessage(2);
        msg.obj = command;
        msg.arg1 = downloaded;
        msg.arg2 = total;
        this.mHandler.sendMessage(msg);
    }

    private void processResult(MessageHandler handle, Command command, JSONObject result) {
        Response response = new Response();
        String status = null;
        Boolean commandProcessed = false;
        try {
            if (result.has("status")) {
                status = (String) result.get("status");
                result.remove("status");
            }
            response.status = status;
            response.command = command.command;
            response.commandFamily = command.commandFamily;
            response.identifier = command.identifier;
            if (result.has("deviceId")) {
                response.deviceId = result.getString("deviceId");
                result.remove("deviceId");
            }
            if (result.has("sessionId")) {
                response.sessionId = result.getString("sessionId");
                result.remove("sessionId");
            }
            if (result.has("transactionId")) {
                response.transactionId = result.getString("transactionId");
                result.remove("transactionId");
            }
            if (result.has("url")) {
                response.thirdPartyURL = result.getString("url");
                result.remove("url");
            }
            if (result.has("key")) {
                result.remove("key");
            }
            if (INVALID_DEVICE.equals(status)) {
                if (command.commandFamily.equals(DeviceManager.COMMAND_FAMILY)) {
                    commandProcessed = true;
                } else {
                    this.deviceId = null;
                    this.client.postMessage(71);
                    if (!this.client.isAutomationSuppressed()) {
                        this.client.postMessage(34);
                    }
                }
            } else if (INVALID_SESSION.equals(status)) {
                this.sessionId = null;
                this.client.postMessage(70);
                this.client.postMessage(38);
            } else if (INVALID_TRANSACTION.equals(status)) {
                response.transactionId = null;
                commandProcessed = true;
            } else if (SYSTEM_ERROR.equals(status) || INVALID_REQUEST.equals(status) || INVALID_COMMAND.equals(status) || INVALID_COMMAND_FAMILY.equals(status)) {
                Message msg = handle.obtainMessage(0);
                msg.obj = command;
                handle.sendMessageDelayedSeconds(msg, DEFAULT_DELAY_SECONDS);
            } else if (DELAY_REQUEST.equals(status)) {
                if (result.has("delayFor")) {
                    response.delayedFor = result.getInt("delayFor");
                } else {
                    response.delayedFor = DEFAULT_DELAY_SECONDS;
                }
                command.delayedFor = response.delayedFor;
                if (response.delayedFor > MAX_DELAY_SECONDS) {
                    response.delayedFor = MAX_DELAY_SECONDS;
                }
                if (response.delayedFor < MAX_DELAY_SECONDS_INTERNAL) {
                    Message msg2 = handle.obtainMessage(0);
                    msg2.obj = command;
                    handle.sendMessageDelayedSeconds(msg2, command.delayedFor);
                } else {
                    commandProcessed = true;
                }
            } else if (VALIDATE_DEVICE.equals(status)) {
                Handler h = this.client.getHandler();
                Message msg3 = h.obtainMessage(37);
                if (result.has("propertiesToValidate")) {
                    HashMap<String, Object> parameters = new HashMap<>();
                    parameters.put("propertiesToValidate", result.getString("propertiesToValidate"));
                    response.parameters = parameters;
                }
                msg3.obj = response;
                h.sendMessage(msg3);
            } else if (SUCCESS.equals(status) || FAILURE.equals(status) || INVALID_ARGUMENT.equals(status) || INVALID_BUILD.equals(status) || INVALID_LICENSE.equals(status) || INVALID_LANGUAGE.equals(status) || INVALID_MESSAGE.equals(status) || EMPTY.equals(status)) {
                commandProcessed = true;
            } else {
                Logger.e("ConnectManager.ProcessResult() UNKNOWN COMMAND: " + status);
            }
            HashMap<String, Object> parameters2 = new HashMap<>();
            Iterator<String> itKeys = result.keys();
            while (itKeys.hasNext()) {
                String key = itKeys.next();
                Object value = result.get(key);
                parameters2.put(key, value);
            }
            response.parameters = parameters2;
        } catch (JSONException ex) {
            Logger.d("ConnectManager.processResult() - JSONException " + ex.getMessage());
            statusMessage("JSON exception: " + ex.toString());
        } catch (Exception ex2) {
            Logger.d("ConnectManager.processResult() - Exception " + ex2.getMessage());
            statusMessage("Exception: " + ex2.toString());
        }
        statusMessage(status);
        if (commandProcessed.booleanValue()) {
            response.initialCommand = command;
            Message msg4 = handle.obtainMessage(2);
            msg4.obj = response;
            handle.sendMessage(msg4);
            return;
        }
        int i = command.retryCount;
        command.retryCount = i - 1;
        if (i >= 0) {
            Message msg5 = handle.obtainMessage(0);
            msg5.obj = command;
            handle.sendMessageDelayedSeconds(msg5, DEFAULT_DELAY_SECONDS);
        }
    }

    private void processIOException(Command command) {
        Message msg = this.mHandler.obtainMessage(3);
        msg.obj = command;
        this.mHandler.sendMessage(msg);
    }

    private HttpURLConnection connectToUrl(Command command) throws IOException {
        String urlString;
        if (command.thirdPartyURL != null && command.thirdPartyURL.length() > 5) {
            urlString = command.thirdPartyURL;
        } else {
            urlString = this.serverURL + command.commandFamily + "/" + command.version + "/" + command.command;
        }
        URL url = new URL(urlString);
        if (url.getProtocol().equals("https")) {
            HttpURLConnection connection = (HttpsURLConnection) url.openConnection();
            return connection;
        }
        HttpURLConnection connection2 = (HttpURLConnection) url.openConnection();
        return connection2;
    }

    public static boolean checkAvailableWifiConnection(Context ctx) {
        ConnectivityManager cm = (ConnectivityManager) ctx.getSystemService("connectivity");
        return isUp(cm.getNetworkInfo(1));
    }

    public static boolean checkAvailableCellularConnection(Context ctx) {
        ConnectivityManager cm = (ConnectivityManager) ctx.getSystemService("connectivity");
        return isUp(cm.getNetworkInfo(0)) || isUp(cm.getNetworkInfo(6));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void checkAvailableNetworkConnections() {
        this.hasConnectivity = false;
        this.hasWifi = checkAvailableWifiConnection(this.client);
        this.hasMobile = checkAvailableCellularConnection(this.client);
        this.isMobileRoaming = false;
        if (this.hasMobile) {
            ConnectivityManager cm = (ConnectivityManager) this.client.getSystemService("connectivity");
            if (isRoaming(cm.getNetworkInfo(0))) {
                this.isMobileRoaming = true;
            }
        }
        if (this.hasWifi) {
            this.hasConnectivity = true;
        } else if (this.hasMobile && ConnectClient.isDataConnectionPermitted(this.client)) {
            this.hasConnectivity = true;
        }
    }

    public boolean isOnline() {
        return this.hasConnectivity;
    }

    private static boolean isUp(NetworkInfo nwi) {
        return nwi != null && nwi.getState() == NetworkInfo.State.CONNECTED;
    }

    private boolean isRoaming(NetworkInfo nwi) {
        return nwi != null && nwi.isRoaming();
    }

    public void registerResponseListener(ConnectClient.ResponseListener l) {
        this.responseListener = l;
    }

    private void statusMessage(String msg) {
        if (this.client != null) {
            this.client.sendStatus(msg);
        }
    }

    private boolean isCommandInQueue(String commandFamily, String command) {
        for (Command queuedCommand : this.commandQueue) {
            if (queuedCommand.commandFamily.equals(commandFamily) && queuedCommand.command.equals(command)) {
                return true;
            }
        }
        return false;
    }

    private void removeCommand(Command command) {
        synchronized (this) {
            this.commandQueue.remove(command);
            if (command.persistCommand) {
                removePersistedCommand(command);
            }
        }
    }

    private boolean persistCommand(Command command) {
        return true;
    }

    private boolean removePersistedCommand(Command command) {
        return true;
    }

    private void loadPersistedCommands() {
    }
}
