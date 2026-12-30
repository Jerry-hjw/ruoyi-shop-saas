package com.ruoyi.pay.sdk.umf.model;

/**
 * 交易代码及交易附言描述
 * sub orders 的 trans_code
 *
 * @author yuelong.liang
 */
public enum TransCodeType {

    /**
     *　网络购物 - 报关
     */
    SHOPPING_ONLINE_CLEARANCE_OF_GOODS("01121990", "货物贸易", 121990, "网络购物（报关）"),
    SHOPPING_ONLINE("01122030", "货物贸易", 122030, "未纳入海关统计的网络购物"),
    STUDYING_ABROAD_MORE_THAN_ONE_YEAR("02223022", "留学", 223022, "留学及教育相关旅行（一年以上）学费"),
    STUDYING_ABROAD_ONE_YEAR_AND_BELOW("02223023", "留学", 223023, "留学及教育相关旅行（一年及一年以下）学费")
    ;
    /**
     * 业务编码
     */
    private String businessCode;

    /**
     * 业务类型
     */
    private String businessType;

    /**
     * 交易编码
     */
    private int dealCode;

    /**
     * 交易附言
     */
    private String dealRemark;

    TransCodeType(String businessCode, String businessType, int dealCode, String dealRemark) {
        this.businessCode = businessCode;
        this.businessType = businessType;
        this.dealCode = dealCode;
        this.dealRemark = dealRemark;
    }

    public String getBusinessCode() {
        return businessCode;
    }

    public void setBusinessCode(String businessCode) {
        this.businessCode = businessCode;
    }

    public String getBusinessType() {
        return businessType;
    }

    public void setBusinessType(String businessType) {
        this.businessType = businessType;
    }

    public int getDealCode() {
        return dealCode;
    }

    public void setDealCode(int dealCode) {
        this.dealCode = dealCode;
    }

    public String getDealRemark() {
        return dealRemark;
    }

    public void setDealRemark(String dealRemark) {
        this.dealRemark = dealRemark;
    }}
