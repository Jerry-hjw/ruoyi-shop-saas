package com.ruoyi.shop.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.shop.domain.ShopAdjustCurrentAccount;

import java.util.List;

/**
 * 流水调整Mapper接口
 *
 * @author ruoyi
 * @date 2022-04-14
 */
public interface ShopAdjustCurrentAccountMapper extends BaseMapper<ShopAdjustCurrentAccount> {
    List<ShopAdjustCurrentAccount> selectList(ShopAdjustCurrentAccount queryForm);
}
