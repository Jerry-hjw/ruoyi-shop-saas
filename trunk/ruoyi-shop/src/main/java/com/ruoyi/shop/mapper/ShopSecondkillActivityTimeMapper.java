package com.ruoyi.shop.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.shop.domain.ShopSecondkillActivityTime;
import com.ruoyi.shop.model.ShopActivityHistoryModel;
import com.ruoyi.shop.model.seckill.SeckillTimeModel;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 秒殺活動時間Mapper接口
 *
 * @author ruoyi
 * @date 2021-02-04
 */
public interface ShopSecondkillActivityTimeMapper extends BaseMapper<ShopSecondkillActivityTime> {

    List<ShopSecondkillActivityTime> getShopSecondkillActivityTime();

    List<ShopSecondkillActivityTime> getCurrentBeginTimeList();

    List<SeckillTimeModel> getTimeByAcId(@Param("activityId") Long activityId);

    List<ShopActivityHistoryModel> getShopActivityHistoryModel(@Param("activityId") Long activityId);

    ShopSecondkillActivityTime getBySkuId(@Param("skuId") Long skuId);

    ShopSecondkillActivityTime getByAcProductId(@Param("acProductId") Long acProductId);

    int getProductStockIsZero(@Param("id") Long id);
}
