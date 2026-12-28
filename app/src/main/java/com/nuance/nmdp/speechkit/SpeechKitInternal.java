package com.nuance.nmdp.speechkit;

import com.nuance.nmdp.speechkit.transaction.ITransaction;
import com.nuance.nmdp.speechkit.transaction.ITransactionListener;
import com.nuance.nmdp.speechkit.transaction.TransactionConfig;
import com.nuance.nmdp.speechkit.transaction.TransactionRunner;
import com.nuance.nmdp.speechkit.util.JobRunner;
import com.nuance.nmdp.speechkit.util.List;
import com.nuance.nmdp.speechkit.util.Logger;
import com.swype.android.connect.manager.LanguageManager;

/* JADX INFO: loaded from: classes.dex */
final class SpeechKitInternal {
    private static SpeechKitInternal _instance = null;
    private static Object _sync = new Object();
    private final String _host;
    private final String _id;
    private final int _port;
    protected boolean _isValid = true;
    private TransactionRunner _transactionRunner = null;
    private final List _prompts = new List();
    private Object _speechKitWrapper = null;
    private Prompt _defaultStartPrompt = null;
    private Prompt _defaultEndPrompt = null;
    private Prompt _defaultResultPrompt = null;
    private Prompt _defaultErrorPrompt = null;

    public static SpeechKitInternal initialize(Object appContext, String id, String host, int port, boolean useSsl, byte[] applicationKey) {
        checkArgForNull(appContext, "appContext");
        checkArgForNull(id, "id");
        checkStringArgForNullOrEmpty(host, "host");
        checkArgForNull(applicationKey, "applicationKey");
        if (port < 0 || port > 65535) {
            throwException(new IllegalArgumentException("port must be between 0 and 65535"));
        }
        synchronized (_sync) {
            Logger.info(null, "Initializing SpeechKit");
            if (_instance == null) {
                JobRunner.initialize();
            }
            if (_instance != null && !_instance.isCurrent(id, host, port)) {
                Logger.info(null, "Releasing old SpeechKit before creating new instance");
                _instance.dispose();
                _instance = null;
            }
            if (_instance == null) {
                Logger.info(null, "Creating fresh SpeechKit instance");
                _instance = new SpeechKitInternal(appContext, id, host, port, useSsl, applicationKey);
            }
        }
        return _instance;
    }

    private SpeechKitInternal(Object appContext, String id, String host, int port, boolean useSsl, byte[] appKey) {
        this._id = id;
        this._host = host;
        this._port = port;
        final TransactionConfig config = new TransactionConfig(appContext, this._host, this._port, useSsl, this._id, appKey);
        JobRunner.addJob(new Runnable() { // from class: com.nuance.nmdp.speechkit.SpeechKitInternal.1
            @Override // java.lang.Runnable
            public void run() {
                SpeechKitInternal.this._transactionRunner = new TransactionRunner(config);
            }
        });
    }

    boolean isValid() {
        return this._isValid;
    }

    static Object getSync() {
        return _sync;
    }

    TransactionRunner getRunner() {
        return this._transactionRunner;
    }

    void setWrapper(Object speechKitWrapper) {
        this._speechKitWrapper = speechKitWrapper;
    }

    Object getWrapper() {
        return this._speechKitWrapper;
    }

    void deletePrompt(Prompt p) {
        if (this._prompts.contains(p)) {
            this._prompts.remove(p);
        }
        p.getPrompt().dispose();
        if (p == this._defaultStartPrompt) {
            this._defaultStartPrompt = null;
        }
        if (p == this._defaultEndPrompt) {
            this._defaultEndPrompt = null;
        }
        if (p == this._defaultResultPrompt) {
            this._defaultResultPrompt = null;
        }
        if (p == this._defaultErrorPrompt) {
            this._defaultErrorPrompt = null;
        }
    }

    static final void checkArgForNull(Object arg, String argName) {
        if (arg == null) {
            throwException(new IllegalArgumentException(String.valueOf(argName) + " must not be null"));
        }
    }

    static final void checkStringArgForNullOrEmpty(String arg, String argName) {
        if (arg == null || arg.length() == 0) {
            throwException(new IllegalArgumentException(String.valueOf(argName) + " must not be null or empty"));
        }
    }

    void checkForInvalid() {
        synchronized (_sync) {
            if (!this._isValid) {
                throwInvalidException();
            }
        }
    }

    static final void throwInvalidException() {
        throwException(new IllegalStateException("SpeechKit instance is released"));
    }

    static final void throwException(RuntimeException ex) {
        Logger.error(null, ex.getMessage());
        throw ex;
    }

    private boolean isCurrent(String id, String host, int port) {
        return this._id.equals(id) && this._host.equals(host) && this._port == port;
    }

    private void dispose() {
        this._isValid = false;
        JobRunner.addJob(new Runnable() { // from class: com.nuance.nmdp.speechkit.SpeechKitInternal.2
            @Override // java.lang.Runnable
            public void run() {
                SpeechKitInternal.this._transactionRunner.dispose();
                int promptCount = SpeechKitInternal.this._prompts.size();
                for (int i = 0; i < promptCount; i++) {
                    Prompt p = (Prompt) SpeechKitInternal.this._prompts.removeAt(0);
                    p.getPrompt().dispose();
                }
            }
        });
    }

    public void release() {
        synchronized (_sync) {
            if (this == _instance) {
                Logger.info(this, "Releasing SpeechKit instance");
                dispose();
                _instance = null;
                JobRunner.addJob(new Runnable() { // from class: com.nuance.nmdp.speechkit.SpeechKitInternal.3
                    @Override // java.lang.Runnable
                    public void run() {
                        JobRunner.shutdown();
                    }
                });
            } else {
                Logger.warn(this, "SpeechKit instance already released");
            }
        }
    }

