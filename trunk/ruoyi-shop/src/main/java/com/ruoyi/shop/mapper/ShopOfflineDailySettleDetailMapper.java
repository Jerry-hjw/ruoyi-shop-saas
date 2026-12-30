package com.ruoyi.shop.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.shop.domain.ShopOfflineDailySettleDetail;
import com.ruoyi.shop.form.ShopOfflineDailySettleDetailForm;
import com.ruoyi.shop.model.ShopOfflineDailySettleDetailModel;

import java.util.List;

/**
 * 线下销售及到店付款日结详情Mapper接口
 *
 * @author haojun.wu
 * @date 2022-01-20
 */
public interface ShopOfflineDailySettleDetailMapper extends BaseMapper<ShopOfflineDailySettleDetail> {

    List<ShopOfflineDailySettleDetailModel> selectModelListByForm(ShopOfflineDailySettleDetailForm queryForm);

}
