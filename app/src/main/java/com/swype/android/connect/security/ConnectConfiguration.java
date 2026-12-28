package com.swype.android.connect.security;

import android.app.Service;
import android.content.Context;
import android.content.res.AssetManager;
import android.webkit.URLUtil;
import com.swype.android.connect.util.EncryptUtils;
import com.swype.android.connect.util.Logger;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.StringReader;
import java.util.HashMap;
import java.util.Map;

/* JADX INFO: loaded from: classes.dex */
public class ConnectConfiguration {
    private static final String ASSET_DATA_FILES_FOLDER = "files";
    private static final String CONFIGURATION_FILE_ON_APK = "files/connect.dat";
    private static final int CONFIGURATION_INVALID = 0;
    private static final int CONFIGURATION_UNKNOWN = 2;
    private static final int CONFIGURATION_VALID = 1;
    private static final int DEFAULT_DEFAULT_DELAY = 300;
    private static final int DEFAULT_DEFAULT_LOADTIME = 3600;
    private static final int DEFAULT_LOGGING = 6;
    private static final int DEFAULT_POLLING_DELAY = 14400;
    private static final int DEFAULT_REPORTING_FREQUENCY_IN_SECONDS = 345600;
    private static final String DEFAULT_URL = "https://api.swypeconnect.com/";
    public static final String PROPERTY_DATA_PATH = "DATA_PATH";
    public static final String PROPERTY_DEFAULT_DELAY = "DEFAULT_DELAY";
    public static final String PROPERTY_POLLING_FREQUENCY = "POLLING_FREQUENCY";
    public static final String PROPERTY_REPORTING_FREQUENCY = "REPORTING_FREQUENCY";
    public static final String PROPERTY_URL = "URL";
    private int configurationStatus;
    private Context context;
    private Map<String, String> properties;
    private static String NATIVE_DATA_FILE_DIR = "/data/data/com.swype.android.inputmethod/swypedata";
    private static final String CONFIGURATION_FILE = "connect.dat";
    private static String CONFIGURATION_FILE_ON_FILESYSTEM = NATIVE_DATA_FILE_DIR + "/" + CONFIGURATION_FILE;
    public static final String PROPERTY_LOGGING = "LOGGING";
    public static final String PROPERTY_DEFAULT_LOADTIME = "INITIAL_LOADTIME";
    private static final String[] DEVICE_PROPERTIES = {"URL", "DEFAULT_DELAY", "REPORTING_FREQUENCY", "POLLING_FREQUENCY", PROPERTY_LOGGING, PROPERTY_DEFAULT_LOADTIME};

    public ConnectConfiguration(Service service) {
        this.configurationStatus = 2;
        this.properties = new HashMap();
        updateSystemPaths(service);
        this.properties.put(PROPERTY_DATA_PATH, NATIVE_DATA_FILE_DIR);
        this.context = service;
        byte[] digest_in_config_file = getConfigurationDigest(false);
        if (!isValidConfiguration(digest_in_config_file)) {
            byte[] digest_in_config_file2 = getConfigurationDigest(true);
            if (isValidConfiguration(digest_in_config_file2)) {
            }
        }
    }

    public ConnectConfiguration(Service service, String raw) {
        this.configurationStatus = 2;
        this.properties = createFromString(raw);
        this.context = service;
        isValid(this.properties);
    }

    protected void updateSystemPaths(Service context) {
        try {
        NATIVE_DATA_FILE_DIR = "/data/data/" + context.getApplication().getPackageName() + "/swypedata";
        } catch (Exception e) {
            Logger.e("Error loading package data: " + e.getMessage());
        }
        CONFIGURATION_FILE_ON_FILESYSTEM = NATIVE_DATA_FILE_DIR + "/" + CONFIGURATION_FILE;
    }

    private boolean isValidConfiguration(byte[] digest) {
        Map<String, String> propertyList;
        if (digest == null || (propertyList = createFromDigest(digest)) == null || !isValid(propertyList)) {
            return false;
        }
        this.properties = propertyList;
        return true;
    }

    public void destroy() {
        this.context = null;
    }

    public String getProperty(String name) {
        return (this.configurationStatus == 2 || this.configurationStatus == 0 || !this.properties.containsKey(name) || this.properties.get(name).length() == 0) ? getDefaultProperty(name) : this.properties.get(name);
    }

    public int getIntProperty(String name) {
        return (this.configurationStatus == 2 || this.configurationStatus == 0 || !this.properties.containsKey(name) || this.properties.get(name).length() == 0) ? getDefaultIntProperty(name) : Integer.parseInt(this.properties.get(name));
    }

    protected String getDefaultProperty(String name) {
        if ("URL".equals(name)) {
            return DEFAULT_URL;
        }
        return null;
    }

    protected int getDefaultIntProperty(String name) {
        if ("DEFAULT_DELAY".equals(name)) {
            return DEFAULT_DEFAULT_DELAY;
        }
        if ("REPORTING_FREQUENCY".equals(name)) {
            return DEFAULT_REPORTING_FREQUENCY_IN_SECONDS;
        }
        if ("POLLING_FREQUENCY".equals(name)) {
            return DEFAULT_POLLING_DELAY;
        }
        if (PROPERTY_LOGGING.equals(name)) {
            return 6;
        }
        if (PROPERTY_DEFAULT_LOADTIME.equals(name)) {
            return DEFAULT_DEFAULT_LOADTIME;
        }
        return Integer.MIN_VALUE;
    }

