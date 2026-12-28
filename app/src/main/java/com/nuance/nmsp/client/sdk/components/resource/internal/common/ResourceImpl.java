package com.nuance.nmsp.client.sdk.components.resource.internal.common;

import com.nuance.nmsp.client.sdk.common.defines.NMSPDefines;
import com.nuance.nmsp.client.sdk.common.oem.api.MessageSystem;
import com.nuance.nmsp.client.sdk.common.protocols.ProtocolDefines;
import com.nuance.nmsp.client.sdk.common.util.ByteConversion;
import com.nuance.nmsp.client.sdk.common.util.Util;
import com.nuance.nmsp.client.sdk.components.core.XMode;
import com.nuance.nmsp.client.sdk.components.general.Parameter;
import com.nuance.nmsp.client.sdk.components.resource.common.Manager;
import com.nuance.nmsp.client.sdk.components.resource.common.Resource;
import com.nuance.nmsp.client.sdk.components.resource.common.ResourceException;
import com.nuance.nmsp.client.sdk.components.resource.common.ResourceListener;
import java.io.ByteArrayOutputStream;
import java.util.Enumeration;
import java.util.Hashtable;
import java.util.Vector;

/* JADX INFO: loaded from: classes.dex */
public class ResourceImpl implements Resource, NMSPSessionListener, MessageSystem.MessageHandler {
    protected static final byte CMD_FREE_RESOURCE = 3;
    protected static final byte CMD_FREE_RESOURCE_ID = 4;
    protected static final byte CMD_GET_PARAM = 2;
    protected static final byte CMD_LOAD_RESOURCE = 0;
    protected static final byte CMD_SET_PARAM = 1;
    public static final byte DICT = 4;
    protected static final byte FREE_RESOURCE_REQUEST = 3;
    protected static final byte GET_PARAM_REQUEST = 2;
    protected static final byte LOAD_RESOURCE_REQUEST = 0;
    public static final byte NMAS = 5;
    public static final byte NR9_RECO = 1;
    public static final byte NR9_TTS = 2;
    public static final byte OPER = 3;
    protected static final String RESOURCE_UNLOADED_EXCEPTION = "the resource was unloaded. ";
    protected static final byte SET_PARAM_REQUEST = 1;
    protected static final int STATE_RESOURCE_LOADED = 2;
    protected static final int STATE_RESOURCE_LOADING = 1;
    protected static final int STATE_RESOURCE_UNLOADED = 0;
    protected static final long defaultReqId = 0;
    private static long e = 1;
    private ResourceListener a;
    private NMSPSessionListener b;
    private byte c;
    private MessageSystem d;
    protected NMSPDefines.Codec inputCodec;
    protected Manager manager;
    protected NMSPDefines.Codec outputCodec;
    protected long resourceId;
    protected NMSPSession session;
    protected byte tranId;
    protected int resourceState = 0;
    protected Object syncObject = new Object();
    protected Hashtable requestIds = new Hashtable();
    private Hashtable f = new Hashtable();
    protected Vector parameters = new Vector();

    public ResourceImpl(ManagerImpl managerImpl, String str, ResourceListener resourceListener, Vector vector, byte b) {
        this.tranId = (byte) 0;
        this.manager = managerImpl;
        this.session = managerImpl.getSession();
        this.a = resourceListener;
        this.inputCodec = managerImpl.getInputCodec();
        this.outputCodec = managerImpl.getOutputCodec();
        this.c = b;
        this.d = managerImpl.getMsgSys();
        this.tranId = this.session.getTransactionId();
        this.resourceId = this.session.getResourceId();
        if (vector != null) {
            for (int i = 0; i < vector.size(); i++) {
                this.parameters.addElement(((Parameter) vector.elementAt(i)).m0clone());
            }
        }
    }

    private static Parameter.Type a(String str) {
        if (str.equalsIgnoreCase("sdk")) {
            return Parameter.Type.SDK;
        }
        if (str.equalsIgnoreCase("nmsp")) {
            return Parameter.Type.NMSP;
        }
        if (str.equalsIgnoreCase("app")) {
            return Parameter.Type.APP;
        }
        if (str.equalsIgnoreCase("nss")) {
            return Parameter.Type.NSS;
        }
        if (str.equalsIgnoreCase("slog")) {
            return Parameter.Type.SLOG;
        }
        if (str.equalsIgnoreCase("nsslog")) {
            return Parameter.Type.NSSLOG;
        }
        if (str.equalsIgnoreCase("gwlog")) {
            return Parameter.Type.GWLOG;
        }
        if (str.equalsIgnoreCase("svsp")) {
            return Parameter.Type.SVSP;
        }
        if (str.equalsIgnoreCase("sip")) {
            return Parameter.Type.SIP;
        }
        if (str.equalsIgnoreCase("sdp")) {
            return Parameter.Type.SDP;
        }
        return null;
    }

