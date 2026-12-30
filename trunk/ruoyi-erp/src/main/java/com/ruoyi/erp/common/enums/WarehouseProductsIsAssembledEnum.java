package com.ruoyi.erp.common.enums;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * zhengyu
 */
public enum WarehouseProductsIsAssembledEnum {
    //
    NO(0, "未被组装"),
    YES(1, "已被组装");

    private final Integer code;
    private final String info;

    WarehouseProductsIsAssembledEnum(Integer code, String info) {
        this.code = code;
        this.info = info;
    }

    public static String getInfo(Integer code) {
        for (WarehouseProductsIsAssembledEnum warehouseTypeEnum : values()) {
            if (warehouseTypeEnum.code.equals(code)) {
                return warehouseTypeEnum.getInfo();
            }
        }
        return null;
    }

    public static List<Map<String, Object>> warehouseTypeEnums() {
        List<Map<String, Object>> list = new ArrayList<>();
        Map<String, Object> map;
        for (WarehouseProductsIsAssembledEnum typeEnum : WarehouseProductsIsAssembledEnum.values()) {
            map = new HashMap<>();
            map.put("code", typeEnum.getCode());
            map.put("info", typeEnum.getInfo());
            list.add(map);
        }
        return list;
    }

    /**
     * @param code code
     * @return WarehouseTypeEnum
     */
    public static WarehouseProductsIsAssembledEnum convert(Integer code) {
        for (WarehouseProductsIsAssembledEnum obj : values()) {
            if (obj.code.equals(code)) {
                return obj;
            }
        }
        return NO;
    }

    public Integer getCode() {
        return code;
    }

    public String getInfo() {
        return info;
    }
}
