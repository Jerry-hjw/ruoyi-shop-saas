package com.ruoyi.erp.common.enums;

/**
 * map to table: erp_stock_out.status
 *
 * @author iven.zheng
 */
public enum ErpStockOutStatusEnum {
    CREATED(0, "已创建"),
    APPROVED(1, "已审批"),
    REFUSE(2, "已拒绝"),
    COMPLETED(3, "已完成"),
    CANCELLED(4, "已取消");

    private int code;
    private String name;

    ErpStockOutStatusEnum(Integer code, String name) {
        this.code = code;
        this.name = name;
    }

    public static ErpStockOutStatusEnum convert(Integer code) {
        for (ErpStockOutStatusEnum obj : values()) {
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
