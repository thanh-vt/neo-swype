package com.nuance.nmsp.client.sdk.components.resource.internal.nmas;

import android.os.Build;
import com.nuance.nmsp.client.sdk.common.oem.api.MessageSystem;
import com.nuance.nmsp.client.sdk.components.general.NMSPAudioSink;
import com.nuance.nmsp.client.sdk.components.resource.common.ResourceException;
import com.nuance.nmsp.client.sdk.components.resource.internal.common.ManagerImpl;
import com.nuance.nmsp.client.sdk.components.resource.internal.common.ResourceImpl;
import com.nuance.nmsp.client.sdk.components.resource.nmas.AudioParam;
import com.nuance.nmsp.client.sdk.components.resource.nmas.Command;
import com.nuance.nmsp.client.sdk.components.resource.nmas.Dictionary;
import com.nuance.nmsp.client.sdk.components.resource.nmas.NMASResource;
import com.nuance.nmsp.client.sdk.components.resource.nmas.NMASResourceListener;
import com.nuance.nmsp.client.sdk.components.resource.nmas.PDXCommandListener;
import com.nuance.nmsp.client.sdk.components.resource.nmas.Parameter;
import com.nuance.nmsp.client.sdk.components.resource.nmas.Sequence;
import com.swype.android.connect.ConnectManager;
import java.util.Vector;

/* JADX INFO: loaded from: classes.dex */
public class NMASResourceImpl extends ResourceImpl implements NMASResource {
    public static final byte BCP_BEGIN = 4;
    public static final byte BCP_DATA = 5;
    private static String d = Build.VERSION.RELEASE;
    private MessageSystem a;
    private NMASResourceListener b;
    private PDXTransactionImpl c;

    public NMASResourceImpl(ManagerImpl managerImpl, NMASResourceListener nMASResourceListener, Vector vector, String str) {
        super(managerImpl, str, nMASResourceListener, vector, (byte) 5);
        this.b = nMASResourceListener;
        this.a = managerImpl.getMsgSys();
        this.session = managerImpl.getSession();
        this.session.setResource(this);
        this.c = null;
        this.a.send(new MessageSystem.MessageData((byte) 0, null), this, Thread.currentThread(), this.a.getVRAddr()[0]);
    }

    private void a() {
        super.loadResource(this, null);
    }

    private void a(byte b) {
        Vector vector;
        if (b != this.c.tranId || (vector = (Vector) ((ManagerImpl) getManager()).getResourceLogs()) == null || vector.size() <= 0) {
            return;
        }
        int i = 0;
        while (i < vector.size()) {
            PDXTransactionImpl.TransactionLogEntry transactionLogEntry = (PDXTransactionImpl.TransactionLogEntry) vector.elementAt(i);
            if (transactionLogEntry.isSent()) {
                vector.removeElement(transactionLogEntry);
            } else {
                i++;
            }
        }
    }

    @Override // com.nuance.nmsp.client.sdk.components.resource.nmas.NMASResource
    public Command createCommand(PDXCommandListener pDXCommandListener, String str, String str2, String str3, String str4, String str5, Dictionary dictionary, long j) throws ResourceException {
        PDXTransactionImpl pDXTransactionImpl;
        String str6 = ConnectManager.EMPTY;
        if (pDXCommandListener == null) {
            str6 = ConnectManager.EMPTY + "commandListener is invalid; ";
        }
        if (str == null || str.equals(ConnectManager.EMPTY)) {
            str6 = str6 + "cmd should be non-null; ";
        }
        if (str2 == null || str2.equals(ConnectManager.EMPTY)) {
            str6 = str6 + "scriptVersion should be non-null; ";
        }
        if (str3 == null || str3.equals(ConnectManager.EMPTY)) {
            str6 = str6 + "dictationLanguage should be non-null; ";
        }
        if (str5 == null || str5.equals(ConnectManager.EMPTY)) {
            str6 = str6 + "phoneModel should be non-null; ";
        }
        if (j <= 0) {
            str6 = str6 + "commandTimeout is invalid; ";
        }
        if (!str6.equals(ConnectManager.EMPTY)) {
            throw new IllegalArgumentException(str6);
        }
        synchronized (this.syncObject) {
            if (this.c != null) {
                this.c.transactionOver();
            }
            this.session.setDefaultReqId(0L);
            if (this.resourceState == 0) {
                this.a.send(new MessageSystem.MessageData((byte) 0, null), this, Thread.currentThread(), this.a.getVRAddr()[0]);
            }
            this.c = new PDXTransactionImpl(this.a, pDXCommandListener, str, ((ManagerImpl) this.manager).applicationId, this.session, ((ManagerImpl) this.manager).getUid(), "1", d, str2, "enus", "ne", ((ManagerImpl) this.manager).getInputCodec(), str3, (short) 1, (short) 1, str4, str5, ((ManagerImpl) this.manager).getUid(), ConnectManager.EMPTY, j, dictionary, this, this.b, this.tranId);
            this.tranId = this.session.getTransactionId();
            pDXTransactionImpl = this.c;
        }
        return pDXTransactionImpl;
    }

