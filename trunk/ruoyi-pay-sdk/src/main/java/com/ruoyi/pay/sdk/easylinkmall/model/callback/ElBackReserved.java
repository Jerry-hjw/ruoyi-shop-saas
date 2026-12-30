package com.ruoyi.pay.sdk.easylinkmall.model.callback;

public class ElBackReserved {
    private String transType;
    private String cardNo;
    private String traceNumber;
    private String merId;
    private String payCertNo;
    private String secPin;

    public String getTransType() {
        return transType;
    }

    public void setTransType(String transType) {
        this.transType = transType;
    }

    public String getCardNo() {
        return cardNo;
    }

    public void setCardNo(String cardNo) {
        this.cardNo = cardNo;
    }

    public String getTraceNumber() {
        return traceNumber;
    }

    public void setTraceNumber(String traceNumber) {
        this.traceNumber = traceNumber;
    }

    public String getMerId() {
        return merId;
    }

    public void setMerId(String merId) {
        this.merId = merId;
    }

    public String getPayCertNo() {
        return payCertNo;
    }

    public void setPayCertNo(String payCertNo) {
        this.payCertNo = payCertNo;
    }

    public String getSecPin() {
        return secPin;
    }

    public void setSecPin(String secPin) {
        this.secPin = secPin;
    }

    @Override
    public String toString() {
        return "ElBackReserved [transType=" + transType + ", cardNo=" + cardNo + ", traceNumber=" + traceNumber
                + ", merId=" + merId + ", payCertNo=" + payCertNo + ", secPin=" + secPin + "]";
    }

}
