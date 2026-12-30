package com.ruoyi.smc.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.shop.domain.ShopActivity;

import java.math.BigDecimal;
import java.util.List;

public interface ISmcActivityService extends IService<ShopActivity> {

    TableDataInfo getList(Integer pageIndex, Integer pageSize);

    ShopActivity getDetail(Long id);

    TableDataInfo getProductList(Long id, Integer franchiseeType, BigDecimal shareRatio, Integer pageIndex, Integer pageSize);

}
