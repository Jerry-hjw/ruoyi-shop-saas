package com.ruoyi.pay.sdk.umf.enums;

/**
 * 联动支付请求错误代码枚举类
 *
 * @author yuelong.liang
 */
public enum UmfRetCodeEnum {

    // 成功
    CODE_0000("0000", "success", "成功"),
    // 默认错误
    CODE_ERROR("error", "error", "服务器错误, 请联系客服或重试"),
    /**
     * token 检验未通过
     */
    CODE_00280703("00280703", "data Token is expired checksum does not pass", "token 已过期"),
    CODE_00060861("00060861", "financial management", "该订单已退款"),
    CODE_00200096("00200096", "退费已受理(refund_state=REFUND_FAIL)不可重复申请", "该订单正在退款中"),
    CODE_00060767("00060767", "refund request failed", "退款失败，请重试"),
    CODE_00280033("00280033", "【支付报关】系统忙请稍后再试", "该订单已提交海关"),
    // 订单已支付: 订单正在支付中请稍后
    CODE_00060761("00060761", "orders are being paid, please wait a moment", "订单已支付，请稍等"),
    /**
     * 身份证号错误
     */
    CODE_00290110("00290110", "请求数据bankIdentityCode，字段为空或格式不符", "身份证号错误，请检查订单信息是否正确"),
    CODE_00060550("00060550", "failure of payment", "获取短信验证码失败, 请检查银行卡类型、银行与银行卡卡号是否正确"),
    CODE_00210028("00210028", "Card information mismatch.", "实名验证信息与银行卡信息不匹配"),
    CODE_00060305("00060305", "bank card number information does not exist", "银行卡号信息不存在"),
    CODE_00080732("00080732", "Card type not supported, please change a different bank card", "卡类型不支持，请检查银行卡类型、银行、银行卡卡号是否对应"),
    CODE_00060700("00060700", "the data check failed and the requested data format is incorrect", "数据检测未通过, 请检查银行卡类型、银行、银行卡卡号是否对应"),
    CODE_00060780("00060780", "the order has been paid successfully without further payment", "该订单已经支付成功, 不能重复支付"),
    CODE_00200083("00200083", "Validation code incorrect.", "验证码错误，请检查验证码是否正确"),
    // 没有 paymentId, 当成验证码错误
    CODE_00280702("00280702", "data payment_id regular {1} checksum does not pass", "验证码错误，请检查验证码是否正确"),
    CODE_00253035("00253035", "a merchant product number, mobile phone number, 1 natural days, the cumulative amount of trading limit", "商户累积交易金额限制"),
    CODE_00080537("00080537", "insufficient balance of bank account", "扣款失败，请检查卡余额是否充足"),
    CODE_00200086("00200086", "Verification code only can be requested once in a minute", "验证码一分钟内只可获取一次")
    ;

    private String code;

    private String message;

    private String tips;

    UmfRetCodeEnum(String code, String message, String tips) {
        this.code = code;
        this.message = message;
        this.tips = tips;
    }

    public static UmfRetCodeEnum convert(String code) {
        if (code == null) {
            return CODE_ERROR;
        }
        for (UmfRetCodeEnum umfRetCodeEnum : values()) {
            if (umfRetCodeEnum.code.equals(code)) {
                return umfRetCodeEnum;
            }
        }
        return CODE_ERROR;
    }

    public String getCode() {
        return code;
    }


    public void setCode(String code) {
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getTips() {
        return tips;
    }

    public void setTips(String tips) {
        this.tips = tips;
    }
}
