package com.ruoyi.shop.common.enums;

/**
 * 商品上架狀態
 *
 * @author ruoyi
 */
public enum DeleteStatus {

    N(0, "未删除"),
    Y(1, "已删除");

    private final Integer code;
    private final String info;

    DeleteStatus(Integer code, String info) {
        this.code = code;
        this.info = info;
    }

    public static String getInfo(Integer code) {
        for (DeleteStatus deleteStatus : values()) {
            if (deleteStatus.code.equals(code)) {
                return deleteStatus.getInfo();
            }
        }
        return null;
    }

    public Integer getCode() {
        return code;
    }

    public String getInfo() {
        return info;
    }
}