    @Override // com.nuance.nmsp.client.sdk.components.resource.nmas.NMASResource
    public AudioParam createPDXAudioParam(String str) {
        if (str == null) {
            throw new NullPointerException("name can not be null");
        }
        return new PDXAudioParam(str, this.session, this.a);
    }

    @Override // com.nuance.nmsp.client.sdk.components.resource.nmas.NMASResource
    public Parameter createPDXChoiceParam(String str, String str2) {
        if (str == null) {
            throw new NullPointerException("name can not be null");
        }
        if (str2 == null) {
            throw new NullPointerException("choicename can not be null");
        }
        return new PDXChoiceParam(str, str2);
    }

    @Override // com.nuance.nmsp.client.sdk.components.resource.nmas.NMASResource
    public Parameter createPDXDataParam(String str, byte[] bArr) {
        if (str == null) {
            throw new NullPointerException("name can not be null");
        }
        if (bArr == null) {
            throw new NullPointerException("data can not be null");
        }
        return new PDXDataParam(str, bArr);
    }

    @Override // com.nuance.nmsp.client.sdk.components.resource.nmas.NMASResource
    public Parameter createPDXDictParam(String str, Dictionary dictionary) {
        if (str == null) {
            throw new NullPointerException("name can not be null");
        }
        if (dictionary == null) {
            throw new NullPointerException("dict can not be null");
        }
        return new PDXDictParam(str, (PDXDictionary) dictionary);
    }

    @Override // com.nuance.nmsp.client.sdk.components.resource.nmas.NMASResource
    public Dictionary createPDXDictionary() {
        return new PDXDictionary();
    }

    @Override // com.nuance.nmsp.client.sdk.components.resource.nmas.NMASResource
    public Parameter createPDXSeqChunkParam(String str, Dictionary dictionary) {
        if (str == null) {
            throw new NullPointerException("name can not be null");
        }
        if (dictionary == null) {
            throw new NullPointerException("dict can not be null");
        }
        return new PDXSeqParam(str, (PDXDictionary) dictionary, (byte) 2);
    }

    @Override // com.nuance.nmsp.client.sdk.components.resource.nmas.NMASResource
    public Parameter createPDXSeqEndParam(String str, Dictionary dictionary) {
        if (str == null) {
            throw new NullPointerException("name can not be null");
        }
        if (dictionary == null) {
            throw new NullPointerException("dict can not be null");
        }
        return new PDXSeqParam(str, (PDXDictionary) dictionary, (byte) 3);
    }

    @Override // com.nuance.nmsp.client.sdk.components.resource.nmas.NMASResource
    public Parameter createPDXSeqStartParam(String str, Dictionary dictionary) {
        if (str == null) {
            throw new NullPointerException("name can not be null");
        }
        if (dictionary == null) {
            throw new NullPointerException("dict can not be null");
        }
        return new PDXSeqParam(str, (PDXDictionary) dictionary, (byte) 1);
    }

    @Override // com.nuance.nmsp.client.sdk.components.resource.nmas.NMASResource
    public Sequence createPDXSequence() {
        return new PDXSequence();
    }

    @Override // com.nuance.nmsp.client.sdk.components.resource.nmas.NMASResource
    public Parameter createPDXTTSParam(String str, Dictionary dictionary, NMSPAudioSink nMSPAudioSink) {
        if (str == null) {
            throw new NullPointerException("name can not be null");
        }
        if (dictionary == null) {
            throw new NullPointerException("tts_dict can not be null");
        }
        if (nMSPAudioSink == null) {
            throw new NullPointerException("audioSink can not be null");
        }
        return new PDXTTSParam(str, this.session, (PDXDictionary) dictionary, nMSPAudioSink);
    }

