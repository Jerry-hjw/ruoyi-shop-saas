package com.ruoyi.erp.common.enums;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * RFID 记录清算状态
 * zhengyu
 */
public enum WarehouseProductsLiquidationStatusEnum {
    //
    PENDING(0, "未清算"),
    DONE(1, "已清算"),
    NON(2, "不清算"),
    READY(3, "待清算"),
    DOING(4, "清算中");

    private final Integer code;
    private final String info;

    WarehouseProductsLiquidationStatusEnum(Integer code, String info) {
        this.code = code;
        this.info = info;
    }

    public static String getInfo(Integer code) {
        for (WarehouseProductsLiquidationStatusEnum warehouseTypeEnum : values()) {
            if (warehouseTypeEnum.code.equals(code)) {
                return warehouseTypeEnum.getInfo();
            }
        }
        return null;
    }

    public static List<Map<String, Object>> warehouseTypeEnums() {
        List<Map<String, Object>> list = new ArrayList<>();
        Map<String, Object> map;
        for (WarehouseProductsLiquidationStatusEnum typeEnum : WarehouseProductsLiquidationStatusEnum.values()) {
            map = new HashMap<>();
            map.put("code", typeEnum.getCode());
            map.put("info", typeEnum.getInfo());
            list.add(map);
        }
        return list;
    }

    /**
     * @param code code
     * @return WarehouseProductsLiquidationStatusEnum
     */
    public static WarehouseProductsLiquidationStatusEnum convert(Integer code) {
        for (WarehouseProductsLiquidationStatusEnum obj : values()) {
            if (obj.code.equals(code)) {
                return obj;
            }
        }
        return PENDING;
    }

    public Integer getCode() {
        return code;
    }

    public String getInfo() {
        return info;
    }
}
