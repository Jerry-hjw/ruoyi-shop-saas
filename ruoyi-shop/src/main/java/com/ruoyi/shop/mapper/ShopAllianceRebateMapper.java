package com.ruoyi.shop.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.shop.domain.ShopAllianceRebate;

import java.util.List;

/**
 * 加盟商返利Mapper接口
 *
 * @author ruoyi
 * @date 2021-12-28
 */
public interface ShopAllianceRebateMapper extends BaseMapper<ShopAllianceRebate> {

    List<ShopAllianceRebate> getList();
}
