package com.ruoyi.common.enums;

/**
 * 系统账户枚举类
 *
 * @author Ben
 */
public enum SystemAccountEnum {

    PLATFORM_COLLECTION_ACCOUNT("10000", "平台清算户"),
    PLATFORM_PAYMENT_FOR_GOODS_ACCOUNT("10001", "平台货款户"),
    PLATFORM_PROFIT_ACCOUNT("10002", "平台利润户"),
    TAX_ACCOUNT("10003", "税费专用户"),
    POSTAGE_ACCOUNT("10004", "邮费专用户"),
    PLATFORM_INTEGRATION_ACCOUNT("10005", "平台积分户"),
    PLATFORM_COUPON_ACCOUNT("10006", "平台优惠券户"),
    PLATFORM_MEMBER_DISCOUNT_ACCOUNT("10007", "平台会员等级抵扣户"),

    PLATFORM_CHARGE_ACCOUNT("10008", "渠道手续费户");

    private String code;
    private String name;

    SystemAccountEnum(String code, String name) {
        this.code = code;
        this.name = name;
    }

    public static SystemAccountEnum convert(String code) {
        if (code != null) {
            for (SystemAccountEnum systemAccountEnum : values()) {
                if (systemAccountEnum.code.equals(code)) {
                    return systemAccountEnum;
                }
            }
        }
        return null;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

}
