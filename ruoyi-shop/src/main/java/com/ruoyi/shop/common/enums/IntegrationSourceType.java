package com.ruoyi.shop.common.enums;

/**
 * 积分来源类型
 *
 * @author ruoyi
 */
public enum IntegrationSourceType {

    ADMINISTRATOR_CHANGE(-1, "修改"), // 管理员修改
    LOGIN(0, "登录"),
    COMMENT(1, "评论"),
    REGISTER(2, "注册"),
    CONSUME(3, "兑换"),
    PAY(4, "购物赠送"),
    REFUND(5, "退货回退"),
    RETURN_DEDUCTION(6, "退货扣除")
    ;

    private final Integer code;
    private final String info;

    IntegrationSourceType(Integer code, String info) {
        this.code = code;
        this.info = info;
    }

    public static String getInfo(Integer code) {
        for (IntegrationSourceType couponType : values()) {
            if (couponType.code.equals(code)) {
                return couponType.getInfo();
            }
        }
        return null;
    }

    public Integer getCode() {
        return code;
    }

    public String getInfo() {
        return info;
    }
}
