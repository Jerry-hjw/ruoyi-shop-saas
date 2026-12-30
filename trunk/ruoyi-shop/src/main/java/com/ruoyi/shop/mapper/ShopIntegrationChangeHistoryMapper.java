package com.ruoyi.shop.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.shop.domain.ShopIntegrationChangeHistory;
import com.ruoyi.shop.model.ShopIntegrationChangeHistoryModel;

import java.util.List;

/**
 * 积分历史记录Mapper接口
 *
 * @author ruoyi
 * @date 2021-03-29
 */
public interface ShopIntegrationChangeHistoryMapper extends BaseMapper<ShopIntegrationChangeHistory> {

    List<ShopIntegrationChangeHistoryModel> selectIntegrationChangeHistoryList(ShopIntegrationChangeHistoryModel params);

}
