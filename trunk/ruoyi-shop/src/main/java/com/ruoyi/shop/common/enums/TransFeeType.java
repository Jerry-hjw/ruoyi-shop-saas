package com.ruoyi.shop.common.enums;

/**
 * 发货类型
 * 
 * @author ruoyi
 */
public enum TransFeeType
{
    FREE(0, "包邮"),
    NOFREE(1, "买家承担");

    private final Integer code;
    private final String info;

    TransFeeType(Integer code, String info)
    {
        this.code = code;
        this.info = info;
    }

    public static String getInfo(Integer code) {
        for (TransFeeType transFeeType : values()) {
            if (transFeeType.code.equals(code)) {
                return transFeeType.getInfo();
            }
        }
        return null;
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
