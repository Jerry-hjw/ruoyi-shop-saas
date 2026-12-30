package com.ruoyi.pay.sdk.umf.model;

import com.google.gson.annotations.SerializedName;
import com.ruoyi.pay.sdk.umf.model.meta.BaseMeta;

public class Meta extends BaseMeta {

    @SerializedName("ret_msg")
    private String retMsg;

    public String getRetMsg() {
        return retMsg;
    }

    public void setRetMsg(String retMsg) {
        this.retMsg = retMsg;
    }
}
