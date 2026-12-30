package com.ruoyi.shop.service.impl;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.erp.common.enums.WarehouseProductTypeEnum;
import com.ruoyi.erp.common.enums.WarehouseProductsLiquidationStatusEnum;
import com.ruoyi.erp.common.enums.WarehouseProductsStatusEnum;
import com.ruoyi.model.domain.ErpInventory;
import com.ruoyi.model.domain.ErpWarehouseProducts;
import com.ruoyi.erp.service.IErpInventoryService;
import com.ruoyi.erp.service.IErpWarehouseProductsService;
import com.ruoyi.shop.common.enums.OrderWarehoustProductRefundTypeEnum;
import com.ruoyi.shop.domain.ShopOrderWarehouseProducts;
import com.ruoyi.shop.mapper.ShopCommonMapper;
import com.ruoyi.shop.mapper.ShopOrderWarehouseProductsMapper;
import com.ruoyi.shop.model.order.ShopOrderItemAndTakeModel;
import com.ruoyi.shop.service.IShopOrderWarehouseProductsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * ShopOrderWarehouseProductsService业务层处理
 *
 * @author ruoyi
 * @date 2021-09-16
 */
@Service
public class ShopOrderWarehouseProductsServiceImpl extends ServiceImpl<ShopOrderWarehouseProductsMapper, ShopOrderWarehouseProducts> implements IShopOrderWarehouseProductsService {


    @Autowired
    private ShopCommonMapper shopCommonMapper;

    @Autowired
    private IShopOrderWarehouseProductsService shopOrderWarehouseProductsService;

    @Autowired
    private IErpWarehouseProductsService erpWarehouseProductsService;

    @Autowired
    private IErpInventoryService erpInventoryService;

