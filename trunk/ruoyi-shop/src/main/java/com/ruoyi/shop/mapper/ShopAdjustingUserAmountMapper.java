package com.ruoyi.shop.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.shop.domain.ShopAdjustingUserAmount;

import java.util.List;

/**
 * 账户调整申请Mapper接口
 *
 * @author ruoyi
 * @date 2022-04-17
 */
public interface ShopAdjustingUserAmountMapper extends BaseMapper<ShopAdjustingUserAmount> {

    List<ShopAdjustingUserAmount> selectList(ShopAdjustingUserAmount queryForm);
}
