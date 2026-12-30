package com.ruoyi.common.enums;

public enum CommonStatus
{
    OK(1, "启用"), DISABLE(0, "禁用");

    private final Integer code;
    private final String info;

    CommonStatus(Integer code, String info)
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
