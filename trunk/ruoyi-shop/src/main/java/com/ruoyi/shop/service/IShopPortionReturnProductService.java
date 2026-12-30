package com.ruoyi.shop.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.shop.domain.ShopPortionReturnProduct;
import com.ruoyi.shop.model.ShopReturnOrderItemRfidModel;

import java.util.List;

/**
 * 退货商品Service接口
 *
 * @author ruoyi
 * @date 2021-04-07
 */
public interface IShopPortionReturnProductService extends IService<ShopPortionReturnProduct> {

    List<ShopPortionReturnProduct> getPortionReturnProductListByApplyId(Long returnApplyId);

    List<ShopPortionReturnProduct> getReturnGoodsList(Long id);

    Integer getRefundCount(Long id);

    List<ShopReturnOrderItemRfidModel> getReturnOrderItemList(Long returnApplyId);

}
