package com.ruoyi.common.enums;

public enum EmailType {
    REMINDER_OUT_OF_WAREHOUSE_EMAIL(0, "通知仓库出仓邮件"),
    ORDER_REFUND_REQUEST(1, "通知提交退货申请邮件"),
    NOTIFY_DISTRIBUTORS_TO_APPLY_FOR_EMAIL(2, "通知提交退货申请邮件"),
    DISTRIBUTOR_WITHDRAWAL_APPLICATION(3, "通知分销商提现申请邮件"),
    PAYMENT_COMPLETED_DELIVERY_NOTICE(4,"支付完成发货通知邮件");
    private int code;
    private String name;
    private EmailType(int code, String name) {
        this.code = code;
        this.name = name;
    }

    public static EmailType convert(int code) {
        for (EmailType obj : values()) {
            if (obj.code == code) {
                return obj;
            }
        }
        return null;
    }

    public int getCode() {
        return code;
    }

    public void setCode(int code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
