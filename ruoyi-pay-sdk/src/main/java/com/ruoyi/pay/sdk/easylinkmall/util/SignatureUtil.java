package com.ruoyi.pay.sdk.easylinkmall.util;

import com.ruoyi.pay.sdk.easylinkmall.annotation.Signature;
import com.ruoyi.pay.sdk.easylinkmall.model.request.ElmallBaseRequest;
import org.apache.commons.codec.digest.DigestUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.log4j.Logger;

import java.lang.reflect.Field;
import java.util.*;
import java.util.Map.Entry;

/**
 * 签名工具类
 *
 * @author Ben.
 */
public class SignatureUtil {

    private final static Logger logger = Logger.getLogger(SignatureUtil.class);

    public static String joinString(String name, String value, String symbol) {
        StringBuffer sf = new StringBuffer();
        sf.append(name).append(symbol);
        if (StringUtils.isNotEmpty(value)) {
            sf.append(value);
        }
        return sf.toString();
    }

    /**
     * 将map转换为有序List
     *
     * @param map
     * @return
     */
    public static List<String> mapToListBySort(Map<String, String> map) {
        Iterator<Entry<String, String>> it = map.entrySet().iterator();
        String[] tmpReqVo = new String[map.size()];
        int index = 0;
        while (it.hasNext()) {
            Entry<?, ?> entry = it.next();
            tmpReqVo[index] = joinString((String) entry.getKey(), (String) entry.getValue(), "=");
            index++;
        }

        List<String> list = Arrays.asList(tmpReqVo);
        Collections.sort(list);

        return list;
    }

    /**
     * Bean转Map
     *
     * @param obj
     * @return
     */
    public static Map<String, String> beanToMap(Object obj) {
        Map<String, String> map = new HashMap<String, String>();
        Class<?> clazz = obj.getClass();
        while (clazz != Object.class) {
            Field[] files = clazz.getDeclaredFields();
            for (Field field : files) {
                field.setAccessible(true);
                try {
                    if (field.get(obj) == null) {
                        map.put(field.getName(), "");
                    } else {
                        map.put(field.getName(), (String) field.get(obj));
                    }
                } catch (IllegalArgumentException e) {
                    logger.error(e.getMessage(), e);
                } catch (IllegalAccessException e) {
                    logger.error(e.getMessage(), e);
                }
            }
            clazz = clazz.getSuperclass();
        }
        return map;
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
                        map.put(field.getName(), (String) field.get(object));
                    }
                }
            } catch (IllegalArgumentException e) {
                logger.error(e.getMessage(), e);
            } catch (IllegalAccessException e) {
                logger.error(e.getMessage(), e);
            }
            clazz = clazz.getSuperclass();
        }
        return map;
    }

    public static String generateSignature(ElmallBaseRequest baseRequest, String secretKey) {
        // 获取验签映射集
        Map<String, String> map = SignatureUtil.getSignatureMap(baseRequest);
        List<String> encodeList = SignatureUtil.mapToListBySort(map);
        StringBuffer sb = new StringBuffer();
        for (int i = 0; i < encodeList.size(); i++) {
            sb.append(encodeList.get(i)).append("&");
        }
        sb.append(secretKey);
        System.out.println("---------------signature source parameter:" + sb.toString().trim());
        String signature = DigestUtils.sha256Hex(sb.toString().trim());
        System.out.println("---------------signature:" + signature);
        return signature;
    }

}
