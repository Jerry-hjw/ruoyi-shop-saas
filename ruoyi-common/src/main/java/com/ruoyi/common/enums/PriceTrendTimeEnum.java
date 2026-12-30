package com.ruoyi.common.enums;

public enum PriceTrendTimeEnum
{
    WEEK("0", "WEEK"), MONTH("1", "MONTH"), YEAR("2", "YEAR");

    private final String code;
    private final String info;

    PriceTrendTimeEnum(String code, String info)
    {
        this.code = code;
        this.info = info;
    }

    public String getCode()
    {
        return code;
    }

    public String getInfo()
    {
        return info;
    }
}