    public void connect() {
        synchronized (_sync) {
            if (!this._isValid) {
                throwInvalidException();
            }
            JobRunner.addJob(new Runnable() { // from class: com.nuance.nmdp.speechkit.SpeechKitInternal.4
                @Override // java.lang.Runnable
                public void run() {
                    ITransaction t = SpeechKitInternal.this._transactionRunner.createConnectTransaction(new ITransactionListener() { // from class: com.nuance.nmdp.speechkit.SpeechKitInternal.4.1
                        @Override // com.nuance.nmdp.speechkit.transaction.ITransactionListener
                        public void error(ITransaction t2, int errorCode, String errorText, String suggestion) {
                        }

                        @Override // com.nuance.nmdp.speechkit.transaction.ITransactionListener
                        public void transactionDone(ITransaction t2) {
                        }
                    }, true);
                    if (t != null) {
                        t.start();
                    }
                }
            });
        }
    }

    public Recognizer createRecognizer(String type, int detection, String language, TextContext textContext, Recognizer.Listener listener, Object callbackHandler) {
        RecognizerProxy recognizer;
        checkArgForNull(type, "type");
        checkArgForNull(language, LanguageManager.COMMAND_FAMILY);
        checkArgForNull(listener, "listener");
        synchronized (_sync) {
            if (!this._isValid) {
                throwInvalidException();
            }
            recognizer = new RecognizerProxy(this, type, detection, language, textContext, listener, callbackHandler);
            if (this._defaultStartPrompt != null) {
                recognizer.setPrompt(0, this._defaultStartPrompt);
            }
            if (this._defaultEndPrompt != null) {
                recognizer.setPrompt(1, this._defaultEndPrompt);
            }
            if (this._defaultResultPrompt != null) {
                recognizer.setPrompt(2, this._defaultResultPrompt);
            }
            if (this._defaultErrorPrompt != null) {
                recognizer.setPrompt(3, this._defaultErrorPrompt);
            }
        }
        return recognizer;
    }

    public Vocalizer createVocalizerWithLanguage(String language, Vocalizer.Listener listener, Object callbackHandler) {
        VocalizerProxy vocalizerProxy;
        checkArgForNull(language, LanguageManager.COMMAND_FAMILY);
        checkArgForNull(listener, "listener");
        synchronized (_sync) {
            if (!this._isValid) {
                throwInvalidException();
            }
            vocalizerProxy = new VocalizerProxy(this, null, language, listener, callbackHandler);
        }
        return vocalizerProxy;
    }

    public Vocalizer createVocalizerWithVoice(String voice, Vocalizer.Listener listener, Object callbackHandler) {
        VocalizerProxy vocalizerProxy;
        checkArgForNull(voice, "voice");
        checkArgForNull(listener, "listener");
        synchronized (_sync) {
            if (!this._isValid) {
                throwInvalidException();
            }
            vocalizerProxy = new VocalizerProxy(this, voice, null, listener, callbackHandler);
        }
        return vocalizerProxy;
    }

    public String getSessionId() {
        synchronized (_sync) {
            if (this._transactionRunner == null) {
                return null;
            }
            return this._transactionRunner.getSessionId();
        }
    }

    public boolean isConnected() {
        if (this._transactionRunner != null) {
            return this._transactionRunner.isConnected();
        }
        return false;
    }

    public void definePrompt(Prompt prompt) {
        synchronized (_sync) {
            this._prompts.add(prompt);
        }
    }

    public void setDefaultRecognizerPrompts(final Prompt recordingStart, final Prompt recordingStop, final Prompt result, final Prompt error) {
        synchronized (_sync) {
            if (!this._isValid) {
                throwInvalidException();
            }
        }
        JobRunner.addJob(new Runnable() { // from class: com.nuance.nmdp.speechkit.SpeechKitInternal.5
            @Override // java.lang.Runnable
            public void run() {
                SpeechKitInternal.this._defaultStartPrompt = null;
                SpeechKitInternal.this._defaultEndPrompt = null;
                SpeechKitInternal.this._defaultResultPrompt = null;
                SpeechKitInternal.this._defaultErrorPrompt = null;
                if (recordingStart != null) {
                    if (!recordingStart.getPrompt().isDisposed()) {
                        SpeechKitInternal.this._defaultStartPrompt = recordingStart;
                    } else {
                        Logger.warn(this, "Recording start prompt is invalid");
                    }
                }
                if (recordingStop != null) {
                    if (!recordingStop.getPrompt().isDisposed()) {
                        SpeechKitInternal.this._defaultEndPrompt = recordingStop;
                    } else {
                        Logger.warn(this, "Recording stop prompt is invalid");
                    }
                }
                if (result != null) {
                    if (!result.getPrompt().isDisposed()) {
                        SpeechKitInternal.this._defaultResultPrompt = result;
                    } else {
                        Logger.warn(this, "Result prompt is invalid");
                    }
                }
                if (error != null) {
                    if (!error.getPrompt().isDisposed()) {
                        SpeechKitInternal.this._defaultErrorPrompt = error;
                    } else {
                        Logger.warn(this, "Error prompt is invalid");
                    }
                }
            }
        });
    }

    public void cancelCurrent() {
        synchronized (_sync) {
            if (!this._isValid) {
                throwInvalidException();
            }
            JobRunner.addJob(new Runnable() { // from class: com.nuance.nmdp.speechkit.SpeechKitInternal.6
                @Override // java.lang.Runnable
                public void run() {
                    SpeechKitInternal.this._transactionRunner.cancelCurrent();
                }
            });
        }
    }
}
