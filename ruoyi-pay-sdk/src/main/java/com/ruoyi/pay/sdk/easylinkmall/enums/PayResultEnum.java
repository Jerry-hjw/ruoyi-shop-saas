package com.ruoyi.pay.sdk.easylinkmall.enums;
/**
 * 支付結果枚舉
 * @author Alex.xie
 *
 */
public enum PayResultEnum {
    SUCCESS("SUCCESS", "成功"),
    FAIL("FAIL", "失敗"),
    PROCESS("PROCESS", "處理中");
    private String code;
    private String name;
    private PayResultEnum(String code, String name) {
        this.code = code;
        this.name = name;
    }

    public static PayResultEnum convert(String code) {
        for (PayResultEnum obj : values()) {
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
