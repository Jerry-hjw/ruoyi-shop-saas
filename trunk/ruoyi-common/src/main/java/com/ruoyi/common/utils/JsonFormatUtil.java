package com.ruoyi.common.utils;

import com.alibaba.fastjson.JSON;

import java.util.List;
import java.util.Map;

public class JsonFormatUtil {

    public static String jsonFormat(String json){
        if (StringUtils.isNull(json)){
            return null;
        }
        List<Map<String,Object>> list = (List<Map<String, Object>>) JSON.parse(json);
        String str = "";
        if ((StringUtils.isNotNull(list))){
            for (int i = 0;i < list.size();i++){
                Map<String,Object> map = list.get(i);
                String key = String.valueOf(map.get("key"));
                String value = String.valueOf(map.get("value"));
                str += key + ":" + value;
                if (i != list.size() - 1){
                    str += ",";
                }
            }
        }
        return str;
    }
}
