package com.swype.android.voice;

import android.content.Context;
import android.util.Log;
import com.swype.android.connect.manager.LanguageManager;
import com.swype.android.inputmethod.R;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

/* JADX INFO: loaded from: classes.dex */
public class DragonSpeechInfo {
    private static final String LOG_TAG = "DragonSpeechInfo";
    private String appName;
    private String defaultGatewayIpAddress;
    private short defaultPortId;
    private Map<String, String> languageServers = new HashMap();

    public DragonSpeechInfo(Context ctx) {
        try {
            InputStream in = ctx.getResources().openRawResource(R.raw.speech_info);
            DocumentBuilder builder = DocumentBuilderFactory.newInstance().newDocumentBuilder();
            Document doc = builder.parse(in, null);
            Element e = doc.getDocumentElement();
            this.appName = e.getAttribute("app_name");
            this.defaultGatewayIpAddress = e.getAttribute("default_gateway_ip_addr");
            this.defaultPortId = Short.decode(e.getAttribute("default_port_id")).shortValue();
            NodeList languages = doc.getElementsByTagName(LanguageManager.COMMAND_FAMILY);
            for (int i = 0; i < languages.getLength(); i++) {
                String lang_name = ((Element) languages.item(i)).getAttribute("lang_name");
                String lang_server = ((Element) languages.item(i)).getAttribute("lang_server");
                this.languageServers.put(lang_name.toLowerCase(), (lang_server == null || lang_server.length() == 0) ? this.defaultGatewayIpAddress : lang_server);
            }
            in.close();
        } catch (Throwable t) {
            Log.e(LOG_TAG, t.toString());
        }
    }

    public short getPortId() {
        return this.defaultPortId;
    }

    public String getDefaultGatewayIpAddress() {
        return this.defaultGatewayIpAddress;
    }

    public String getAppName() {
        return this.appName;
    }

    public String getLanguageServer(String languageCode) {
        String server = this.languageServers.get(languageCode.toLowerCase());
        return server == null ? this.defaultGatewayIpAddress : server;
    }

    public boolean isLanguageSupported(String languageCode) {
        return this.languageServers.containsKey(languageCode);
    }
}
