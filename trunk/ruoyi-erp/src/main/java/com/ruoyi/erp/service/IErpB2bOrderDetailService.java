package com.ruoyi.erp.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.model.B2bOrderDetailModel;
import com.ruoyi.model.B2bOrderDetailRfidModel;
import com.ruoyi.model.B2bOrderModel;
import com.ruoyi.model.InnerSaleProductModel;
import com.ruoyi.model.domain.ErpB2bOrderDetail;

import java.util.List;

/**
 * 【内部销售单详情】Service接口
 *
 * @author ruoyi
 * @date 2021-09-22
 */
public interface IErpB2bOrderDetailService extends IService<ErpB2bOrderDetail> {

    List<B2bOrderDetailModel> getErpB2bOrderDetail(Long id);

    List<B2bOrderDetailRfidModel> getDetailRfidListByErpB2bOrderId(Long id);

    List<ErpB2bOrderDetail> getListById(Long orderId);

}
