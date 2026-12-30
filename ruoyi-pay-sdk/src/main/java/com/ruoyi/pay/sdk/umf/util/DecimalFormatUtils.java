package com.ruoyi.pay.sdk.umf.util;


import com.ruoyi.pay.sdk.umf.constant.DecimalFormatConstant;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.ParseException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 复用 DecimalFormat 工具类
 *
 * @author yuelong.liang
 */
public class DecimalFormatUtils {

    private static int maxSize;

    private static Map<String, DecimalFormat> formatPool;

    static {
        maxSize = 16;
        formatPool = new ConcurrentHashMap<>(maxSize);
        initDecimalFormat();
    }

    /**
     * 使用默认的 pattern 格式化对象
     *
     * @param value 对象
     * @return Format String
     */
    public static String format(Object value) {
        return getFormat(DecimalFormatConstant.DEFAULT).format(value);
    }

    /**
     * 使用默认的 pattern 格式化对象, 如果 value 为空，则将 BigDecimal.ZERO 格式化后返回
     *
     * @param value 对象
     * @return Format String
     */
    public static String formatNull(Object value) {
        return getFormat(DecimalFormatConstant.DEFAULT).format(value == null ? BigDecimal.ZERO : value);
    }

    /**
     * 根据 pattern 格式化对象
     *
     * @param pattern 模式
     * @param value   对象
     * @return String
     */
    public static String format(String pattern, Object value) {
        return getFormat(pattern).format(value);
    }

    /**
     * 使用默认的 pattern 解析字符串为 Number 对象
     *
     * @param value value
     * @return Number
     */
    public static Number parse(String value) {
        try {
            return getFormat(DecimalFormatConstant.DEFAULT).parse(value);
        } catch (ParseException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public static BigDecimal parseToBigDecimal(String value) {
        return BigDecimal.valueOf(parse(value).doubleValue());
    }

    /**
     * 判断 formatPool 的大小是否已超过 maxSize
     * 如果已超过，则清空
     */
    private static void clear() {
        if (formatPool.size() >= maxSize) {
            formatPool.clear();
            initDecimalFormat();
        }
    }

    /**
     * 初始化，将 DecimalFormatConstant.DEFAULT 作为 pattern 创建新的 DecimalFormat 存入 formatPool
     */
    private static void initDecimalFormat() {
        formatPool.put(DecimalFormatConstant.DEFAULT, getFormat(DecimalFormatConstant.DEFAULT));
    }

    /**
     * 根据 pattern 获取 DecimalFormat
     * 如果不存在，则创建存入 formatPool 后返回
     *
     * @param pattern pattern
     * @return DecimalFormat
     */
    private static DecimalFormat getFormat(String pattern) {
        DecimalFormat decimalFormat = formatPool.get(pattern);
        if (decimalFormat != null) {
            return decimalFormat;
        }
        clear();
        decimalFormat = new DecimalFormat(pattern);
        decimalFormat.setRoundingMode(RoundingMode.HALF_UP);
        formatPool.put(pattern, decimalFormat);
        return decimalFormat;
    }

}
