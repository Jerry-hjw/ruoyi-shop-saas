package com.ruoyi.shop.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.shop.domain.ShopSeckillActivity;

import java.util.List;

/**
 * seckillActivityService接口
 *
 * @author ruoyi
 * @date 2020-12-14
 */
public interface IShopSeckillActivityService extends IService<ShopSeckillActivity> {

    List<ShopSeckillActivity> getCurrentList(String pageSize,String currentPage);

}
