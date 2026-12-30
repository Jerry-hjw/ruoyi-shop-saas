package com.ruoyi.shop.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.erp.controller.ErpInventoryController;
import com.ruoyi.model.domain.ErpInventory;
import com.ruoyi.erp.service.IErpInventoryService;
import com.ruoyi.shop.service.IShopOrderWarehouseProductsService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * secondkillActivityController
 *
 * @author ruoyi
 * @date 2020-12-14
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/shop/common")
public class ShopCommonController extends BaseController {

//    private final ShopCommonMapper shopCommonMapper;

    private final IShopOrderWarehouseProductsService shopOrderWarehouseProductsService;

//    private final IErpWarehouseProductsService erpWarehouseProductsService;

    private final IErpInventoryService erpInventoryService;

    private final ErpInventoryController erpInventoryController;

    @GetMapping("/setOrderWarehouse")
    public void setOrderWarehouse()
    {
        shopOrderWarehouseProductsService.setOrderWarehouse();
    }

    @GetMapping("/setSaleStock")
    public void setSaleStock()
    {
        LambdaQueryWrapper<ErpInventory> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.gt(ErpInventory::getStockQuantity,0);
        List<ErpInventory> erpInventoryList = erpInventoryService.list(queryWrapper);
        for(ErpInventory erpInventory:erpInventoryList){
            erpInventoryController.saveSalesInventory(erpInventory.getId(),erpInventory.getStockQuantity());
        }
    }

}
