package com.ruoyi.pay.sdk.umf.enums;

/**
 * 联动支付独立报关错误返回码
 *
 * @author yuelong.liang
 */
public enum UmfCustomsErrorCodeEnum {

    // 成功
    CODE_0000("0000", "报送成功(SUCCESS)."),
    // 该状态代表已报关
    CODE_00280033("00280033", "【支付报关】系统忙请稍后再试"),
    CODE_00280045("00280045", "未报送(The order has not been sent)."),
    CODE_00280046("00280046", "已报送待处理(The order has been sent to be treated)."),
    CODE_00280047("00280047", "报送失败(The order failed to declaration custom).")
    ;

    private String code;

    private String description;

    UmfCustomsErrorCodeEnum(String code, String description) {
        this.code = code;
        this.description = description;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }}
