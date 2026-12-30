package com.ruoyi.erp.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.model.domain.ErpInventoryWarehouseType;
import com.ruoyi.erp.mapper.ErpInventoryWarehouseTypeMapper;
import com.ruoyi.model.InventoryWarehouseTypeProductModel;
import com.ruoyi.erp.service.IErpInventoryWarehouseTypeService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * InventoryWarehouseTypeService业务层处理
 *
 * @author ruoyi
 * @date 2021-05-07
 */
@Service
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class ErpInventoryWarehouseTypeServiceImpl
        extends ServiceImpl<ErpInventoryWarehouseTypeMapper, ErpInventoryWarehouseType>
        implements IErpInventoryWarehouseTypeService {

    private final ErpInventoryWarehouseTypeMapper erpInventoryWarehouseTypeMapper;

    @Override
    public List<ErpInventoryWarehouseType> getInventoryWarehouseType(Integer warehouseType, Long productId, Long skuStockId) {
        return erpInventoryWarehouseTypeMapper.getInventoryWarehouseType(warehouseType, productId, skuStockId);
    }

    @Override
    public Map<String, Object> findInventoryWarehouseTypeProduct(
            InventoryWarehouseTypeProductModel productModel) {
        productModel.setPageNum(
                productModel.getPageNum() <= 1 ? 0 : ((productModel.getPageNum() - 1) * productModel.getPageSize()));

        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("list", erpInventoryWarehouseTypeMapper.selectInventoryWarehouseTypeProduct(productModel));
        resultMap.put("total", erpInventoryWarehouseTypeMapper.getRowNumInventoryWarehouseType(productModel));
        return resultMap;
    }

    @Override
    public ErpInventoryWarehouseType getOne(Integer warehouseType, Long productId, Long skuStockId) {
        LambdaQueryWrapper<ErpInventoryWarehouseType> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ErpInventoryWarehouseType::getWarehouseType, warehouseType);
        queryWrapper.eq(ErpInventoryWarehouseType::getProductId, productId);
        if (skuStockId != null) {
            queryWrapper.eq(ErpInventoryWarehouseType::getSkuStockId, skuStockId);
        }
        return this.getOne(queryWrapper);
    }

    @Override
    public Map<String, Object> findInventoryWarehouseType(InventoryWarehouseTypeProductModel productModel) {
        productModel.setPageNum(
                productModel.getPageNum() <= 1 ? 0 : ((productModel.getPageNum() - 1) * productModel.getPageSize()));

        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("list", erpInventoryWarehouseTypeMapper.getInventoryWarehouseTypeByPage(productModel));
        resultMap.put("total", erpInventoryWarehouseTypeMapper.getRowNumInventoryWarehouseType(productModel));
        return resultMap;
    }

}
