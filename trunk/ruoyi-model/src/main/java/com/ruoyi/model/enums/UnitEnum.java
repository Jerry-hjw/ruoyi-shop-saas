package com.ruoyi.model.enums;

public enum UnitEnum {
    POUND("0", "磅", "Libra", "Pound", "2.2046226218"),
    SI_MA_JIN("1", "司馬斤", "Sima Jin", "Sima Jin", "1.6534391534"),
    KILO("2", "公斤", "kg", "kg", "1"),
    OUNCE("3", "兩", "Dois", "Ounce", "20"),
    HEAD("4", "頭", "cabeça", "Head", "");

    private String code;
    private String cn;
    private String pt;
    private String en;
    private String toKiloNum;

    UnitEnum(String code, String cn, String pt, String en, String toKiloNum) {
        this.code = code;
        this.cn = cn;
        this.pt = pt;
        this.en = en;
        this.toKiloNum = toKiloNum;
    }

    public static UnitEnum convert(String code) {
        for (UnitEnum obj : values()) {
            if (obj.code.equals(code)) {
                return obj;
            }
        }
        return null;
    }

    public static UnitEnum convertByName(String name) {
        for (UnitEnum obj : values()) {
            if (obj.cn.equals(name) || obj.pt.equals(name) || obj.en.equals(name)) {
                return obj;
            }
        }
        return null;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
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

    public String getEn() {
        return en;
    }

    public void setEn(String en) {
        this.en = en;
    }

    public String getToKiloNum() {
        return toKiloNum;
    }

    public void setToKiloNum(String toKiloNum) {
        this.toKiloNum = toKiloNum;
    }
}
