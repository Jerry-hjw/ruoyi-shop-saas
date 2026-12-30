package com.ruoyi.pay.sdk.umf.model.response;


import com.ruoyi.pay.sdk.umf.model.Meta;

import java.util.List;

/**
 * @author yuelong.liang
 */
public class Response extends BaseResponse {

    private Meta meta;

    public String getRetMsg() {
        return this.meta.getRetMsg();
    }

    public void setMeta(Meta meta) {
        this.meta = meta;
    }

    @Override
    public Meta getMeta() {
        return meta;
    }

    public String getRetCode() {
        return meta.getRetCode();
    }
}
