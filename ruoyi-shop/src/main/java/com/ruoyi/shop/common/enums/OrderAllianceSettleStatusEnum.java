package com.ruoyi.shop.common.enums;

/**
 * 加盟商订单清算状态
 */
public enum OrderAllianceSettleStatusEnum {

    //
    NOT_SETTLE(0, "未清算"),
    WAITING_SETTLE(1, "待清算"),
    SETTLED(2, "已清算");

    private Integer code;
    private String name;

    OrderAllianceSettleStatusEnum(Integer code, String name) {
        this.code = code;
        this.name = name;
    }

    public Integer getCode() {
        return code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

}
