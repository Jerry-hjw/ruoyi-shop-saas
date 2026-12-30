package com.ruoyi.common.utils;


import com.ruoyi.common.annotation.Signature;
import org.apache.commons.codec.digest.DigestUtils;
import org.apache.commons.lang3.StringUtils;

import java.lang.reflect.Field;
import java.util.*;

/**
 * 签名工具类
 *
 */
public class SignatureUtil {


    public static String joinString(String name, String value, String symbol) {
        StringBuilder sf = new StringBuilder();
        sf.append(name).append(symbol);
        if (StringUtils.isNotEmpty(value)) {
            sf.append(value);
        }
        return sf.toString();
    }

    public static String generateSignature(Map<String, String> map, String secretKey) {
        List<String> encodeList = SignatureUtil.mapToListBySort(map);
        StringBuilder sb = new StringBuilder();
        for (String s : encodeList) {
            sb.append(s).append("&");
        }
        sb.append("key=").append(secretKey);
        return DigestUtils.md5Hex(sb.toString().trim()).toUpperCase();
    }

    /**
     * 将map转换为有序List
     *
     * @param map
     * @return
     */
    public static List<String> mapToListBySort(Map<String, String> map) {
        Iterator<Map.Entry<String, String>> it = map.entrySet().iterator();
        String[] tmpReqVo = new String[map.size()];
        int index = 0;
        while (it.hasNext()) {
            Map.Entry<?, ?> entry = it.next();
            tmpReqVo[index] = joinString((String) entry.getKey(), (String) entry.getValue(), "=");
            index++;
        }

        List<String> list = Arrays.asList(tmpReqVo);
        Collections.sort(list);

        return list;
    }

    /**
     * 获取签名信息映射集
     *
     * @param object
     * @return
     */
    public static Map<String, String> getSignatureMap(Object object) {
        Map<String, String> map = new HashMap<String, String>();
        Class<?> clazz = object.getClass();
        while (clazz != Object.class) {
            Field[] files = clazz.getDeclaredFields();
            try {
                for (Field field : files) {
                    field.setAccessible(true);
                    if (field.getAnnotation(Signature.class) != null) {
                        if(field.get(object) != null){
                            String value = String.valueOf(field.get(object)) ;
                            if (StringUtils.isNotEmpty(value)){
                                map.put(field.getName(), value);
                            }
                        }
                    }
                }
            } catch (IllegalArgumentException | IllegalAccessException e) {

            }
            clazz = clazz.getSuperclass();
        }
        return map;
    }

}