    @Override // com.nuance.nmsp.client.sdk.components.resource.nmas.NMASResource
    public Parameter createPDXTextParam(String str, String str2) {
        if (str == null) {
            throw new NullPointerException("name can not be null");
        }
        if (str2 == null) {
            throw new NullPointerException("text can not be null");
        }
        return new PDXTextParam(str, str2);
    }

    @Override // com.nuance.nmsp.client.sdk.components.resource.internal.common.ResourceImpl, com.nuance.nmsp.client.sdk.components.resource.common.Resource
    public void freeResource(int i) throws ResourceException {
        if (this.c != null) {
            this.c.transactionOver();
        }
        synchronized (this.syncObject) {
            if (this.resourceState != 2) {
                throw new ResourceException("the resource was unloaded. ");
            }
            this.resourceState = 0;
            this.a.send(new MessageSystem.MessageData((byte) 3, new Integer(i)), this, Thread.currentThread(), this.a.getVRAddr()[0]);
        }
    }

    @Override // com.nuance.nmsp.client.sdk.components.resource.internal.common.ResourceImpl
    public long getRequestId() {
        return super.getRequestId();
    }

    @Override // com.nuance.nmsp.client.sdk.components.resource.internal.common.ResourceImpl, com.nuance.nmsp.client.sdk.common.oem.api.MessageSystem.MessageHandler
    public void handleMessage(Object obj, Object obj2) {
        switch (((MessageSystem.MessageData) obj).command) {
            case 0:
                a();
                break;
            case 1:
            case 2:
            default:
                super.handleMessage(obj, obj2);
                break;
            case 3:
                this.session.removeSessionListener(this);
                this.b.resourceUnloaded((short) 0);
                break;
        }
    }

    @Override // com.nuance.nmsp.client.sdk.components.resource.internal.common.ResourceImpl, com.nuance.nmsp.client.sdk.components.resource.internal.common.NMSPSessionListener
    public void onBcpData(byte b, long j, byte[] bArr) {
        PDXMessage pDXMessageCreateMessage = PDXMessageFactory.createMessage(bArr);
        switch (pDXMessageCreateMessage.getCommandCode()) {
            case 29185:
                a(b);
                if (this.c != null) {
                    this.c.onQueryResults((PDXQueryResult) pDXMessageCreateMessage, b);
                }
                break;
            case 29186:
                if (this.c != null) {
                    this.c.onQueryError((PDXQueryError) pDXMessageCreateMessage, b);
                }
                break;
            case 29189:
                a(b);
                if (this.c != null) {
                    this.c.onQueryRetry((PDXQueryRetry) pDXMessageCreateMessage, b);
                }
                break;
        }
    }

    @Override // com.nuance.nmsp.client.sdk.components.resource.internal.common.ResourceImpl, com.nuance.nmsp.client.sdk.components.resource.internal.common.NMSPSessionListener
    public void onBcpEvent(byte b, short s) {
        if (b != this.tranId) {
            return;
        }
        super.onBcpEvent(b, s);
    }

    @Override // com.nuance.nmsp.client.sdk.components.resource.internal.common.ResourceImpl, com.nuance.nmsp.client.sdk.components.resource.internal.common.NMSPSessionListener
    public void onMsgNotSent(byte b, String str, Object obj) {
    }

    @Override // com.nuance.nmsp.client.sdk.components.resource.internal.common.ResourceImpl, com.nuance.nmsp.client.sdk.components.resource.internal.common.NMSPSessionListener
    public void onMsgSent(byte b, String str, Object obj) {
    }

    @Override // com.nuance.nmsp.client.sdk.components.resource.internal.common.ResourceImpl, com.nuance.nmsp.client.sdk.components.resource.internal.common.NMSPSessionListener
    public void onSessionConnected(byte[] bArr) {
        super.onSessionConnected(bArr);
        if (this.c != null) {
            this.c.onSessionConnected(bArr);
        }
    }

    @Override // com.nuance.nmsp.client.sdk.components.resource.internal.common.ResourceImpl, com.nuance.nmsp.client.sdk.components.resource.internal.common.NMSPSessionListener
    public void onSessionDisconnected(short s) {
        if (this.c != null) {
            this.c.onSessionDisconnected(s);
        }
        super.onSessionDisconnected(s);
    }

    @Override // com.nuance.nmsp.client.sdk.components.resource.internal.common.ResourceImpl, com.nuance.nmsp.client.sdk.components.resource.internal.common.NMSPSessionListener
    public void onVapSending() {
        this.c.resetCommandTimeoutTask();
    }
}
