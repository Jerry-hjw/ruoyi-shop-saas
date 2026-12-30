package com.ruoyi.pay.sdk.fas.model;

import java.io.Serializable;

/**
 * fas 银行卡校验响应参数
 *
 * @author Ben.
 */
public class FasVerifyResponse implements Serializable {

    private String transcode;

    private String ordersn;

    private String merchno;

    private String dsorderid;

    private String orderid;

    private String returncode;

    private String errtext;

    private String riskaccttype;

    private String riskinfo;

    private String platformCode;

    private String platformDesc;

    private String sign;

    public String getTranscode() {
        return transcode;
    }

    public void setTranscode(String transcode) {
        this.transcode = transcode;
    }

    public String getOrdersn() {
        return ordersn;
    }

    public void setOrdersn(String ordersn) {
        this.ordersn = ordersn;
    }

    public String getMerchno() {
        return merchno;
    }

    public void setMerchno(String merchno) {
        this.merchno = merchno;
    }

    public String getDsorderid() {
        return dsorderid;
    }

    public void setDsorderid(String dsorderid) {
        this.dsorderid = dsorderid;
    }

    public String getOrderid() {
        return orderid;
    }

    public void setOrderid(String orderid) {
        this.orderid = orderid;
    }

    public String getReturncode() {
        return returncode;
    }

    public void setReturncode(String returncode) {
        this.returncode = returncode;
    }

    public String getErrtext() {
        return errtext;
    }

    public void setErrtext(String errtext) {
        this.errtext = errtext;
    }

    public String getRiskaccttype() {
        return riskaccttype;
    }

    public void setRiskaccttype(String riskaccttype) {
        this.riskaccttype = riskaccttype;
    }

    public String getRiskinfo() {
        return riskinfo;
    }

    public void setRiskinfo(String riskinfo) {
        this.riskinfo = riskinfo;
    }

    public String getPlatformCode() {
        return platformCode;
    }

    public void setPlatformCode(String platformCode) {
        this.platformCode = platformCode;
    }

    public String getPlatformDesc() {
        return platformDesc;
    }

    public void setPlatformDesc(String platformDesc) {
        this.platformDesc = platformDesc;
    }

    public String getSign() {
        return sign;
    }

    public void setSign(String sign) {
        this.sign = sign;
    }
}
