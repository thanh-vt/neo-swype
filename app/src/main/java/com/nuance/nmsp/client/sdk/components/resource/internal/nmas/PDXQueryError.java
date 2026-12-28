package com.nuance.nmsp.client.sdk.components.resource.internal.nmas;

import com.nuance.nmsp.client.sdk.components.resource.nmas.QueryError;
import com.swype.android.connect.ConnectManager;

/* JADX INFO: loaded from: classes.dex */
public class PDXQueryError extends PDXMessage implements QueryError {
    public PDXQueryError(byte[] bArr) {
        super((short) 29186, bArr);
    }

    @Override // com.nuance.nmsp.client.sdk.components.resource.nmas.QueryError
    public String getDescription() {
        String uTF8String = getUTF8String("description");
        return uTF8String != null ? uTF8String : ConnectManager.EMPTY;
    }

    @Override // com.nuance.nmsp.client.sdk.components.resource.nmas.QueryError
    public int getError() {
        return getInteger("error");
    }

    @Override // com.nuance.nmsp.client.sdk.components.resource.nmas.QueryError
    public String getParameter() {
        String uTF8String = getUTF8String("parameter");
        return uTF8String != null ? uTF8String : ConnectManager.EMPTY;
    }
}
