package com.ruoyi.pay.sdk.dhjt.util;

import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;
import java.lang.reflect.Field;
import java.net.URLEncoder;
import java.util.*;

public class DhjtSignatureUtil {

    private final static Logger logger = Logger.getLogger(DhjtSignatureUtil.class);

    public static String generateSignature(Map<String, String> map, String secretKey) {
        List<String> encodeList = DhjtSignatureUtil.mapToListBySort(map);
        StringBuilder sb = new StringBuilder();
        for (String s : encodeList) {
            sb.append(s).append("&");
        }
        String para = "";
        if(sb.length() > 1) {
            para = sb.substring(0, sb.length() - 1);
        }
        logger.info("---------------accessKey source parameter:" + para+secretKey);
        String accessKey = SM3Util.sm3(para+secretKey).toUpperCase();
        logger.info("---------------accessKey:" + accessKey);
        return accessKey;
    }

    public static String generateParam(Map<String, Object> map) throws Exception {
        String result = "";
        Iterator<Map.Entry<String, Object>> it = map.entrySet().iterator();
        StringBuilder sb = new StringBuilder();
        while (it.hasNext()) {
            Map.Entry<?, ?> entry = it.next();
            if(entry.getValue() != null){
                sb.append(entry.getKey().toString()).append("=").append(URLEncoder.encode(entry.getValue().toString(), "UTF-8")).append("&");
            }
        }
        if(sb.length() > 1){
            result = sb.substring(0,sb.length()-1);
        }
        return result;
    }

    /**
     * 将map转换为有序List
     *
     * @param map
     * @return
     */
    public static List<String> mapToListBySort(Map<String, String> map) {
        Iterator<Map.Entry<String, String>> it = map.entrySet().iterator();
        List<String> list = new ArrayList<>();
        while (it.hasNext()) {
            Map.Entry<?, ?> entry = it.next();
            list.add(entry.getKey().toString()+"="+entry.getValue().toString());
        }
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
                    if(field.get(object) != null){
                        String value = String.valueOf(field.get(object)) ;
                        if (StringUtils.isNotEmpty(value)){
                            map.put(field.getName(), value);
                        }
                    }
                }
            } catch (IllegalArgumentException | IllegalAccessException e) {
                logger.error(e.getMessage(), e);
            }
            clazz = clazz.getSuperclass();
        }
        return map;
    }


}
