package com.ruoyi.pay.sdk.umf.model.response;

import com.google.gson.annotations.SerializedName;
import com.umf.api.payments.CustomsDeclaration;

/**
 * 报关 Response
 *
 * @author yuelong.liang
 */
public class CustomsDeclarationResponse extends Response {

    @SerializedName("customs_declarations")
    private CustomsDeclaration[] customsDeclarations;

    public CustomsDeclaration[] getCustomsDeclarations() {
        return customsDeclarations;
    }

    public void setCustomsDeclarations(CustomsDeclaration[] customsDeclarations) {
        this.customsDeclarations = customsDeclarations;
    }
}