    public byte[] getConfigurationDigest(boolean isFromAPK) {
        if (!isFromAPK) {
            return getConfigurationFromFileSystem(null);
        }
        try {
            return getAPKFileContents(CONFIGURATION_FILE_ON_APK);
        } catch (IOException e) {
            return null;
        }
    }

    public byte[] getConfigurationFromFileSystem(String filename) {
        if (filename == null) {
            filename = CONFIGURATION_FILE_ON_FILESYSTEM;
        }
        FileInputStream fis = null;
        try {
            File configurationFile = new File(filename);
            fis = new FileInputStream(configurationFile);
            int size = fis.available();
            if (size > 0) {
                byte[] data = new byte[size];
                fis.read(data);
                return data;
            }
        } catch (IOException e) {
        } finally {
            if (fis != null) {
                try {
                    fis.close();
                } catch (IOException e2) {
                }
            }
        }
        return null;
    }

    public byte[] getAPKFileContents(String fullpath) throws IOException {
        AssetManager am = this.context.getAssets();
        try {
            InputStream is = am.open(fullpath);
            if (is != null) {
                byte[] result = new byte[is.available()];
                is.read(result);
                is.close();
                return result;
            }
        } catch (IOException e) {
        }
        return null;
    }

    public Map<String, String> createFromString(String rawText) {
        Map<String, String> configSettings = new HashMap<>();
        BufferedReader bufReader = new BufferedReader(new StringReader(rawText));
        while (true) {
            try {
                String line = bufReader.readLine();
                if (line == null) {
                    return configSettings;
                }
                int posOfEqual = line.indexOf(61);
                if (posOfEqual >= 0) {
                    String name = line.substring(0, posOfEqual).trim();
                    String value = line.substring(posOfEqual + 1).trim();
                    configSettings.put(name, value);
                }
            } catch (IOException e) {
                return null;
            }
        }
    }

    public Map<String, String> createFromDigest(byte[] digest) {
        byte[] message = EncryptUtils.decrypt(digest);
        if (message != null) {
            return createFromString(new String(message));
        }
        return null;
    }

    public String toString() {
        StringBuffer buf = new StringBuffer();
        for (String key : this.properties.keySet()) {
            buf.append(key).append("=").append(this.properties.get(key)).append("\n");
        }
        return buf.toString();
    }

    public boolean isValid(Map<String, String> propertyList) {
        for (String propertyName : propertyList.keySet()) {
            if (isValidProperty(propertyName, propertyList.get(propertyName)) == 0) {
                this.configurationStatus = 0;
                return false;
            }
        }
        this.configurationStatus = 1;
        return true;
    }

    private int isValidProperty(String propertyName, String propertyValue) {
        String[] arr$ = DEVICE_PROPERTIES;
        for (String prop : arr$) {
            if (propertyName.equals(prop) && validateDeviceProperty(propertyName, propertyValue).booleanValue()) {
                return 1;
            }
        }
        return 0;
    }

    private Boolean validateDeviceProperty(String name, String propertyValue) {
        boolean returnValue = false;
        if (name.equals("URL")) {
            if (URLUtil.isNetworkUrl(propertyValue)) {
                returnValue = true;
            }
        } else if (name.equals("DEFAULT_DELAY")) {
            try {
                if (Integer.parseInt(propertyValue) > 0) {
                    returnValue = true;
                }
            } catch (NumberFormatException e) {
                returnValue = false;
            }
        } else if (name.equals("REPORTING_FREQUENCY")) {
            try {
                if (Integer.parseInt(propertyValue) > 0) {
                    returnValue = true;
                }
            } catch (NumberFormatException e2) {
                returnValue = false;
            }
        } else if (name.equals("POLLING_FREQUENCY")) {
            try {
                if (Integer.parseInt(propertyValue) > 0) {
                    returnValue = true;
                }
            } catch (NumberFormatException e3) {
                returnValue = false;
            }
        } else if (name.equals(PROPERTY_LOGGING)) {
            try {
                if (Integer.parseInt(propertyValue) >= 0) {
                    returnValue = true;
                }
            } catch (NumberFormatException e4) {
                returnValue = false;
            }
        } else if (name.equals(PROPERTY_DEFAULT_LOADTIME)) {
            try {
                if (Integer.parseInt(propertyValue) >= 0) {
                    returnValue = true;
                }
            } catch (NumberFormatException e5) {
                returnValue = false;
            }
        } else if (name.equals(PROPERTY_DATA_PATH)) {
            returnValue = true;
        }
        return Boolean.valueOf(returnValue);
    }

    public static String bytesToStr(byte[] data) {
        StringBuffer hexString = new StringBuffer();
        for (byte b : data) {
            hexString.append(toHex(b & 255));
        }
        return hexString.toString();
    }

    public static String toHex(int d) {
        String hex = Integer.toHexString(d);
        return d < 16 ? "0" + hex : hex;
    }

    public void overrideValues(Map<String, String> map) {
        for (String key : map.keySet()) {
            if (validateDeviceProperty(key, map.get(key)).booleanValue()) {
                this.properties.put(key, map.get(key));
            }
        }
    }
}
