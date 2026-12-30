package com.ruoyi.erp.common.enums;

/**
 * 复合商品拆装单状态
 *
 * @author haojun.wu
 */

public enum ErpCompositeDisassembleStatusEnum {

    //
    CREATED(0, "待审核"),
    APPROVED(1, "审核通过"),
    REJECTED(2, "审核拒绝"),
    COMPLETED(3, "已完成"),
    ;

    private final int code;
    private final String info;

    ErpCompositeDisassembleStatusEnum(Integer code, String info) {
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
