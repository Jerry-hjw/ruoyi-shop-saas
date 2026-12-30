package com.ruoyi.shop.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.shop.domain.ShopActivity;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * seckillActivityService接口
 *
 * @author ruoyi
 * @date 2020-12-14
 */
public interface IShopActivityService extends IService<ShopActivity> {

    List<ShopActivity> getActivityList(Integer currentPage,Integer pageSize);

    @Transactional
    boolean activityAudit(ShopActivity shopActivity);

    boolean activityOffShelf(ShopActivity shopActivity);

    ShopActivity getBySkuId(Long skuId);

    ShopActivity getByAcProductId(Long acProductId);

    int getTotalCount();

    void doCopyActivity(ShopActivity activity);

    int getProductStockIsZero(Long id);

    Boolean checkProductPublishStatus(Long id);
}
