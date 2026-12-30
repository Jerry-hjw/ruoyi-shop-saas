package com.ruoyi.shop.common.enums;

public enum FranchiseeAuditStatusEnum {
    UNREVIEWED(0, "未审核"),
    EXAMINATION_PASSED(1, "审核通过"),
    REVIEW_REJECTED(2, "审核拒绝");

    private Integer code;
    private String name;

    FranchiseeAuditStatusEnum(Integer code, String name) {
        this.code = code;
        this.name = name;
    }

    public static FranchiseeAuditStatusEnum convert(Integer code) {
        for (FranchiseeAuditStatusEnum obj : values()) {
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
