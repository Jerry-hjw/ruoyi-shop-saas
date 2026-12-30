package com.ruoyi.shop.model;

import com.ruoyi.shop.domain.ShopOfflineDailySettleDetail;
import lombok.Data;

import java.io.Serializable;

/**
 * 线下销售及到店付款日结详情对象 shop_offline_daily_settle_detail
 *
 * @author haojun.wu
 * @date 2022-01-20
 */
@Data
public class ShopOfflineDailySettleDetailModel extends ShopOfflineDailySettleDetail implements Serializable {

    /**
     * 交易时间 String
     */
    private String orderCreateTimeString;

    private String payTypeString;

    private String sourceTypeString;

}
