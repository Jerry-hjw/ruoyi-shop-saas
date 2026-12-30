package com.ruoyi.shop.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.shop.domain.ShopSecondkillActivity;
import org.apache.ibatis.annotations.Param;

/**
 * seckillActivityMapper接口
 *
 * @author ruoyi
 * @date 2020-12-14
 */
public interface ShopSecondkillActivityMapper extends BaseMapper<ShopSecondkillActivity> {

    ShopSecondkillActivity getBySkuId(@Param("skuId") Long skuId);

    ShopSecondkillActivity getByAcProductId(@Param("acProductId") Long acProductId);

}
