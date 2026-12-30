package com.ruoyi.pay.sdk.umf.model;


import com.google.gson.annotations.SerializedName;
import com.ruoyi.pay.sdk.umf.model.meta.BaseMeta;

/**
 * 联动支付返回的数据有时 ret_msg 为数据的情况
 *
 * @author yuelong.liang
 */
public class MetaByArrayRetMsg extends BaseMeta {

    @SerializedName("ret_msg")
    private String[] retMsg;

    public String[] getRetMsg() {
        return retMsg;
    }

    public void setRetMsg(String[] retMsg) {
        this.retMsg = retMsg;
    }
}