    private void a(int i) {
        this.session.freeResource(this.tranId, i, this.b);
        this.a.resourceUnloaded((short) 0);
    }

    private void a(Vector vector, long j) {
        if (this.resourceState != 2) {
            this.a.getParameterFailed((short) 407, (short) 14, j);
        }
        byte[] bArr = new byte[0];
        this.requestIds.put(new Long(j), new Byte((byte) 2));
        this.f.put(new Long(j), vector);
        String str = "<gp><rid>" + j + "</rid>";
        int i = 0;
        while (true) {
            String str2 = str;
            if (i >= vector.size()) {
                this.session.postBcpMessage(ProtocolDefines.XMODE_BCP_COMMAND_GET_PARAMS, XMode.NET_CONTEXT_SEND_BCP_GET_PARAMS, (str2 + "</gp>").getBytes(), bArr, this.tranId, j, this.b, false);
                return;
            } else {
                Parameter parameter = (Parameter) vector.elementAt(i);
                str = (parameter.getType() == Parameter.Type.APP || parameter.getType() == Parameter.Type.NMSP || parameter.getType() == Parameter.Type.NSS || parameter.getType() == Parameter.Type.SVSP) ? str2 + "<" + parameter.getType() + " p=\"" + parameter.getName() + "\"/>" : str2;
                i++;
            }
        }
    }

    private void b(int i) {
        long requestId = getRequestId();
        this.session.postBcpMessage(ProtocolDefines.XMODE_BCP_COMMAND_FREE_RESOURCE_ID, XMode.NET_CONTEXT_SEND_BCP_FREE_RESOURCE_ID, ((((((("<fr><rid>" + requestId + "</rid>") + "<n>1</n>") + "<resids>") + "<res1><id>" + this.resourceId + "</id>") + "<timeout>" + i + "<timeout></res1>") + "</resids>") + "</fr>").getBytes(), null, this.tranId, requestId, this.b, true);
    }

    private void b(Vector vector, long j) {
        String str;
        int i;
        boolean z;
        int i2 = 1;
        if (this.resourceState != 2) {
            this.a.setParameterFailed((short) 407, (short) 14, j);
            return;
        }
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        byte[] bArr = new byte[4];
        this.requestIds.put(new Long(j), new Byte((byte) 1));
        int i3 = 0;
        String str2 = "<sp><rid>" + j + "</rid>";
        boolean z2 = true;
        while (i3 < vector.size()) {
            Parameter parameter = (Parameter) vector.elementAt(i3);
            if (parameter.getType() == Parameter.Type.APP || parameter.getType() == Parameter.Type.NMSP || parameter.getType() == Parameter.Type.NSS) {
                str = str2 + "<" + parameter.getType() + " p=\"" + parameter.getName() + "\" v=\"" + Util.escapeXML(new String(parameter.getValue())) + "\"/>";
                i = i2;
                z = false;
            } else {
                boolean z3 = parameter.getType() == Parameter.Type.SVSP ? false : z2;
                int i4 = i2 + 1;
                String str3 = str2 + "<" + parameter.getType().toString() + " p=\"" + parameter.getName() + "\" v=\"" + i2 + "\"/>";
                byte[] value = parameter.getValue();
                ByteConversion.intToBytes(value.length, bArr, 0);
                byteArrayOutputStream.write(bArr, 0, 4);
                byteArrayOutputStream.write(value, 0, value.length);
                str = str3;
                z = z3;
                i = i4;
            }
            i3++;
            z2 = z;
            i2 = i;
            str2 = str;
        }
        this.session.postBcpMessage(ProtocolDefines.XMODE_BCP_COMMAND_SET_PARAMS, XMode.NET_CONTEXT_SEND_BCP_SET_PARAMS, (str2 + "</sp>").getBytes(), byteArrayOutputStream.toByteArray(), this.tranId, j, this.b, z2);
        try {
            byteArrayOutputStream.close();
        } catch (Exception e2) {
        }
    }

    public static long getDefaultRequestId() {
        return 0L;
    }

