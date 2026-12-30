package com.ruoyi.shop.common.enums;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Created by dele.kong on 2019/8/22.
 */
public enum SpecTypeEnum {
    //
    NULL(0,"无规格"),
    NOTNULL(1, "多规格");

    private final Integer code;
    private final String info;

    SpecTypeEnum(Integer code, String info)
    {
        this.code = code;
        this.info = info;
    }

    public static String getInfo(Integer code) {
        for (SpecTypeEnum warehouseTypeEnum : values()) {
            if (warehouseTypeEnum.code.equals(code)) {
                return warehouseTypeEnum.getInfo();
            }
        }
        return null;
    }

    public static List<Map<String,Object>> warehouseTypeEnums()
    {
      List<Map<String,Object>> list = new ArrayList<Map<String,Object>>();
      Map<String,Object> map;
      for(SpecTypeEnum typeEnum : SpecTypeEnum.values()){
          map = new HashMap<String,Object>();
          map.put("code",typeEnum.getCode());
          map.put("info",typeEnum.getInfo());
          list.add(map);
      }
      return list;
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
