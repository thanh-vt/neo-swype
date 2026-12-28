package com.nuance.nmdp.speechkit.util.audio;

import com.nuance.nmdp.speechkit.util.Logger;
import com.nuance.nmsp.client.sdk.common.defines.NMSPDefines;
import com.nuance.nmsp.client.sdk.components.audioplayback.NMSPAudioManager;
import com.nuance.nmsp.client.sdk.components.audioplayback.NMSPAudioPlaybackListener;
import com.nuance.nmsp.client.sdk.components.audioplayback.Player;
import com.nuance.nmsp.client.sdk.components.audiorecord.Recorder;
import com.nuance.nmsp.client.sdk.components.resource.common.Manager;
import java.util.Vector;

/* JADX INFO: loaded from: classes.dex */
public final class PlayerHelper {
    private final Object _context;
    private final IPlayerHelperListener _listener;
    private final Manager _manager;
    private Player _player;
    private final NMSPAudioPlaybackListener _playbackListener = createPlaybackListener();
    private boolean _starting = false;
    private boolean _stopping = false;
    private boolean _stopped = false;
    private boolean _waitingForStop = false;
    private Object _stopSync = new Object();

    public PlayerHelper(Manager manager, Object context, IPlayerHelperListener listener, NMSPDefines.Codec codec) {
        this._listener = listener;
        this._manager = manager;
        this._context = context;
        try {
            this._player = NMSPAudioManager.createPlayer(this._playbackListener, codec, this._manager, (Vector) null, NMSPDefines.AudioSystem.OutputDevice.SPEAKER);
        } catch (Throwable tr) {
            Logger.error(this, "Error creating player", tr);
            this._player = null;
        }
    }

    public void startPlayer() {
        if (!this._starting) {
            if (this._player != null) {
                this._starting = true;
                try {
                    Logger.info(this, "Starting audio player");
                    this._player.start();
                    return;
                } catch (Throwable tr) {
                    Logger.error(this, "Error starting player", tr);
                }
            }
        } else {
            Logger.error(this, "Player already started");
        }
        this._listener.error(this._context);
    }

    public void stopPlayer() {
        if (this._starting && !this._stopping) {
            if (this._player != null) {
                this._stopping = true;
                synchronized (this._stopSync) {
                    try {
                        if (!this._stopped) {
                            Logger.info(this, "Stopping audio player");
                            this._player.stop();
                            this._waitingForStop = true;
                            while (!this._stopped) {
                                try {
                                    this._stopSync.wait();
                                } catch (InterruptedException e) {
                                }
                            }
                        }
                    } catch (Throwable tr) {
                        Logger.error(this, "Error stopping player", tr);
                        this._stopped = true;
                    }
                }
                return;
            }
            this._listener.error(this._context);
        }
    }

    public Player getPlayer() {
        return this._player;
    }

    private NMSPAudioPlaybackListener createPlaybackListener() {
        return new NMSPAudioPlaybackListener() { // from class: com.nuance.nmdp.speechkit.util.audio.PlayerHelper.1
            private boolean _bufferPlayed = false;

            private void handleStop() {
                synchronized (PlayerHelper.this._stopSync) {
                    PlayerHelper.this._stopped = true;
                    if (PlayerHelper.this._waitingForStop) {
                        PlayerHelper.this._stopSync.notify();
                        PlayerHelper.this._waitingForStop = false;
                    }
                }
            }

            public void playerUpdate(Player player, String event) {
                if (event == "BUFFER_PLAYED") {
                    if (!this._bufferPlayed) {
                        Logger.info(PlayerHelper.this, "First audio buffer played");
                        PlayerHelper.this._listener.started(PlayerHelper.this._context);
                        this._bufferPlayed = true;
                        return;
                    }
                    return;
                }
                if (event != "BUFFERING") {
                    if (event == "STARTED") {
                        Logger.info(PlayerHelper.this, "Audio playback started");
                        return;
                    }
                    if (event == Recorder.STOPPED) {
                        Logger.info(PlayerHelper.this, "Audio playback stopped");
                        handleStop();
                        PlayerHelper.this._listener.stopped(PlayerHelper.this._context);
                    } else if (event == "PLAYBACK_ERROR") {
                        Logger.error(PlayerHelper.this, "Audio playback error");
                        handleStop();
                        PlayerHelper.this._listener.error(PlayerHelper.this._context);
                    }
                }
            }
        };
    }
}
