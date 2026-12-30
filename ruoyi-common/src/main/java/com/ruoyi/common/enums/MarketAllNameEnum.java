package com.ruoyi.common.enums;

public enum MarketAllNameEnum
{
    CN("CN", "全部街市"), EN("EN", "Todos OS mercados"), PT("PT", "Todos OS mercados");

    private final String code;
    private final String info;

    MarketAllNameEnum(String code, String info)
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
