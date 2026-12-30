package com.ruoyi.pay.sdk.umf.enums;

/**
 * 联动支付错误交易码枚举
 *
 * @author yuelong.liang
 */
public enum UmfErrorTradeCodeEnum {

    /**
     *
     */
    CODE_00060700(1, "00060700", "数据校验未通过"),
    CODE_00060710(2, "00060700", "商户签名验签失败"),
    CODE_00060711(3, "00060700", "商户未开通"),
    CODE_00060720(4, "00060700", "用户手机号错误"),
    CODE_00060721(5, "00060700", "用户未开通该银行"),
    CODE_00060722(6, "00060700", "请重新选择支付银行"),
    CODE_00060723(7, "00060700", "支付密码错误请重新输入"),
    CODE_00060724(8, "00060700", "支付密码错误次数超过3次，支付失败。"),
    CODE_00060730(9, "00060700", "用户余额不足请充值"),
    CODE_00060740(10, "00060700", "生成支付订单失败"),
    CODE_00060750(11, "00060700", "支付失败"),
    CODE_00060751(12, "00060700", "支付超时被冲正"),
    CODE_00060761(13, "00060700", "订单正在支付中请稍后"),
    CODE_00060762(14, "00060700", "订单已过期请重新下单"),
    CODE_00060763(15, "00060700", "订单已关闭"),
    CODE_00060764(16, "00060700", "订单未支付，请继续支付"),
    CODE_00060765(17, "00060700", "支付失败请重新选择支付方式"),
    CODE_00060769(18, "00060700", "不允许撤销"),
    CODE_00060022(19, "00060700", "证件号不合法"),
    /*
     * 未完
     */
    ;

    UmfErrorTradeCodeEnum(Integer number, String code, String name) {
        this.number = number;
        this.code = code;
        this.name = name;
    }

    private Integer number;

    private String code;

    private String name;

    public Integer getNumber() {
        return number;
    }

    public void setNumber(Integer number) {
        this.number = number;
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
    }}
