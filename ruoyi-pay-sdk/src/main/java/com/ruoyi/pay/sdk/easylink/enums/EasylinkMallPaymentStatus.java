package com.ruoyi.pay.sdk.easylink.enums;

/**
 * 好易联网关前台 交易状态枚举
 * @author zhengyu
 *
 */
public enum EasylinkMallPaymentStatus {

	SUCCESS("SUCCESS", "交易成功"),
    FAIL("FAIL", "交易失敗");

    private String code;
    private String name;
    private EasylinkMallPaymentStatus(String code, String name) {
        this.code = code;
        this.name = name;
    }

    public static EasylinkMallPaymentStatus convert(String code) {
        for (EasylinkMallPaymentStatus obj : values()) {
            if (obj.code.equals(code))
                return obj;
        }
        return null;
    }

    public String getCode() {
        return code;
    }
    public void setCode(String code) {
        this.code = code;
    }
    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }

}
