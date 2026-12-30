package com.ruoyi.common.enums;

public enum CommonIsStatus
{
    Y(1, "是"), N(0, "否");

    private final Integer code;
    private final String info;

    CommonIsStatus(Integer code, String info)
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