    @Override // com.nuance.nmsp.client.sdk.components.resource.common.Resource
    public void freeResource(int i) throws ResourceException {
        synchronized (this.syncObject) {
            if (this.resourceState != 2) {
                throw new ResourceException(RESOURCE_UNLOADED_EXCEPTION);
            }
            this.resourceState = 0;
            this.d.send(new MessageSystem.MessageData((byte) 3, new Integer(i)), this, Thread.currentThread(), this.d.getVRAddr()[0]);
        }
    }

    public void freeResourceId(int i) throws ResourceException {
        synchronized (this.syncObject) {
            if (this.resourceState != 2) {
                throw new ResourceException(RESOURCE_UNLOADED_EXCEPTION);
            }
            this.resourceState = 0;
            this.d.send(new MessageSystem.MessageData((byte) 4, new Integer(i)), this, Thread.currentThread(), this.d.getVRAddr()[0]);
        }
    }

    public Manager getManager() {
        return this.manager;
    }

    @Override // com.nuance.nmsp.client.sdk.components.resource.common.Resource
    public long getParams(Vector vector) throws ResourceException {
        long requestId;
        int i = 0;
        if (vector == null) {
            throw new NullPointerException("parameters can not be null!");
        }
        while (true) {
            int i2 = i;
            if (i2 >= vector.size()) {
                synchronized (this.syncObject) {
                    requestId = getRequestId();
                    this.d.send(new MessageSystem.MessageData((byte) 2, new Object[]{vector, new Long(requestId)}), this, Thread.currentThread(), this.d.getVRAddr()[0]);
                }
                return requestId;
            }
            Parameter parameter = (Parameter) vector.elementAt(i2);
            if (parameter.getType() == Parameter.Type.SDK || parameter.getType() == Parameter.Type.SLOG || parameter.getType() == Parameter.Type.NSSLOG || parameter.getType() == Parameter.Type.GWLOG || parameter.getType() == Parameter.Type.SIP || parameter.getType() == Parameter.Type.SDP) {
                throw new IllegalArgumentException("Parameter type: " + parameter.getType() + " not allowed. ");
            }
            i = i2 + 1;
        }
    }

    protected synchronized long getRequestId() {
        long j;
        j = e;
        e = 1 + j;
        if (e == Long.MIN_VALUE) {
            e = 1L;
        }
        return j;
    }

    protected byte getResourceType() {
        return this.c;
    }

    @Override // com.nuance.nmsp.client.sdk.common.oem.api.MessageSystem.MessageHandler
    public void handleMessage(Object obj, Object obj2) {
        MessageSystem.MessageData messageData = (MessageSystem.MessageData) obj;
        switch (messageData.command) {
            case 1:
                Object[] objArr = (Object[]) messageData.data;
                b((Vector) objArr[0], ((Long) objArr[1]).longValue());
                break;
            case 2:
                Object[] objArr2 = (Object[]) messageData.data;
                a((Vector) objArr2[0], ((Long) objArr2[1]).longValue());
                break;
            case 3:
                a(((Integer) messageData.data).intValue());
                break;
            case 4:
                b(((Integer) messageData.data).intValue());
                break;
        }
    }

    protected void loadResource(NMSPSessionListener nMSPSessionListener, Vector vector) {
        this.b = nMSPSessionListener;
        this.session.setSessionListener(nMSPSessionListener);
        if (this.resourceState == 0) {
            if (this.session.getSessionId() != null) {
                this.resourceState = 2;
            } else {
                this.session.connect(this.inputCodec, this.outputCodec);
                this.resourceState = 1;
            }
            long requestId = getRequestId();
            String str = "<lr><rid>" + requestId + "</rid>";
            switch (this.c) {
                case 1:
                    str = str + "<nr9><reco/></nr9>";
                    break;
                case 2:
                    str = str + "<nr9><tts/></nr9>";
                    break;
                case 3:
                    str = str + "<oper></oper>";
                    break;
                case 4:
                    String str2 = str + "<dict>";
                    if (vector != null) {
                        int i = 0;
                        while (true) {
                            String str3 = str2;
                            if (i < vector.size()) {
                                Parameter parameter = (Parameter) vector.elementAt(i);
                                if (parameter.getType() == Parameter.Type.SIP || parameter.getType() == Parameter.Type.SDP || parameter.getType() == Parameter.Type.APP || parameter.getType() == Parameter.Type.NSS) {
                                    str2 = str3 + "<" + parameter.getType().toString() + " p=\"" + parameter.getName() + "\" v=\"" + Util.escapeXML(new String(parameter.getValue())) + "\"/>";
                                } else {
                                    str2 = str3;
                                }
                                i++;
                            } else {
                                str2 = str3;
                            }
                        }
                    }
                    str = str2 + "</dict>";
                    break;
                case 5:
                    return;
            }
            this.session.postBcpMessage(ProtocolDefines.XMODE_BCP_COMMAND_LOAD_RESOURCE, XMode.NET_CONTEXT_SEND_BCP_LOAD_RESOURCE, (str + "</lr>").getBytes(), null, this.tranId, requestId, nMSPSessionListener, false);
        }
    }

