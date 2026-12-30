package com.ruoyi.common.enums;

/**
 * 分销商状态
 *
 * @author ruoyi
 */
public enum DistributorStatus
{
	PENDING(0, "待审批"), APPROVED(1, "己审批"), REJECTED(2, "拒绝");

    private final Integer code;
    private final String info;

    DistributorStatus(Integer code, String info)
    {
        this.code = code;
        this.info = info;
    }

    public Integer getCode()
    {
        return code;
    }

    public String getInfo()
    {
        return info;
    }
}
