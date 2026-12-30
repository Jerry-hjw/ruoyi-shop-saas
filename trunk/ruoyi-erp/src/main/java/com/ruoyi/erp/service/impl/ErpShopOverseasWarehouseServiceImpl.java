package com.ruoyi.erp.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.erp.mapper.ErpShopOverseasWarehouseMapper;
import com.ruoyi.erp.service.IErpShopOverseasWarehouseService;
import com.ruoyi.model.domain.ErpShopOverseasWarehouse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Service
public class ErpShopOverseasWarehouseServiceImpl extends ServiceImpl<ErpShopOverseasWarehouseMapper, ErpShopOverseasWarehouse> implements IErpShopOverseasWarehouseService {

    @Override
    public ErpShopOverseasWarehouse getOneByProductId(Long productId) {
        LambdaQueryWrapper<ErpShopOverseasWarehouse> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ErpShopOverseasWarehouse::getProductId, productId);
        return this.getOne(queryWrapper);
    }
}
