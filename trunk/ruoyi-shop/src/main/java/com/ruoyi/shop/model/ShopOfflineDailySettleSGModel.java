package com.ruoyi.shop.model;

import com.ruoyi.shop.domain.ShopOfflineDailySettleSG;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 线下销售及到店付款日结对象 shop_offline_daily_settle
 *
 * @author hojun.wu
 * @date 2022-01-20
 */
@Data
public class ShopOfflineDailySettleSGModel extends ShopOfflineDailySettleSG implements Serializable {

    private List<ShopPayTypeModel> payTypeModelList;

}