    @Override // com.nuance.nmsp.client.sdk.components.resource.internal.common.NMSPSessionListener
    public void onBcpData(byte b, long j, byte[] bArr) {
    }

    @Override // com.nuance.nmsp.client.sdk.components.resource.internal.common.NMSPSessionListener
    public void onBcpEvent(byte b, short s) {
        if (this.resourceState == 2) {
            this.resourceState = 0;
            Enumeration enumerationKeys = this.requestIds.keys();
            while (enumerationKeys.hasMoreElements()) {
                Long l = (Long) enumerationKeys.nextElement();
                switch (((Byte) this.requestIds.remove(l)).byteValue()) {
                    case 1:
                        this.a.setParameterFailed((short) 407, (short) 14, l.longValue());
                        break;
                    case 2:
                        this.a.getParameterFailed((short) 407, (short) 14, l.longValue());
                        break;
                }
            }
            this.a.resourceUnloaded(s);
        }
    }

    @Override // com.nuance.nmsp.client.sdk.components.resource.internal.common.NMSPSessionListener
    public void onBcpFreeResourceId() {
        this.a.resourceUnloaded((short) 0);
    }

    @Override // com.nuance.nmsp.client.sdk.components.resource.internal.common.NMSPSessionListener
    public void onBcpGenerateAudioComplete(byte b, long j, long j2, short s) {
    }

    @Override // com.nuance.nmsp.client.sdk.components.resource.internal.common.NMSPSessionListener
    public void onBcpGetParamsComplete(byte b, long j, short s, byte[] bArr) {
        int i = 0;
        if (this.requestIds.remove(new Long(j)) == null) {
            this.f.remove(new Long(j));
            return;
        }
        Vector vector = (Vector) this.f.remove(new Long(j));
        if (vector != null) {
            String str = new String(bArr);
            int i2 = str.startsWith(";") ? 1 : 0;
            while (true) {
                int iIndexOf = str.indexOf(";", i2);
                if (iIndexOf == -1) {
                    break;
                }
                String strSubstring = str.substring(i2, iIndexOf);
                if (strSubstring.indexOf(":") == -1) {
                    Parameter parameter = (Parameter) vector.elementAt(i);
                    vector.setElementAt(new Parameter(parameter.getName(), strSubstring.getBytes(), parameter.getType()), i);
                }
                i2 = iIndexOf + 1;
                i++;
            }
            if (i2 < str.length()) {
                String strSubstring2 = str.substring(i2);
                if (strSubstring2.indexOf(":") == -1) {
                    Parameter parameter2 = (Parameter) vector.elementAt(i);
                    vector.setElementAt(new Parameter(parameter2.getName(), strSubstring2.getBytes(), parameter2.getType()), i);
                }
            }
            if (s == 200 || s == 201) {
                this.a.getParameterCompleted(s, vector, j);
            } else {
                this.a.getParameterFailed(s, ResourceListener.COMPLETION_CAUSE_EMPTY, j);
            }
        }
    }

    @Override // com.nuance.nmsp.client.sdk.components.resource.internal.common.NMSPSessionListener
    public void onBcpRecognitionComplete(byte b, long j, short s, byte[] bArr) {
    }

    @Override // com.nuance.nmsp.client.sdk.components.resource.internal.common.NMSPSessionListener
    public void onBcpRecognitionIntermediateResults(byte b, long j, short s, byte[] bArr) {
    }

    @Override // com.nuance.nmsp.client.sdk.components.resource.internal.common.NMSPSessionListener
    public void onBcpResponse(byte b, long j, short s, short s2, short s3) {
        Byte b2;
        if (s == 200 || (b2 = (Byte) this.requestIds.get(new Long(j))) == null) {
            return;
        }
        switch (b2.byteValue()) {
            case 1:
                this.requestIds.remove(new Long(j));
                this.a.setParameterFailed(s, s3, j);
                break;
            case 2:
                this.requestIds.remove(new Long(j));
                this.a.getParameterFailed(s, s3, j);
                break;
        }
    }

