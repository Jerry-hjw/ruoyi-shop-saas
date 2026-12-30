package com.ruoyi.shop.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.model.domain.ErpWarehouseProducts;
import com.ruoyi.erp.service.IErpWarehouseProductsService;
import com.ruoyi.shop.domain.ShopPortionReturnProduct;
import com.ruoyi.shop.mapper.ShopPortionReturnProductMapper;
import com.ruoyi.shop.model.ShopReturnOrderItemRfidModel;
import com.ruoyi.shop.service.IShopPortionReturnProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;


/**
 * 退货商品Service业务层处理
 *
 * @author ruoyi
 * @date 2021-04-07
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Service
public class ShopPortionReturnProductServiceImpl extends ServiceImpl<ShopPortionReturnProductMapper, ShopPortionReturnProduct> implements IShopPortionReturnProductService {

    private final IErpWarehouseProductsService erpWarehouseProductsService;

    @Override
    public List<ShopPortionReturnProduct> getPortionReturnProductListByApplyId(Long returnApplyId) {
        LambdaQueryWrapper<ShopPortionReturnProduct> lqw = new LambdaQueryWrapper<>();
        lqw.eq(ShopPortionReturnProduct::getReturnApplyId, returnApplyId);
        return super.list(lqw);
    }

    @Override
    public List<ShopPortionReturnProduct> getReturnGoodsList(Long id) {
        return baseMapper.getReturnGoodsList(id);
    }

    @Override
    public Integer getRefundCount(Long id) {
        return baseMapper.getRefundCount(id);
    }

    @Override
    public List<ShopReturnOrderItemRfidModel> getReturnOrderItemList(Long returnApplyId) {
        List<ShopReturnOrderItemRfidModel> shopReturnOrderItemRfidModels = this.baseMapper.selectReturnOrderItemList(returnApplyId);
        for (ShopReturnOrderItemRfidModel model : shopReturnOrderItemRfidModels) {
            List<ErpWarehouseProducts> newWarehouseProductList = new ArrayList<>();
            for (ErpWarehouseProducts warehouseProducts : model.getWarehouseProductsList()) {
                ErpWarehouseProducts warehouseProduct = erpWarehouseProductsService.getByRfid(warehouseProducts.getRfid());
                List<ErpWarehouseProducts> warehouseProductsList = erpWarehouseProductsService.getListBySetId(warehouseProduct.getId());
                if (warehouseProductsList != null && warehouseProductsList.size() > 0) {
                    newWarehouseProductList.addAll(warehouseProductsList);
                } else {
                    newWarehouseProductList.add(warehouseProducts);
                }
            }
            model.setWarehouseProductsList(newWarehouseProductList);
        }
        return shopReturnOrderItemRfidModels;
    }

}
