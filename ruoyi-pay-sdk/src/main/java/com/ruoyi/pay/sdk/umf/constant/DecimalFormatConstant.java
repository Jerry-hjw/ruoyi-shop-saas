package com.ruoyi.pay.sdk.umf.constant;

/**
 * 格式化 pattern 常量类
 *
 * @author yuelong.liang
 */
public class DecimalFormatConstant {

    /**
     * 默认格式化：两位小数，小数位不足则以0 填充
     * 每三位整数用逗号隔开
     */
    public static final String DEFAULT = "#,##0.00";

    /**
     * 没有小数
     */
    public static final String NO_DECIMALS = "0";

    /**
     * 保留两位小数
     */
    public static final String TWO_DECIMALS = "0.00";

}