    @Override // com.nuance.nmsp.client.sdk.components.resource.internal.common.NMSPSessionListener
    public void onBcpSetParamsComplete(byte b, long j, short s, byte[] bArr) {
        String strSubstring;
        int iIndexOf;
        if (this.requestIds.remove(new Long(j)) == null) {
            return;
        }
        Vector vector = new Vector();
        if (bArr != null) {
            String str = new String(bArr);
            int i = str.startsWith(";") ? 1 : 0;
            while (true) {
                int iIndexOf2 = str.indexOf(";", i);
                if (iIndexOf2 == -1) {
                    break;
                }
                String strSubstring2 = str.substring(i, iIndexOf2);
                int iIndexOf3 = strSubstring2.indexOf(".");
                if (iIndexOf3 != -1) {
                    vector.addElement(new Parameter(strSubstring2.substring(iIndexOf3 + 1), a(strSubstring2.substring(0, iIndexOf3))));
                }
                i = iIndexOf2 + 1;
            }
            if (i < str.length() && (iIndexOf = (strSubstring = str.substring(i)).indexOf(".")) != -1) {
                vector.addElement(new Parameter(strSubstring.substring(iIndexOf + 1), a(strSubstring.substring(0, iIndexOf))));
            }
        }
        if (s == 200 || s == 201) {
            this.a.setParameterCompleted(s, vector, j);
        } else {
            this.a.setParameterFailed(s, ResourceListener.COMPLETION_CAUSE_EMPTY, j);
        }
    }

    @Override // com.nuance.nmsp.client.sdk.components.resource.internal.common.NMSPSessionListener
    public void onMsgNotSent(byte b, String str, Object obj) {
    }

    @Override // com.nuance.nmsp.client.sdk.components.resource.internal.common.NMSPSessionListener
    public void onMsgSent(byte b, String str, Object obj) {
    }

    @Override // com.nuance.nmsp.client.sdk.components.resource.internal.common.NMSPSessionListener
    public void onSessionConnected(byte[] bArr) {
        synchronized (this.syncObject) {
            this.resourceState = 2;
        }
    }

    @Override // com.nuance.nmsp.client.sdk.components.resource.internal.common.NMSPSessionListener
    public void onSessionDisconnected(short s) {
        short s2;
        switch (s) {
            case 1:
                s2 = 0;
                break;
            case 2:
            default:
                s2 = 1;
                break;
            case 3:
                s2 = 3;
                break;
            case 4:
                s2 = 1;
                break;
            case 5:
                s2 = 1;
                break;
            case 6:
                s2 = 6;
                break;
            case 7:
                s2 = 1;
                break;
        }
        Enumeration enumerationKeys = this.requestIds.keys();
        while (enumerationKeys.hasMoreElements()) {
            Long l = (Long) enumerationKeys.nextElement();
            switch (((Byte) this.requestIds.remove(l)).byteValue()) {
                case 1:
                    this.a.setParameterFailed((short) 407, (short) 14, l.longValue());
                    break;
                case 2:
                    this.a.getParameterFailed((short) 407, (short) 14, l.longValue());
                    break;
            }
        }
        synchronized (this.syncObject) {
            if (this.resourceState == 2) {
                this.a.resourceUnloaded(s2);
            }
            this.resourceState = 0;
        }
    }

    @Override // com.nuance.nmsp.client.sdk.components.resource.internal.common.NMSPSessionListener
    public void onVapSending() {
    }

    @Override // com.nuance.nmsp.client.sdk.components.resource.common.Resource
    public long setParams(Vector vector) throws ResourceException {
        long requestId;
        int i = 0;
        if (vector == null) {
            throw new NullPointerException("parameters can not be null!");
        }
        while (true) {
            int i2 = i;
            if (i2 >= vector.size()) {
                synchronized (this.syncObject) {
                    requestId = getRequestId();
                    this.d.send(new MessageSystem.MessageData((byte) 1, new Object[]{vector, new Long(requestId)}), this, Thread.currentThread(), this.d.getVRAddr()[0]);
                }
                return requestId;
            }
            Parameter parameter = (Parameter) vector.elementAt(i2);
            if (parameter.getType() == Parameter.Type.SDK) {
                throw new IllegalArgumentException("Parameter type: " + parameter.getType() + " not allowed. ");
            }
            i = i2 + 1;
        }
    }
}
