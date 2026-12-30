package com.ruoyi.erp.common.enums;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * zhengyu
 */
public enum WarehouseProductsStatusEnum {
    //
    NOT_IN(-1, "未入仓"),
    TO_SALE(0, "待销售"),
    LOCKED(1, "已冻结"),
    TO_OUT(2, "待出货"),
    OUT(3, "已出货"),
    ERROR(4, "已报损"),
    ASSEMBLED(5, "已被组装"),
    LACKED(6, "已缺损"),
    ;

    private final int code;
    private final String info;

    WarehouseProductsStatusEnum(Integer code, String info) {
        this.code = code;
        this.info = info;
    }

    public static String getInfo(int code) {
        for (WarehouseProductsStatusEnum warehouseTypeEnum : values()) {
            if (warehouseTypeEnum.code == code) {
                return warehouseTypeEnum.getInfo();
            }
        }
        return null;
    }

    public static List<Map<String, Object>> warehouseTypeEnums() {
        List<Map<String, Object>> list = new ArrayList<>();
        Map<String, Object> map;
        for (WarehouseProductsStatusEnum typeEnum : WarehouseProductsStatusEnum.values()) {
            map = new HashMap<>();
            map.put("code", typeEnum.getCode());
            map.put("info", typeEnum.getInfo());
            list.add(map);
        }
        return list;
    }

    /**
     * 没有的一律视为待销售
     *
     * @param code code
     * @return WarehouseTypeEnum
     */
    public static WarehouseProductsStatusEnum convert(int code) {
        for (WarehouseProductsStatusEnum obj : values()) {
            if (obj.code == code) {
                return obj;
            }
        }
        return TO_SALE;
    }

    public Integer getCode() {
        return code;
    }

    public String getInfo() {
        return info;
    }
}
