package com.ruoyi.shop.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.shop.domain.ShopActivitySkuWarehouseProducts;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 精选活动关联rfid表Mapper接口
 *
 * @author ruoyi
 * @date 2021-09-16
 */
public interface ShopActivitySkuWarehouseProductsMapper extends BaseMapper<ShopActivitySkuWarehouseProducts> {

    List<ShopActivitySkuWarehouseProducts> getNoOrderListByActivityId(@Param("activitySkuId") Long activitySkuId);

}
