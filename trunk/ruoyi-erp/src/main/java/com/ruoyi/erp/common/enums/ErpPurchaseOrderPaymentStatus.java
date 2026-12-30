package com.ruoyi.erp.common.enums;

/**
 * map to table: erp_purchase_order_payment.status
 *
 * @author iven.zheng
 */
public enum ErpPurchaseOrderPaymentStatus {
    CREATED(0, "待付款"),
    APPROVED(1, "付款中"),
    COMPLETE(2, "付款完成"),
    CANCEL(3, "已取消"),
    ;

    private Integer code;
    private String name;

    ErpPurchaseOrderPaymentStatus(Integer code, String name) {
        this.code = code;
        this.name = name;
    }

    public static ErpPurchaseOrderPaymentStatus convert(Integer code) {
        for (ErpPurchaseOrderPaymentStatus obj : values()) {
            if (obj.code == code.intValue()) {
                return obj;
            }
        }
        return null;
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