    @Override
    public boolean checkWarehouseProducts(Long warehouseProductsId) {
        LambdaQueryWrapper<ShopOrderWarehouseProducts> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ShopOrderWarehouseProducts::getWarehouseProductsId, warehouseProductsId);
        queryWrapper.ne(ShopOrderWarehouseProducts::getIsRefund, OrderWarehoustProductRefundTypeEnum.Y.getCode());
        return this.count(queryWrapper) > 0;
    }

    @Override
    public ShopOrderWarehouseProducts getByWarehouseProductsId(Long warehouseProductsId) {
        LambdaQueryWrapper<ShopOrderWarehouseProducts> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ShopOrderWarehouseProducts::getWarehouseProductsId, warehouseProductsId);
        return this.getOne(queryWrapper);
    }

    @Override
    public ShopOrderWarehouseProducts getByWarehouseProductsIdWithNoRefund(Long warehouseProductsId) {
        LambdaQueryWrapper<ShopOrderWarehouseProducts> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ShopOrderWarehouseProducts::getWarehouseProductsId, warehouseProductsId);
        queryWrapper.eq(ShopOrderWarehouseProducts::getIsRefund, 0);
        return this.getOne(queryWrapper);
    }

    @Override
    public List<ShopOrderWarehouseProducts> getListByOrderItemIdWithNoRefund(Long orderItemId) {
        LambdaQueryWrapper<ShopOrderWarehouseProducts> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ShopOrderWarehouseProducts::getOrderItemId, orderItemId);
        queryWrapper.eq(ShopOrderWarehouseProducts::getIsRefund, 0);
        return this.list(queryWrapper);
    }

    @Override
    public List<ShopOrderWarehouseProducts> getListByOrderItemIdWithNoRefundTwo(Long orderItemId) {
        return baseMapper.getListByOrderItemIdWithNoRefundTwo(orderItemId);
    }

    @Override
    public List<ShopOrderWarehouseProducts> getOrderRfidListByOrderItemId(Long orderItemId) {
        return baseMapper.getOrderRfidListByOrderItemId(orderItemId);
    }

    @Override
    public List<ShopOrderWarehouseProducts> getListByOrderItemId(Long orderItemId) {
        LambdaQueryWrapper<ShopOrderWarehouseProducts> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ShopOrderWarehouseProducts::getOrderItemId, orderItemId);
        return this.list(queryWrapper);
    }

    @Override
    public List<ShopOrderWarehouseProducts> getListByOrderItemIdAndStatus(Long orderItemId, Integer status) {
        return baseMapper.getListByOrderItemIdAndStatus(orderItemId, status);
    }

    @Override
    public List<ShopOrderWarehouseProducts> getListAndRfidByOrderItemId(Long orderItemId) {
        return baseMapper.getListAndRfidByOrderItemId(orderItemId);
    }

    @Override
    public boolean updateRfid(Long oldWarehouseProductsId, Long newWarehouseProductsId) {
        LambdaQueryWrapper<ShopOrderWarehouseProducts> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ShopOrderWarehouseProducts::getWarehouseProductsId, oldWarehouseProductsId);
        queryWrapper.ne(ShopOrderWarehouseProducts::getIsRefund, OrderWarehoustProductRefundTypeEnum.Y.getCode());
        ShopOrderWarehouseProducts shopOrderWarehouseProducts = new ShopOrderWarehouseProducts();
        shopOrderWarehouseProducts.setWarehouseProductsId(newWarehouseProductsId);
        return this.update(shopOrderWarehouseProducts, queryWrapper);
    }

    @Override
    public boolean saveOrderWarehouseProducts(Long orderId, Long warehouseProductsId, Long orderItemId) {
        return baseMapper.saveOrderWarehouseProducts(orderId, warehouseProductsId, orderItemId) > 0;
    }

    @Override
    public void setOrderWarehouse() {
        Date now = new Date();
        List<ShopOrderItemAndTakeModel> models = shopCommonMapper.getTakeItemModel();
        ErpWarehouseProducts erpWarehouseProducts = null;
        for (ShopOrderItemAndTakeModel model : models) {
            List<ErpWarehouseProducts> erpWarehouseProductsList = erpWarehouseProductsService.getByProductInfoStatusAndType(
                    model.getWarehouseId(), model.getProductId(), model.getProductSkuId(), WarehouseProductsStatusEnum.LOCKED.getCode(), WarehouseProductTypeEnum.COMMON.getCode());
            if (erpWarehouseProductsList.size() < model.getTakeCount() || model.getTakeCount() < 1) {

                continue;
            }
            for (int i = 0; i < model.getTakeCount(); i++) {

                erpWarehouseProducts = erpWarehouseProductsList.get(i);
                erpWarehouseProducts.setStatus(WarehouseProductsStatusEnum.TO_OUT.getCode());
                erpWarehouseProducts.setLiquidationStatus(WarehouseProductsLiquidationStatusEnum.READY.getCode());
                erpWarehouseProducts.setSalesTime(model.getCreateTime());
                erpWarehouseProducts.setUpdateTime(now);
                erpWarehouseProductsService.updateById(erpWarehouseProducts);
                ShopOrderWarehouseProducts shopOrderWarehouseProducts = new ShopOrderWarehouseProducts();
                shopOrderWarehouseProducts.setWarehouseProductsId(erpWarehouseProducts.getId());
                shopOrderWarehouseProducts.setIsRefund(0);
                shopOrderWarehouseProducts.setOrderId(model.getOrderId());
                shopOrderWarehouseProducts.setOrderItemId(model.getOrderItemId());
                shopOrderWarehouseProductsService.save(shopOrderWarehouseProducts);
            }
            ErpInventory erpInventory = erpInventoryService.getInventory(erpWarehouseProducts.getWarehouseId(), erpWarehouseProducts.getProductId(), erpWarehouseProducts.getSkuStockId()).get(0);
            erpInventory.setSalesInventory(erpInventory.getSalesInventory() - model.getTakeCount());
            erpInventoryService.updateById(erpInventory);
        }
        System.out.println(JSON.toJSONString(models));
    }
}
