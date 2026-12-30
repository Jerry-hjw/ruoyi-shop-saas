package com.ruoyi.shop.common.enums;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Created by dele.kong on 2019/8/22.
 */
public enum WarehouseTypeEnum {
    //
    BONDED(0,"保税仓"),
    DOMESTIC(1,"国内仓"),
    OVERSEAS(2, "海外仓");

    private final Integer code;
    private final String info;

    WarehouseTypeEnum(Integer code, String info)
    {
        this.code = code;
        this.info = info;
    }

    public static String getInfo(Integer code) {
        for (WarehouseTypeEnum warehouseTypeEnum : values()) {
            if (warehouseTypeEnum.code.equals(code)) {
                return warehouseTypeEnum.getInfo();
            }
        }
        return null;
    }

    public static List<Map<String,Object>> warehouseTypeEnums()
    {
      List<Map<String,Object>> list = new ArrayList<>();
      Map<String,Object> map ;
      for(WarehouseTypeEnum typeEnum : WarehouseTypeEnum.values()){
          map = new HashMap<>();
          map.put("code",typeEnum.getCode());
          map.put("info",typeEnum.getInfo());
          list.add(map);
      }
      return list;
    }

    /**
     * 没有的一律视为保税仓
     * @param code code
     * @return WarehouseTypeEnum
     */
    public static WarehouseTypeEnum convert(Integer code) {
        for (WarehouseTypeEnum obj : values()) {
            if (obj.code.equals(code)) {
                return obj;
            }
        }
        return BONDED;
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
