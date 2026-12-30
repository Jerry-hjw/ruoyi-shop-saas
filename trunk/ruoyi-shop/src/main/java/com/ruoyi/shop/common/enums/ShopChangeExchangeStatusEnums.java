package com.ruoyi.shop.common.enums;

import lombok.Getter;

/**
 * @description:
 * @author: genlin.Li
 * @create: 2023-09-01 14:34
 **/
@Getter
public enum ShopChangeExchangeStatusEnums {

    PENDING_APPROVAL(0, "待审批"),
    PENDING(1, "待处理"),
    PROCESSING(2, "处理中"),
    COMPLETED(3, "已完成"),
    REJECTED(4, "已拒绝"),
    CANCELED(5, "已取消"),
    EXPIRED(6, "已失效"),
    ;

    private final Integer code;
    private final String info;

    ShopChangeExchangeStatusEnums(Integer code, String info) {
        this.code = code;
        this.info = info;
    }
}
