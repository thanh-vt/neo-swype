package com.swype.android.widget;

import android.graphics.Rect;
import android.os.Handler;
import android.os.Message;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

/* JADX INFO: loaded from: classes.dex */
public class PaintBuffer {
    protected static final int MSG_FLUSH_FRAME = 1;
    private final PaintBufferListener listener;
    private Frame nextFrameToDraw;
    private final Handler handler = new MessageHandler(this);
    private final PaintCommand.Pool paintCommandPool = new PaintCommand.Pool();
    private final List<Frame> frameObjectPool = new ArrayList();
    final int POOL_MAX_COUNT = 25;
    private final Queue<Frame> frameQueue = new ConcurrentLinkedQueue();

    public interface PaintBufferListener {
        void paintBufferUpdated(Rect rect);
    }

    private static class MessageHandler extends Handler {
        private final WeakReference<PaintBuffer> weakParent;

        public MessageHandler(PaintBuffer paintBuffer) {
            this.weakParent = new WeakReference<>(paintBuffer);
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            switch (msg.what) {
                case 1:
                    PaintBuffer parent = this.weakParent.get();
                    if (parent != null) {
                        parent.queueFrame((Frame) msg.obj);
                    }
                    break;
            }
        }
    }

    static class Frame extends ArrayList<PaintCommand> {
        static final long serialVersionUID = -559038737;
        private final Rect dirty;

        Frame() {
            super(12);
            this.dirty = new Rect();
        }

        protected void freeCommands(PaintCommand.Pool pool) {
            for (PaintCommand p : this) {
                pool.checkin(p);
            }
            super.clear();
        }

        protected void addDirtyRect(Rect rect) {
            this.dirty.union(rect);
        }

        public Rect getDirtyRect() {
            return this.dirty;
        }
    }

    PaintBuffer(PaintBufferListener listener) {
        this.listener = listener;
    }

    synchronized Frame checkoutFrame() {
        return this.frameObjectPool.isEmpty() ? new Frame() : this.frameObjectPool.remove(0);
    }

    synchronized void checkinFrame(Frame frame) {
        frame.freeCommands(this.paintCommandPool);
        if (this.frameObjectPool.size() < 25) {
            this.frameObjectPool.add(frame);
        }
    }

    synchronized void checkinFrames(Collection<Frame> frames) {
        for (Frame frame : frames) {
            checkinFrame(frame);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public synchronized void queueFrame(Frame frame) {
        this.frameQueue.add(frame);
        this.listener.paintBufferUpdated(frame.getDirtyRect());
    }

    synchronized void addCommand(PaintCommand command) {
        if (this.nextFrameToDraw == null) {
            this.nextFrameToDraw = checkoutFrame();
        }
        this.nextFrameToDraw.add(command);
        if (command.getType() == PaintCommandType.FLUSH_BUF) {
            int[] intArgs = command.getIntArgs();
            Rect rect = new Rect(intArgs[0], intArgs[1], intArgs[2], intArgs[3]);
            this.nextFrameToDraw.addDirtyRect(rect);
        } else if (command.getType() == PaintCommandType.FLUSH_DRAWING) {
            this.handler.obtainMessage(1, this.nextFrameToDraw).sendToTarget();
            this.nextFrameToDraw = null;
        }
    }

    synchronized Frame getNextFrame() {
        return this.frameQueue.poll();
    }

    synchronized void getAllFrames(Collection<Frame> frames) {
        while (true) {
            Frame frame = getNextFrame();
            if (frame == null) {
                break;
            }
            frames.add(frame);
        }
    }

    synchronized void clear() {
        while (true) {
            Frame frame = getNextFrame();
            if (frame == null) {
                break;
            }
            checkinFrame(frame);
        }
    }

    PaintCommand.Pool getPaintCommandPool() {
        return this.paintCommandPool;
    }
}
