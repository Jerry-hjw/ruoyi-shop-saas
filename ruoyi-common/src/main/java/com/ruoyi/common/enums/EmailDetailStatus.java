package com.ruoyi.common.enums;

/**
 * 邮件明细状态枚举
 *
 */
public enum EmailDetailStatus {
    FAIL(0, "失敗"),
    SUCCESS(1, "成功");
    private int code;
    private String name;
    private EmailDetailStatus(int code, String name) {
        this.code = code;
        this.name = name;
    }
    
    public static EmailDetailStatus convert(int code) {
        for (EmailDetailStatus obj : values()) {
            if (obj.code == code) {
                return obj;
            }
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
