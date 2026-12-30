package com.ruoyi.smc.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.shop.domain.ShopProduct;
import com.ruoyi.smc.model.SmcProductDetailModel;

import java.math.BigDecimal;

public interface ISmcProductService extends IService<ShopProduct> {

    SmcProductDetailModel getDetail(Integer franchiseeType, BigDecimal shareRatio,Long id, Integer warehouseType);
    SmcProductDetailModel getDetailByActivity(Integer franchiseeType,BigDecimal shareRatio,Long id);
    SmcProductDetailModel getDetailBySeckill( BigDecimal shareRatio,Long id);

    TableDataInfo searchProduct(Integer franchiseeType, BigDecimal shareRatio, Integer pageIndex, Integer pageSize, Integer[] warehouseType, Boolean sortByComprehensive,
                                Boolean isSortBySalesDesc, Boolean isSortByPriceAsc, Boolean isSortByCreateTimeDesc, String searchValue,BigDecimal minPrice, BigDecimal maxPrice, Long[] brandId, Long[] categoryId);

}
