package com.ruoyi.shop.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.shop.domain.ShopSecondkillActivityTime;
import com.ruoyi.shop.model.ShopActivityHistoryModel;
import com.ruoyi.shop.model.seckill.SeckillTimeModel;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 秒殺活動時間Service接口
 *
 * @author ruoyi
 * @date 2021-02-04
 */
public interface IShopSecondkillActivityTimeService extends IService<ShopSecondkillActivityTime> {
    List<ShopActivityHistoryModel> getShopActivityHistoryModel(Long activityId);
    List<ShopSecondkillActivityTime> getShopSecondkillActivityTime();

    @Transactional
    boolean insert(ShopSecondkillActivityTime shopSecondkillActivityTime);

    ShopSecondkillActivityTime getCurrentBeginTime();

    List<SeckillTimeModel> getTimeByAcId(Long activityId);

    boolean checkTime(ShopSecondkillActivityTime shopSecondkillActivityTime);

    ShopSecondkillActivityTime getBySkuId(Long skuId);

    ShopSecondkillActivityTime getByAcProductId(Long acProductId);

    boolean updateStatusByAcId(String status,Long activityId);

    int getProductStockIsZero(Long id);
}
