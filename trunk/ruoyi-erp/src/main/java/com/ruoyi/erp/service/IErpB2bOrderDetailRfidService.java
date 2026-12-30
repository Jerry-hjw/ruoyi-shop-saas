package com.ruoyi.erp.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.model.domain.ErpB2bOrderDetailRfid;

import java.util.List;

/**
 * 【内部销售单详情商品rfid】Service接口
 *
 * @author ruoyi
 * @date 2021-09-26
 */
public interface IErpB2bOrderDetailRfidService extends IService<ErpB2bOrderDetailRfid> {

    ErpB2bOrderDetailRfid getByWarehouseProductsId(Long warehouseProductsId);

    List<String> getRfidListById (Long orderId);

    List<ErpB2bOrderDetailRfid> getListById (Long orderId);

    ErpB2bOrderDetailRfid getOnGoingByRfid(Long wpi);

}
