package com.ruoyi.erp.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.erp.mapper.ErpShopBondedWarehouseMapper;
import com.ruoyi.erp.service.IErpShopBondedWarehouseService;
import com.ruoyi.model.domain.ErpShopBondedWarehouse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Service
public class ErpShopBondedWarehouseServiceImpl extends ServiceImpl<ErpShopBondedWarehouseMapper, ErpShopBondedWarehouse> implements IErpShopBondedWarehouseService {

    @Override
    public ErpShopBondedWarehouse getOneByProductId(Long productId) {
        LambdaQueryWrapper<ErpShopBondedWarehouse> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ErpShopBondedWarehouse::getProductId, productId);
        return this.getOne(queryWrapper);
    }
}