package com.ruoyi.common.enums;

/**
 * 邮件状态枚举
 *
 */
public enum EmailStatus {
    FAIL(0, "全部未發送"),
    SUCCESS(1, "全部已發送"),
    PART_BE_SENDED(2, "部分已發送");
    private int code;
    private String name;
    private EmailStatus(int code, String name) {
        this.code = code;
        this.name = name;
    }
    
    public static EmailStatus convert(int code) {
        for (EmailStatus obj : values()) {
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
