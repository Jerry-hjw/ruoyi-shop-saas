package com.ruoyi.smc.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.shop.domain.ShopHomeNewProduct;
import com.ruoyi.smc.model.SmcHighCommissionModel;

import java.math.BigDecimal;


public interface ISmcHotProductService extends IService<ShopHomeNewProduct> {

    TableDataInfo getHotList(Integer franchiseeType, BigDecimal shareRatio, Integer pageIndex, Integer pageSize);


    TableDataInfo getHighCommissionList(Integer franchiseeType, Integer pageIndex, Integer pageSize);


    SmcHighCommissionModel getHighCommissionProduct(Integer franchiseeType, Long productId, Integer warehouseType);


}
