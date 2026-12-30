package com.ruoyi.shop.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.shop.domain.ShopProductDetail;
import com.ruoyi.shop.form.H5ProductQueryForm;
import com.ruoyi.shop.model.ShopCateProductDetailModel;

import java.util.List;

/**
 * 仓库商品（视图）
 *
 * @author ruoyi
 * @date 2021-03-10
 */
public interface IShopProductDetailService extends IService<ShopProductDetail> {

    TableDataInfo getShopProductDetailTableDataInfo(H5ProductQueryForm queryForm);

    List<ShopCateProductDetailModel> getCateProductList(Integer[] warehoustTypes,Integer catePageSize,Integer productPageSize);

    ShopProductDetail getByProductId(Long productId,Integer warehouseType);
}
