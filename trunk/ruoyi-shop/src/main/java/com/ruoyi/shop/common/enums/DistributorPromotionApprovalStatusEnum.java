package com.ruoyi.shop.common.enums;

public enum DistributorPromotionApprovalStatusEnum {
    NOT_APPROVED(0, "未审核"),
    APPROVED(1, "审核通过"),
    AUDIT_REJECT(2, "审核拒绝");
    private Integer code;
    private String info;

    DistributorPromotionApprovalStatusEnum(Integer code, String info) {
        this.code = code;
        this.info = info;
    }

    public static DistributorPromotionApprovalStatusEnum convert(Integer code) {
        for (DistributorPromotionApprovalStatusEnum obj : values()) {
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

    public String getInfo() {
        return info;
    }

    public void setInfo(String info) {
        this.info = info;
    }
}
