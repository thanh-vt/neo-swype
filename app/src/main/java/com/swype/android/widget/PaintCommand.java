package com.swype.android.widget;

import com.nuance.nmsp.client.util.internal.dictationresult.parser.xml.xmlResults.XMLResultsHandler;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public class PaintCommand {
    private int[] intParams;
    private int numOfArgs;
    private String[] stringParams;
    private PaintCommandType type;

    public static class Pool {
        final int POOL_MAX_COUNT = 1000;
        private final List<PaintCommand> pool = Collections.synchronizedList(new ArrayList());

        Pool() {
        }

        public PaintCommand checkout(PaintCommandType type) {
            if (this.pool.size() == 0) {
                return new PaintCommand(type);
            }
            PaintCommand c = this.pool.remove(0);
            c.type = type;
            c.ensureCapacity();
            return c;
        }

        public PaintCommand checkout(String commandString) {
            if (this.pool.size() == 0) {
                PaintCommand p = new PaintCommand();
                p.initWithCommandStr(commandString);
                return p;
            }
            PaintCommand c = this.pool.remove(0);
            c.initWithCommandStr(commandString);
            return c;
        }

        public void checkin(PaintCommand p) {
            if (this.pool.size() < 1000) {
                this.pool.add(p);
            }
        }
    }

    private PaintCommand() {
    }

    private PaintCommand(PaintCommandType type) {
        this.type = type;
        ensureCapacity();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void initWithCommandStr(String commandString) {
        int numOfIntArgs;
        String[] parameters = commandString.split(XMLResultsHandler.SEP_COMMA);
        this.type = PaintCommandType.parseFromName(parameters[0]);
        int numOfArgs = parameters.length - 1;
        if (this.type != null) {
            ensureCapacity(numOfArgs);
            int index = 1;
            int i = 0;
            while (i < this.type.getNumOfStrParams()) {
                this.stringParams[i] = escapeChar(parameters[index]);
                i++;
                index++;
            }
            if (this.type.getNumOfIntParams() == -1) {
                numOfIntArgs = numOfArgs - this.type.getNumOfStrParams();
            } else {
                numOfIntArgs = this.type.getNumOfIntParams();
                if (numOfIntArgs != numOfArgs - this.type.getNumOfStrParams()) {
                    checkArguments();
                }
            }
            for (int i2 = 0; i2 < numOfIntArgs; i2++) {
                try {
                    int value = Integer.parseInt(parameters[index]);
                    index++;
                    this.intParams[i2] = value;
                } catch (NumberFormatException e) {
                    throw new UnsupportedOperationException("Invalid arguments in command " + this.type + ": expect arg: " + index + " an integer: " + commandString);
                }
            }
            return;
        }
        throw new UnsupportedOperationException("Unknown command type: '" + parameters[0] + "'");
    }

    public void setStrParams(String... strParams) {
        for (int i = 0; i < strParams.length; i++) {
            this.stringParams[i] = strParams[i];
        }
    }

    public void setIntParams(int... intParams) {
        for (int i = 0; i < intParams.length; i++) {
            this.intParams[i] = intParams[i];
        }
    }

    public void setNumOfIntParams(int numOfIntParams) {
        this.intParams = new int[numOfIntParams];
    }

    public void setIntParamAtIndex(int index, int param) {
        this.intParams[index] = param;
    }

    public void setIntParams(int dest_start_index, short[] params) {
        int i = dest_start_index;
        for (int j = 0; i < this.intParams.length && j < params.length; j++) {
            this.intParams[i] = params[j];
            i++;
        }
    }

    public PaintCommandType getType() {
        return this.type;
    }

    public void checkArguments() {
        if (this.numOfArgs != this.type.getTotalNumberOfArgs()) {
            throw new UnsupportedOperationException("Command '" + getType() + "' expects " + this.type.getTotalNumberOfArgs() + " number of arguments, got " + this.numOfArgs);
        }
    }

    public String getArg(int index) {
        if (index < this.type.getNumOfStrParams()) {
            return this.stringParams[index];
        }
        return null;
    }

    public int getArgAsInt(int index) {
        if ((index < this.type.getNumOfStrParams() || index >= this.type.getTotalNumberOfArgs()) && this.type.getTotalNumberOfArgs() != -1) {
            return 0;
        }
        return this.intParams[index - this.type.getNumOfStrParams()];
    }

    public int[] getIntArgs() {
        return this.intParams;
    }

    public void ensureCapacity(int totalNumOfArgs) {
        ensureCapacity();
        if (this.type.getNumOfIntParams() == -1) {
            int intArgCount = totalNumOfArgs - this.type.getNumOfStrParams();
            if (this.intParams == null || this.intParams.length < intArgCount) {
                this.intParams = new int[intArgCount];
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void ensureCapacity() {
        if (this.stringParams == null || this.stringParams.length < this.type.getNumOfStrParams()) {
            int strArgLen = Math.max(this.type.getNumOfStrParams(), 1);
            this.stringParams = new String[strArgLen];
        }
        if (this.type.getNumOfIntParams() != -1) {
            if (this.intParams == null || this.intParams.length < this.type.getNumOfIntParams()) {
                int intArgLen = Math.max(this.type.getNumOfIntParams(), 8);
                this.intParams = new int[intArgLen];
            }
        }
    }

    public static void parseCommands(PaintBuffer paintBuffer, String commandStr) {
        String[] commandStrs = commandStr.split(";");
        for (String command : commandStrs) {
            if (command.length() > 0) {
                paintBuffer.addCommand(paintBuffer.getPaintCommandPool().checkout(command));
            }
        }
    }

    private String escapeChar(String str) {
        StringBuilder sb = new StringBuilder();
        int length = str.length();
        int i = 0;
        while (i < length) {
            char ch = str.charAt(i);
            if (ch == '\\') {
                if (i + 3 < length) {
                    sb.append((char) Integer.parseInt(str.substring(i + 1, i + 4)));
                    i += 4;
                } else {
                    return sb.toString();
                }
            } else {
                sb.append(ch);
                i++;
            }
        }
        return sb.substring(1, sb.length() - 1);
    }

    public String toString() {
        return "Type: " + getType() + " Int Args:" + Arrays.toString(this.intParams) + " String Args:" + Arrays.toString(this.stringParams);
    }
}
