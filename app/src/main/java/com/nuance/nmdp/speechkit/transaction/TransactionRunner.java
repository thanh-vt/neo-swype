package com.nuance.nmdp.speechkit.transaction;

import com.nuance.nmdp.speechkit.TextContext;
import com.nuance.nmdp.speechkit.transaction.connect.ConnectTransaction;
import com.nuance.nmdp.speechkit.transaction.ping.PingTransaction;
import com.nuance.nmdp.speechkit.transaction.recognize.IRecognizeTransaction;
import com.nuance.nmdp.speechkit.transaction.recognize.IRecognizeTransactionListener;
import com.nuance.nmdp.speechkit.transaction.recognize.ISignalEnergyListener;
import com.nuance.nmdp.speechkit.transaction.recognize.RecognizeTransaction;
import com.nuance.nmdp.speechkit.transaction.vocalize.IVocalizeTransaction;
import com.nuance.nmdp.speechkit.transaction.vocalize.IVocalizeTransactionListener;
import com.nuance.nmdp.speechkit.transaction.vocalize.VocalizeTransaction;
import com.nuance.nmdp.speechkit.util.List;
import com.nuance.nmdp.speechkit.util.Logger;
import com.nuance.nmdp.speechkit.util.audio.IPrompt;
import com.nuance.nmsp.client.sdk.common.defines.NMSPDefines;
import com.nuance.nmsp.client.sdk.components.general.Parameter;
import com.nuance.nmsp.client.sdk.components.resource.common.Manager;
import com.nuance.nmsp.client.sdk.components.resource.common.ManagerFactory;
import com.nuance.nmsp.client.sdk.components.resource.common.ManagerListener;
import com.nuance.nmsp.client.sdk.components.resource.common.Resource;
import com.nuance.nmsp.client.util.dictationresult.DictationResult;

/* JADX INFO: loaded from: classes.dex */
public class TransactionRunner {
    private TransactionConfig _config;
    private boolean _isValid;
    private NMSPDefines.Codec _playerCodec;
    private NMSPDefines.Codec _recorderCodec;
    private ITransaction _currentTransaction = null;
    private final ManagerListener _managerListener = createManagerListener();
    private String _sessionId = null;
    private boolean _isConnected = false;
    private final Object _sessionIdSync = new Object();
    private Manager _nmspManager = createManager();

    public TransactionRunner(TransactionConfig config) {
        this._config = config;
        this._isValid = true;
        this._playerCodec = this._config.playerCodec();
        this._recorderCodec = this._config.recorderCodec();
        if (this._nmspManager == null) {
            this._isValid = false;
            this._config = null;
        }
    }

    private Manager createManager() {
        try {
            short port = (short) this._config.port();
            String host = this._config.host();
            String apn = this._config.apn();
            boolean ssl = this._config.ssl();
            List params = null;
            if (apn != null) {
                if (0 == 0) {
                    params = new List();
                }
                params.add(new Parameter(NMSPDefines.SocketConnectionSetting, apn.getBytes(), Parameter.Type.SDK));
            }
            if (ssl) {
                if (params == null) {
                    params = new List();
                }
                params.add(new Parameter(NMSPDefines.NMSP_DEFINES_SSL_SOCKET, "TRUE".getBytes(), Parameter.Type.SDK));
                params.add(new Parameter(NMSPDefines.NMSP_DEFINES_SSL_SELFSIGNED_CERT, "TRUE".getBytes(), Parameter.Type.SDK));
            }
            return ManagerFactory.createManager(host, port, this._config.applicationId(), this._config.applicationKey(), this._config.uid(), this._recorderCodec, this._playerCodec, params == null ? null : params.toVector(), this._managerListener);
        } catch (Throwable tr) {
            Logger.error(this, "Unable to create NMSP manager", tr);
            return null;
        }
    }

