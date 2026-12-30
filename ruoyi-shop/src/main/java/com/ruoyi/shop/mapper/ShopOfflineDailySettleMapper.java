package com.ruoyi.shop.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.shop.domain.ShopOfflineDailySettle;
import com.ruoyi.shop.form.ShopOfflineDailySettleForm;
import com.ruoyi.shop.model.ShopOfflineDailySettleModel;

import java.util.List;

/**
 * 线下销售及到店付款日结Mapper接口
 *
 * @author hojun.wu
 * @date 2022-01-20
 */
public interface ShopOfflineDailySettleMapper extends BaseMapper<ShopOfflineDailySettle> {

    List<ShopOfflineDailySettleModel> selectModelListByForm(ShopOfflineDailySettleForm queryForm);

}
