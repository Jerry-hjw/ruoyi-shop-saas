package com.ruoyi.erp.common.enums;

/**
 * map to table: erp_purchase_order_delivery.status
 * 采购单状态:0-已创建，1-已审批，2-已拒绝，3-已完成，4-已取消
 *
 * @author iven.zheng
 */
public enum ErpPurchaseOrderDeliveryStatusEnum {
    CREATED(0, "已创建"),
    APPROVED(1, "已审批"),
    REFUSE(2, "已拒绝"),
    COMPLETED(3, "已完成"),
    CANCELLED(4, "已取消");

    private int code;
    private String name;

    ErpPurchaseOrderDeliveryStatusEnum(Integer code, String name) {
        this.code = code;
        this.name = name;
    }

    public static ErpPurchaseOrderDeliveryStatusEnum convert(Integer code) {
        for (ErpPurchaseOrderDeliveryStatusEnum obj : values()) {
            if (obj.code == code) {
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
