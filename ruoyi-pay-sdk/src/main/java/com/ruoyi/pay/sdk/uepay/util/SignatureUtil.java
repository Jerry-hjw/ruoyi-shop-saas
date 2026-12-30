package com.ruoyi.pay.sdk.uepay.util;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.ruoyi.pay.sdk.uepay.annotation.Signature;
import com.ruoyi.pay.sdk.uepay.model.request.UeCommonRequest;
import org.apache.commons.codec.digest.DigestUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import java.lang.reflect.Field;
import java.util.*;

/**
 * 签名工具类
 *
 * @author Ben.
 */
public class SignatureUtil {

    private final static Logger logger = Logger.getLogger(SignatureUtil.class);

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
        logger.info("---------------accessKey source parameter:" + sb.toString().trim());
        String accessKey = DigestUtils.md5Hex(sb.toString().trim()).toUpperCase();
        logger.info("---------------accessKey:" + accessKey);
        return accessKey;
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
                logger.error(e.getMessage(), e);
            }
            clazz = clazz.getSuperclass();
        }
        return map;
    }

}
