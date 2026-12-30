package com.ruoyi.shop.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.shop.domain.ShopSecondkillActivity;
import org.springframework.transaction.annotation.Transactional;

/**
 * seckillActivityService接口
 *
 * @author ruoyi
 * @date 2020-12-14
 */
public interface IShopSecondkillActivityService extends IService<ShopSecondkillActivity> {

    @Transactional
    boolean activityAudit(ShopSecondkillActivity shopActivity);

    boolean activityOffShelf(ShopSecondkillActivity shopActivity);

    boolean getCheckActivityTime(ShopSecondkillActivity shopActivity);

    ShopSecondkillActivity getBySkuId(Long skuId);

    ShopSecondkillActivity getByAcProductId(Long acProductId);

    void copySpikeActivity(ShopSecondkillActivity secondkillActivity);

    Boolean checkProductPublishStatus(Long id);
}
