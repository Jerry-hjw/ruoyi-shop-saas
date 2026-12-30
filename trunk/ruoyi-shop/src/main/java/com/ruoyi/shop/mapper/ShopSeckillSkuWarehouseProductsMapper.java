package com.ruoyi.shop.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.shop.domain.ShopSeckillSkuWarehouseProducts;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 秒杀活动关联rfid表Mapper接口
 *
 * @author ruoyi
 * @date 2021-09-16
 */
public interface ShopSeckillSkuWarehouseProductsMapper extends BaseMapper<ShopSeckillSkuWarehouseProducts> {

    List<ShopSeckillSkuWarehouseProducts> getNoOrderListByActivityId(@Param("activitySkuId") Long activitySkuId);

}
