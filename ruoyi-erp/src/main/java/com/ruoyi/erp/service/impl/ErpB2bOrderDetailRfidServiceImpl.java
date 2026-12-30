package com.ruoyi.erp.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.model.domain.ErpB2bOrderDetailRfid;
import com.ruoyi.erp.mapper.ErpB2bOrderDetailRfidMapper;
import com.ruoyi.erp.service.IErpB2bOrderDetailRfidService;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * 【内部销售单详情商品rfid】Service业务层处理
 *
 * @author ruoyi
 * @date 2021-09-26
 */
@Service
public class ErpB2bOrderDetailRfidServiceImpl extends ServiceImpl<ErpB2bOrderDetailRfidMapper, ErpB2bOrderDetailRfid> implements IErpB2bOrderDetailRfidService {

    @Override
    public ErpB2bOrderDetailRfid getByWarehouseProductsId(Long warehouseProductsId) {
        LambdaQueryWrapper<ErpB2bOrderDetailRfid> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ErpB2bOrderDetailRfid::getWarehouseProductId, warehouseProductsId);
        return this.getOne(queryWrapper);
    }

    @Override
    public List<String> getRfidListById(Long orderId) {
        LambdaQueryWrapper<ErpB2bOrderDetailRfid> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ErpB2bOrderDetailRfid::getB2bOrderId, orderId);
        List<String> rfids = new ArrayList<>();
        for (ErpB2bOrderDetailRfid rfid : this.list(queryWrapper)){
            rfids.add(rfid.getRfid());
        }
        return rfids;
    }

    @Override
    public List<ErpB2bOrderDetailRfid> getListById(Long orderId) {
        LambdaQueryWrapper<ErpB2bOrderDetailRfid> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ErpB2bOrderDetailRfid::getB2bOrderId, orderId);
        return list(queryWrapper);
    }

    @Override
    public ErpB2bOrderDetailRfid getOnGoingByRfid(Long wpi) {
        return this.baseMapper.getOnGoingByRfid(wpi);
    }

}
