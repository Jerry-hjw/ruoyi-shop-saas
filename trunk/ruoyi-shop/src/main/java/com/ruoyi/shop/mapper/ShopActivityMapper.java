package com.ruoyi.shop.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.shop.domain.ShopActivity;
import com.ruoyi.shop.model.ShopActivityHistoryModel;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * seckillActivityMapper接口
 *
 * @author ruoyi
 * @date 2020-12-14
 */
public interface ShopActivityMapper extends BaseMapper<ShopActivity> {

    List<ShopActivityHistoryModel> getShopActivityHistoryModel(@Param("activityId") Long activityId);

    ShopActivity getBySkuId(@Param("skuId") Long skuId);

    ShopActivity getByAcProductId(@Param("acProductId") Long acProductId);

    int getProductStockIsZero(@Param("id") Long id);
}
