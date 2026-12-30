package com.ruoyi.erp.common.enums;

public enum PrintLabelTypeEnum {
    ORDINARY_LABEL(0, "医疗PET U9(树脂) 55*30mm"),
    STEREOSCOPIC_LABEL(1, "不干胶 U9(树脂) 73*20mm"),
    STEREOSCOPIC_LABEL_R6P(2, "不干胶 R6p(树脂) 73x21mm"),
    COPPER_CARDBOARD(3, "铜版纸 U9(蜡基) 54x34mm"),
    RESIN(4, "U8 (树脂) 100x30mm");
    private final Integer code;
    private final String info;

    PrintLabelTypeEnum(Integer code, String info) {
        this.code = code;
        this.info = info;
    }

    public static PrintLabelTypeEnum convert(Integer code) {
        for (PrintLabelTypeEnum obj : values()) {
            if (obj.code == code.intValue()) {
                return obj;
            }
        }
        return null;
    }

    public Integer getCode() {
        return code;
    }

    public String getInfo() {
        return info;
    }
}
