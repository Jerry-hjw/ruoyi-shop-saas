package com.ruoyi.erp.common.constant;

/**
 * 缓存key常量类
 */
public class CacheKeyConstant {

//    public static final String ORDER_UPDATE = "orderUpdate";
//
//    public static final String GOODS = "goods";
//
//    public static final String GENERIC = "generic";
//
//    /**
//     * 联动支付 token
//     */
//    public static final String UMF_TOKEN = "umfTokenLock";
//
//    public static final String ACCOUNT = "account";
//
//    public static final String ACCOUNT_SERIAL = "accountSerial";
//
//    /**
//     * 修改 goods 的操作
//     */
//    public static final String OPERATION_INVENTORY_GOODS = "operationInventoryGoods";
//
//    /**
//     * 涉及到更改 goods 与 goodsWarehouse 的操作
//     */
//    public static final String OPERATION_INVENTORY_GOODS_WAREHOUSE = "operationInventoryGoodsWarehouse";
//
//    /**
//     * orderform, 关联数据多的情况根据表+id要上多个锁
//     */
//    public static final String ALTER_ORDER_FORM = "alterOrderForm";
//
//    public static final String ALTER_COUPON_INFO = "alterCouponInfo";
//
//    /**
//     * 活动修改 key
//     * 使用后要加上活动类型
//     * @see
//     */
//    public static final String ALTER_ACTIVITY = "alterActivity";
//    /**
//     * 微信支付订单key
//     */
//    public static final String ORDER_WX = "orderWx";
//    /**
//     * 银行卡支付时订单key
//     */
//    public static final String KYC_PAY = "kycPay";
//    /**
//     * 创建入仓单 key
//     */
//    public static final String STOCK_IN_ADD = "stockInAdd";
//    /**
//     * 审批入仓单 key
//     */
//    public static final String STOCK_IN_APPROVE = "stockInApprove";
//    /**
//     * 创建出仓单 key
//     */
//    public static final String STOCK_OUT_ADD = "stockOutAdd";
//    /**
//     * 审批出仓单 key
//     */
//    public static final String STOCK_OUT_APPROVE = "stockOutApprove";
//
//    /**
//     * 创建组装单 key
//     */
//    public static final String STOCK_CONSTITUTE_ADD = "stockConstituteAdd";
//    /**
//     * 审批组装单 key
//     */
//    public static final String STOCK_CONSTITUTE_APPROVE = "stockConstituteApprove";
//    /**
//     * 审批调节单 key
//     */
//    public static final String STOCK_ADJUST_APPROVE = "stockAdjustApprove";
//    /**
//     * 审批调拔单 key
//     */
//    public static final String STOCK_TRANSFER_APPROVE = "stockTransferApprove";
//    /**
//     * 创建盘点单 key
//     */
//    public static final String STOCK_CHECK_ADD = "stockCheckAdd";
//    /**
//     * 审批盘点单 key
//     */
//    public static final String STOCK_CHECK_APPROVE = "stockCheckApprove";

    /**
     * 仓库锁
     */
    public static final String STOCK_LOCK = "stockLock";

    /**
     * 会员更新积分 key
     */
    public static final String MEMBER_UPDATE_POINTS = "memberUpdatePoints";

    /**
     * 优惠券更新 key
     */
    public static final String COUPON_UPDATE = "couponUpdate";

    /**
     * 账号变更 key
     */
    public static final String ACCOUNT_CHANGE = "accountChange";

    /**
     * 账号变更 key 手动
     */
    public static final String ACCOUNT_CHANGE_MANUAL = "accountChangeManual";
    /**
     * 仓库商品更新 key
     */
    public static final String WAREHOUSE_PRODUCT_UPDATE = "warehouseProductUpdate";

    /**
     * 上传收款凭证 key
     */
    public static final String RECEIPT_VOUCHER = "receiptVoucher";

    /**
     * 线下销售退货 key
     */
    public static final String OFFLINE_RETURN_APPLY = "offlineReturnApply";


    /**
     * 打印锁
     */
    public static final String PRINT_LOCK = "printLock";

    /**
     * callback 和自动任务 修改订单状态 增加发货单等操作
     */
    public static final String ADDINVOICE = "addinvoice";
    /**
     * callback 和自动任务 修改订单状态 增加发货单等操作
     */
    public static final String REFUN_PERIOD_COMMISSION = "refundPeriodCommission";

    /**
     * 生成流水单 分布式锁 操作
     */
    public static final String GENERATED_FLOW_SHEET = "generatedFlowSheet";
}
