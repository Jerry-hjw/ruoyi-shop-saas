package com.ruoyi.pay.sdk.umf.enums;

/**
 * 联动支付交易状态枚举
 *
 * @author yuelong.liang
 */
public enum UmfTradeStateEnum {
    //交易创建，等待买家付款。
    WAIT_BUYER_PAY,
    //交易成功，不能再次进行交易
    TRADE_SUCCESS,
    //交易撤销
    TRADE_CANCEL,
    //交易关闭，在指定时间段内未支付时关闭的交易
    TRADE_CLOSED,
    //交易失败
    TRADE_FAIL,

}
