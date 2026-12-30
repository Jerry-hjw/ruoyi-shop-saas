package com.ruoyi.pay.sdk.umf.constant;

/**
 * umf api 地址常量类
 *
 * @author yuelong.liang
 */
public class UmfUrlConstant {

    /**
     * 当前base url
     */
    private static String CURRENT_BASE_URL;

    /**
     * 國內测试环境
     */
    public static final String BASE_URL_INLAND_TEST = "https://uatfx.soopay.net/cberest/v1/";

    /**
     * 國內生產環境
     */
    public static final String BASE_URL_INLAND_PROD = "https://fx.soopay.net/cberest/v1/";

    /**
     * 北美測試環境
     */
    public static final String BASE_URL_NORTH_AMERICA_TEST = "https://uatfx-us.soopay.net/cberest/v1/";

    /**
     * 北美生產環境
     */
    public static final String BASE_URL_NORTH_AMERICA_PROD = "https://fxus.soopay.net/cberest/v1/";

    /**
     *  授權認證地址
     */
    public static final String OAUTH_AUTHORIZE = "oauth/authorize";

    /**
     * 下單
     */
    public static final String PAYMENTS_PAYMENT = "payments/payment";

    /**
     * 订单查询
     */
    public static final String PAYMENTS_PAYMENT_SEARCH = "payments/payment/{payment_id}";

    /**
     * 短信驗證碼
     * 需要將 {PAYMENT_ID} 替換成具體 id
     */
    public static final String PAYMENTS_PAYMENT_VERIFY = "payments/payment/{payment_id}/verify";

    /**
     * 需要將 {PAYMENT_ID} 替換成具體 id
     */
    public static final String PAYMENTS_PAYMENT_EXECUTE = "payments/payment/{payment_id}/execute";

    /**
     * 退款
     */
    public static final String PAYMENTS_PAYMENT_REFUND = "payments/payment/{payment_id}/refund";

    /**
     * 退款查询地址
     */
    public static final String PAYMENTS_REFUND = "payments/refund/{payment_id}";

    /**
     * 订单及退费查询地址
     */
    public static final String PAYMENTS_PAYMENT_SELF_PAYMENT_REFUND = "payments/payment/{payment_id}/self_payment_refund";

    /**
     * 獲取銀行列表
     * 参数: type
     * CREDIT_CARD
     * DEBIT_CARD
     */
    public static final String BANK_LIST = "bank?type=";

    /**
     * 卡 BIN 查询
     */
    public static final String CARDBIN = "bank/cardbin?card=";

    /**
     * 获取微信 open_id
     */
    public static final String WE_CHAT_OPEN_ID = "payments/wechat_openid?notify_url=";

    /**
     * 报关
     */
    public static final String APPLY_TO_CUSTOMS = "payments/payment/{payment_id}/apply_to_customs";

    /**
     * 报关状态查询
     */
    public static final String CUSTOMS_DECLARATIONS = "payments/customs_declarations/{customs_declarations_id}";

}
