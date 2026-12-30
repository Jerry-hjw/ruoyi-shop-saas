package com.ruoyi.shop.common.constant;

/**
 * 缓存key常量类
 */
public class CacheKeyConstant {

    public static final String ORDER_UPDATE = "orderUpdate";

    public static final String GOODS = "goods";

    public static final String GENERIC = "generic";

    /**
     * 联动支付 token
     */
    public static final String UMF_TOKEN = "umfTokenLock";

    public static final String ACCOUNT = "account";

    public static final String ACCOUNT_SERIAL = "accountSerial";

    /**
     * 修改 goods 的操作
     */
    public static final String OPERATION_INVENTORY_GOODS = "operationInventoryGoods";

    /**
     * 涉及到更改 goods 与 goodsWarehouse 的操作
     */
    public static final String OPERATION_INVENTORY_GOODS_WAREHOUSE = "operationInventoryGoodsWarehouse";

    /**
     * orderform, 关联数据多的情况根据表+id要上多个锁
     */
    public static final String ALTER_ORDER_FORM = "alterOrderForm";

    public static final String ALTER_COUPON_INFO = "alterCouponInfo";

    /**
     * 活动修改 key
     * 使用后要加上活动类型
     * @see
     */
    public static final String ALTER_ACTIVITY = "alterActivity";
    /**
     * 微信支付订单key
     */
    public static final String ORDER_WX = "orderWx";
    /**
     * 银行卡支付时订单key
     */
    public static final String KYC_PAY = "kycPay";

    /**
     * callback 和自动任务 修改订单状态 增加发货单等操作
     */
    public static final String ADDINVOICE = "addinvoice";
}
