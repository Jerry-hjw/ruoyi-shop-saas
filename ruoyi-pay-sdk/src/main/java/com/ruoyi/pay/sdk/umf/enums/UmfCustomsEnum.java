package com.ruoyi.pay.sdk.umf.enums;

/**
 * 联动国际支持海关枚举类
 *
 * @author yuelong.liang
 */
public enum  UmfCustomsEnum {

    /**
     * 重庆总署
     */
    CQZS(1,"CQZS", "重庆总署"),
    GZHG(2,"GZHG", "广州海关"),
    BJZS(3,"BJZS", "北京海关"),
    NB(4,"NB", "宁波海关"),
    ZZZS(5,"ZZZS", "郑州B保"),
    QDZS(6,"QDZS","青岛海关"),
    SZHG(7,"SZHG", "深圳海关"),
    HZHG(8,"HZHG","杭州海关"),
    SHHG(9,"SHHG", "上海海关"),
    FZHG(10,"FZHG", "福州海关"),
    PTHG(11,"PTHG","平潭海关"),
    FSHG(12,"FSHG","佛山海关"),
    WHHG(13,"WHHG", "武汉海关");

    /**
     * 编号
     */
    private int number;

    /**
     * 海关代码
     */
    private String code;

    /**
     * 海关名称
     */
    private String name;

    UmfCustomsEnum(int number, String code, String name) {
        this.number = number;
        this.code = code;
        this.name = name;
    }

    public int getNumber() {
        return number;
    }

    public void setNumber(int number) {
        this.number = number;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
