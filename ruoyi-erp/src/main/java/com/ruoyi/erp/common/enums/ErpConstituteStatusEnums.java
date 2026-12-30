package com.ruoyi.erp.common.enums;

public enum ErpConstituteStatusEnums {
    CREATED(0, "已创建"),
    APPROVED(1, "已批准"),
    REFUSE(2, "拒绝");

    private final Integer code;
    private final String info;

    ErpConstituteStatusEnums(Integer code, String info) {
        this.code = code;
        this.info = info;
    }

    public Integer getCode() {
        return code;
    }

    public String getInfo() {
        return info;
    }
}