    private void checkManager() {
        NMSPDefines.Codec playerCodec = this._config.playerCodec();
        NMSPDefines.Codec recorderCodec = this._config.recorderCodec();
        if (this._playerCodec != playerCodec || this._recorderCodec != recorderCodec) {
            Logger.warn(this, "Supported codecs changed, restarting NMSP manager");
            this._currentTransaction = null;
            this._playerCodec = playerCodec;
            this._recorderCodec = recorderCodec;
            this._nmspManager.shutdown();
            this._nmspManager = createManager();
            if (this._nmspManager == null) {
                this._config = null;
                this._isValid = false;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void restartManager() {
        Logger.warn(this, "Restarting NMSP manager");
        this._playerCodec = this._config.playerCodec();
        this._recorderCodec = this._config.recorderCodec();
        this._currentTransaction = null;
        this._nmspManager.shutdown();
        this._nmspManager = createManager();
        if (this._nmspManager == null) {
            this._config = null;
            this._isValid = false;
        }
    }

    public void dispose() {
        this._isValid = false;
        if (this._currentTransaction != null) {
            this._currentTransaction.cancel();
            this._currentTransaction = null;
        }
        if (this._nmspManager != null) {
            this._nmspManager.shutdown();
            this._nmspManager = null;
        }
        this._config = null;
    }

    public boolean isValid() {
        return this._isValid;
    }

    public IRecognizeTransaction createRecognizeTransaction(String type, boolean detectShort, boolean detectLong, String language, TextContext textContext, IPrompt startPrompt, IPrompt stopPrompt, IPrompt resultPrompt, IPrompt errorPrompt, ISignalEnergyListener energyListener, final IRecognizeTransactionListener listener) {
        if (!this._isValid) {
            return null;
        }
        if (this._currentTransaction != null) {
            this._currentTransaction.cancel();
        }
        checkManager();
        RecognizeTransaction t = new RecognizeTransaction(this._nmspManager, this._config, type, detectShort, detectLong, language, textContext, startPrompt, stopPrompt, resultPrompt, errorPrompt, energyListener, new IRecognizeTransactionListener() { // from class: com.nuance.nmdp.speechkit.transaction.TransactionRunner.1
            @Override // com.nuance.nmdp.speechkit.transaction.ITransactionListener
            public void transactionDone(ITransaction t2) {
                TransactionRunner.this.transactionDone(t2);
                listener.transactionDone(t2);
            }

            @Override // com.nuance.nmdp.speechkit.transaction.ITransactionListener
            public void error(ITransaction t2, int errorCode, String errorText, String suggestion) {
                listener.error(t2, errorCode, errorText, suggestion);
                if (errorCode == 1) {
                    TransactionRunner.this.restartManager();
                }
            }

            @Override // com.nuance.nmdp.speechkit.transaction.recognize.IRecognizeTransactionListener
            public void recordingStarted(ITransaction t2) {
                listener.recordingStarted(t2);
            }

            @Override // com.nuance.nmdp.speechkit.transaction.recognize.IRecognizeTransactionListener
            public void recordingStopped(ITransaction t2) {
                listener.recordingStopped(t2);
            }

            @Override // com.nuance.nmdp.speechkit.transaction.recognize.IRecognizeTransactionListener
            public void result(ITransaction t2, DictationResult binResult) {
                listener.result(t2, binResult);
            }
        });
        this._currentTransaction = t;
        return t;
    }

    public IVocalizeTransaction createVocalizeTransaction(String text, String voice, String language, boolean markup, final IVocalizeTransactionListener listener) {
        if (!this._isValid) {
            return null;
        }
        if (this._currentTransaction != null) {
            this._currentTransaction.cancel();
        }
        checkManager();
        IVocalizeTransaction t = new VocalizeTransaction(this._nmspManager, this._config, text, voice, language, markup, this._playerCodec, new IVocalizeTransactionListener() { // from class: com.nuance.nmdp.speechkit.transaction.TransactionRunner.2
            @Override // com.nuance.nmdp.speechkit.transaction.ITransactionListener
            public void error(ITransaction t2, int errorCode, String errorText, String suggestion) {
                listener.error(t2, errorCode, errorText, suggestion);
                if (errorCode == 1) {
                    TransactionRunner.this.restartManager();
                }
            }

            @Override // com.nuance.nmdp.speechkit.transaction.ITransactionListener
            public void transactionDone(ITransaction t2) {
                TransactionRunner.this.transactionDone(t2);
                listener.transactionDone(t2);
            }

            @Override // com.nuance.nmdp.speechkit.transaction.vocalize.IVocalizeTransactionListener
            public void audioStarted(ITransaction t2) {
                listener.audioStarted(t2);
            }
        });
        this._currentTransaction = t;
        return t;
    }

    public ITransaction createConnectTransaction(final ITransactionListener listener, boolean ping) {
        if (this._isValid && this._currentTransaction == null) {
            checkManager();
            ITransactionListener l = new ITransactionListener() { // from class: com.nuance.nmdp.speechkit.transaction.TransactionRunner.3
                @Override // com.nuance.nmdp.speechkit.transaction.ITransactionListener
                public void error(ITransaction t, int errorCode, String errorText, String suggestion) {
                    listener.error(t, errorCode, errorText, suggestion);
                    if (errorCode == 1) {
                        TransactionRunner.this.restartManager();
                    }
                }

                @Override // com.nuance.nmdp.speechkit.transaction.ITransactionListener
                public void transactionDone(ITransaction t) {
                    TransactionRunner.this.transactionDone(t);
                    listener.transactionDone(t);
                }
            };
            ITransaction t = ping ? new PingTransaction(this._nmspManager, this._config, l) : new ConnectTransaction(this._nmspManager, this._config, l);
            this._currentTransaction = t;
            return t;
        }
        return null;
    }

    public String getSessionId() {
        String str;
        synchronized (this._sessionIdSync) {
            str = this._sessionId;
        }
        return str;
    }

    public boolean isConnected() {
        boolean z;
        synchronized (this._sessionIdSync) {
            z = this._isConnected;
        }
        return z;
    }

    public void cancelCurrent() {
        if (this._currentTransaction != null) {
            this._currentTransaction.cancel();
            this._currentTransaction = null;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void transactionDone(ITransaction t) {
        if (t == this._currentTransaction) {
            this._currentTransaction = null;
        }
    }

    private ManagerListener createManagerListener() {
        return new ManagerListener() { // from class: com.nuance.nmdp.speechkit.transaction.TransactionRunner.4
            @Override // com.nuance.nmsp.client.sdk.components.resource.common.ManagerListener
            public void connected(String sessionId, Resource resource) {
                synchronized (TransactionRunner.this._sessionIdSync) {
                    Logger.info(TransactionRunner.this, "Connected with session ID " + sessionId);
                    TransactionRunner.this._sessionId = sessionId;
                    TransactionRunner.this._isConnected = true;
                }
            }

            @Override // com.nuance.nmsp.client.sdk.components.resource.common.ManagerListener
            public void connectionFailed(Resource resource) {
                Logger.warn(TransactionRunner.this, "Connection failed");
                TransactionRunner.this._isConnected = false;
            }

            @Override // com.nuance.nmsp.client.sdk.components.resource.common.ManagerListener
            public void disconnected(Resource resource) {
                Logger.info(TransactionRunner.this, "Disconnected");
                TransactionRunner.this._isConnected = false;
            }
        };
    }
}
