package com.ruoyi.shop.form;

import com.ruoyi.shop.domain.ShopOfflineDailySettle;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 线下销售及到店付款日结对象 shop_offline_daily_settle
 *
 * @author hojun.wu
 * @date 2022-01-20
 */
@Data
public class ShopOfflineDailySettleForm extends ShopOfflineDailySettle implements Serializable {

    private Date settleTimeBegin;

    private Date settleTimeEnd;

}
