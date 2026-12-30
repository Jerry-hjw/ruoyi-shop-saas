package com.ruoyi.erp.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.erp.mapper.ErpShopDomesticWarehouseMapper;
import com.ruoyi.erp.service.IErpShopDomesticWarehouseService;
import com.ruoyi.model.domain.ErpShopDomesticWarehouse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Service
public class ErpShopDomesticWarehouseServiceImpl extends ServiceImpl<ErpShopDomesticWarehouseMapper, ErpShopDomesticWarehouse> implements IErpShopDomesticWarehouseService {

    @Override
    public ErpShopDomesticWarehouse getOneByProductId(Long productId) {
        LambdaQueryWrapper<ErpShopDomesticWarehouse> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ErpShopDomesticWarehouse::getProductId, productId);
        return this.getOne(queryWrapper);
    }
}
