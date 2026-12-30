package com.ruoyi.common.enums;

public enum SmcDatasourceEnum {

    Domestic(0, "国内商城"), Overseas(1, "海外商城");

    private final Integer code;
    private final String info;

    SmcDatasourceEnum(Integer code, String info)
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
