package com.ruoyi.model.enums;

/**
 * 單位語言枚舉
 *
 * @author haojun.wu
 */
public enum UnitLanguageEnum {

    SI_MA_JIN("cms.market.isUnitConversion.siMaJin", "司馬斤", "Sima Jin", "Sima Jin","1.6534391534"),
    KILO("cms.market.isUnitConversion.kilo", "公斤", "kg", "kg","1"),
    POUND("cms.market.isUnitConversion.pound", "磅", "Libra", "Pound","2.2046226218"),
    OUNCE("cms.market.isUnitConversion.ounce", "兩", "Dois", "Ounce","20"),
    HEAD("cms.market.isUnitConversion.head", "頭", "cabeça", "Head","1"),
    ;

    private String code;
    private String cn;
    private String pt;
    private String en;
    private String scalerNum;

    UnitLanguageEnum(String code, String cn, String pt, String en,String scalerNum) {
        this.code = code;
        this.cn = cn;
        this.pt = pt;
        this.en = en;
        this.scalerNum = scalerNum;
    }

    public static UnitLanguageEnum convert(String code) {
        for (UnitLanguageEnum obj : values()) {
            if (obj.code.equals(code)) {
                return obj;
            }
        }
        return null;
    }

    public String getCn() {
        return cn;
    }

    public void setCn(String cn) {
        this.cn = cn;
    }

    public String getPt() {
        return pt;
    }

    public void setPt(String pt) {
        this.pt = pt;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getEn() {
        return en;
    }

    public void setEn(String en) {
        this.en = en;
    }

    public String getScalerNum() {
        return scalerNum;
    }

    public void setScalerNum(String scalerNum) {
        this.scalerNum = scalerNum;
    }
}
