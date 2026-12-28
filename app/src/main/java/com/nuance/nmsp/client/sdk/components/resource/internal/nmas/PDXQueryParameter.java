package com.nuance.nmsp.client.sdk.components.resource.internal.nmas;

import com.nuance.nmsp.client.sdk.components.resource.nmas.NMASResource;
import com.swype.android.inputmethod.UserQueryDialog;

/* JADX INFO: loaded from: classes.dex */
public class PDXQueryParameter extends PDXMessage {
    public PDXQueryParameter(PDXParam pDXParam) {
        super((short) 515);
        put("name", pDXParam.getName(), NMASResource.PDX_DATA_TYPE_UTF8);
        if (pDXParam.getType() == 127) {
            put("type", 5, NMASResource.PDX_DATA_TYPE_INT);
        } else {
            put("type", pDXParam.getType(), NMASResource.PDX_DATA_TYPE_INT);
        }
        switch (pDXParam.getType()) {
            case 1:
                put("buffer_id", ((PDXAudioParam) pDXParam).getBufferId(), NMASResource.PDX_DATA_TYPE_INT);
                break;
            case 2:
                put(UserQueryDialog.INTENT_KEY_TEXT, ((PDXTextParam) pDXParam).getText(), NMASResource.PDX_DATA_TYPE_UTF8);
                break;
            case 3:
                put(UserQueryDialog.INTENT_KEY_TEXT, ((PDXChoiceParam) pDXParam).getChoicename(), NMASResource.PDX_DATA_TYPE_UTF8);
                break;
            case 4:
                put("data", ((PDXDataParam) pDXParam).getData(), NMASResource.PDX_DATA_TYPE_UTF8);
                break;
            case 5:
                put("dict", ((PDXDictParam) pDXParam).getContent(), NMASResource.PDX_DATA_TYPE_DICT);
                break;
            case 6:
            case 7:
            case 8:
                put("dict", ((PDXSeqParam) pDXParam).getContent(), NMASResource.PDX_DATA_TYPE_DICT);
                break;
            case 127:
                put("dict", ((PDXTTSParam) pDXParam).getContent(), NMASResource.PDX_DATA_TYPE_DICT);
                break;
        }
    }
}
