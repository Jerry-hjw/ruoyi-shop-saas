package com.ruoyi.pay.sdk.easylinkmall.enums;

/**
 * 交易状态枚举
 * @author Ben.
 *
 */
public enum PaymentStatus {
	Process(0, "進行中"),
	SUCCESS(1, "交易成功"),
    FAIL(2, "交易失敗"),
    TIME_OUT(3,"超時失效");
    private int code;
    private String name;
    private PaymentStatus(int code, String name) {
        this.code = code;
        this.name = name;
    }

    public static PaymentStatus convert(int code) {
        for (PaymentStatus obj : values()) {
            if (obj.code == code)
                return obj;
        }
        return null;
    }

    public int getCode() {
        return code;
    }
    public void setCode(int code) {
        this.code = code;
    }
    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }

}
