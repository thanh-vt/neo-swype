package com.swype.android.connect.util;

import com.swype.android.connect.compat.Base64;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

/* JADX INFO: loaded from: classes.dex */
public class Data {
    public static String serializeObject(Object objectToSerialize) {
        String serializedObj = null;
        try {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            ObjectOutputStream objOut = new ObjectOutputStream(out);
            objOut.writeObject(objectToSerialize);
            objOut.close();
            serializedObj = Base64.encodeToString(out.toByteArray());
            out.close();
            return serializedObj;
        } catch (IOException io) {
            Logger.d("IOException writing object " + io.getMessage());
            return serializedObj;
        }
    }

    public static Object unserializeObject(String serializedStr) {
        Object unserializedObj = null;
        try {
            byte[] data = Base64.decode(serializedStr);
            ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(data));
            unserializedObj = in.readObject();
            in.close();
            return unserializedObj;
        } catch (Exception e) {
            return unserializedObj;
        }
    }
}
