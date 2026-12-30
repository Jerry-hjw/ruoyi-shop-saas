package com.ruoyi.common.enums;

public enum LanguageEnum
{
    CN("CN", "繁体","zh"), EN("EN", "English","en"), PT("PT", "Portugues","pt");

    private final String code;
    private final String info;
    private final String name;

    LanguageEnum(String code, String info,String name)
    {
        this.code = code;
        this.info = info;
        this.name = name;
    }

    public String getCode()
    {
        return code;
    }

    public String getInfo()
    {
        return info;
    }

    public String getName()
    {
        return name;
    }
}
