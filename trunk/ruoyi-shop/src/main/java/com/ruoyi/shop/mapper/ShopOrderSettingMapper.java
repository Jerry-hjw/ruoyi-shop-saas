package com.ruoyi.shop.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.shop.domain.ShopOrderSetting;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 订单设置Mapper接口
 *
 * @author ruoyi
 * @date 2021-02-22
 */
public interface ShopOrderSettingMapper extends BaseMapper<ShopOrderSetting> {
    List<ShopOrderSetting> getAdList();

    void updateByPrimaryKeySelective(@Param("configKey") String configKey, @Param("configValue") String configValue);
}
