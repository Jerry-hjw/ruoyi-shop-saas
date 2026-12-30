package com.ruoyi.shop.common.enums;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public enum CertificateTypeEnum {
    CHINESE_RESIDENT_ID_CARD(0, "中国居民身份证"),
    PASSPORT(1, "护照"),
    HMT_RESIDENT_ID_CARD(2, "港澳台居民身份证"),
    HM_MAINLAND_PASS(3, "港澳居民往来大陆通行证（香港）"),
    HM_MAINLAND_PASS_MO(12, "港澳居民往来大陆通行证（澳门）"),
    TAI_MAINLAND_PASS(4, "台湾居民往来大陆通行证"),
    FOREIGNER_RESIDENT_ID(5, "外国人永久居留身份证"),
    HM_RESIDENCE_PERMIT(6, "港澳居民居住证"),
    TAI_RESIDENCE_PERMIT(7, "台湾居民居住证"),
    INLAND_RESIDENT_PORT_EXIT(8, "内地居民港澳通行证"),
    OFFICER(9, "军官证"),
    COP(10, "警官证"),
    SOLDIER(11, "士兵证"),
    ;

    private Integer code;
    private String name;

    CertificateTypeEnum(Integer code, String name) {
        this.code = code;
        this.name = name;
    }

    public static CertificateTypeEnum convert(Integer code) {
        for (CertificateTypeEnum obj : values()) {
            if (obj.code.equals(code))
                return obj;
        }
        return null;
    }

    public static List<Map<String, Object>> getCertificateTypeEnumList() {
        List<Map<String, Object>> list = new ArrayList<Map<String, Object>>();
        for (CertificateTypeEnum certificateTypeEnum: CertificateTypeEnum.values()) {
            Map<String, Object> item= new HashMap<>();
            item.put("code",certificateTypeEnum.code);
            item.put("name",certificateTypeEnum.name);
            list.add(item);
        }
        return list;
    }

    public Integer getCode() {
        return code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
