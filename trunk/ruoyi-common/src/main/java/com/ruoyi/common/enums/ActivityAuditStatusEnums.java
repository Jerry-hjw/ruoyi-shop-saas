package com.ruoyi.common.enums;

public enum  ActivityAuditStatusEnums {

    //待审核
    toBeReviewed(0,"待审核"),

    approved(1,"审核通过"),

    failPassAudit(2,"审核不通过");

    ActivityAuditStatusEnums(Integer code, String auditStatus) {
        this.code = code;
        this.auditStatus = auditStatus;
    }

    private Integer code;

    private String auditStatus;

    public Integer getCode() {
        return code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }

    public String getAuditStatus() {
        return auditStatus;
    }

    public void setAuditStatus(String auditStatus) {
        this.auditStatus = auditStatus;
    }
}
