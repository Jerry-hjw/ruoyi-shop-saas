package com.ruoyi.common.enums;

public enum WeightEnum
{
    SIMAJIN("0", "司馬斤","Sima Jin","Sima Jin."),
    POOUND("1","磅","pound", "Libra"),
    KG("2", "公斤","kg .","Kg. KGM"),
    LIANG("3", "兩","liang","liang.");
//    TOU("4", "頭","tou","tou.");

    private final String code;
    private final String nameCn;
    private final String nameEn;
    private final String namePt;

    WeightEnum(String code, String nameCn, String nameEn, String namePt)
    {
        this.code = code;
        this.nameCn = nameCn;
        this.nameEn = nameEn;
        this.namePt = namePt;
    }

    public String getCode()
    {
        return code;
    }

    public String getNameCn() {
        return nameCn;
    }

    public String getNameEn() {
        return nameEn;
    }

    public String getNamePt() {
        return namePt;
    }
}
