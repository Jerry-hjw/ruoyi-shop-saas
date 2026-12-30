package com.ruoyi.erp.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.model.domain.ErpSupplierMonthlySettle;
import com.ruoyi.model.ErpSupplierMonthlySettleModel;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 【供应商月结清算】Service接口
 *
 * @author ruoyi
 * @date 2021-10-21
 */
public interface IErpSupplierMonthlySettleService extends IService<ErpSupplierMonthlySettle> {

    List<ErpSupplierMonthlySettle> getListByQueryForm(ErpSupplierMonthlySettle queryForm);

    List<ErpSupplierMonthlySettleModel> getErpSupplierMonthlySettleModelList(Long supplierId, Date beginTime, Date endTime);

    void approve(Long id);

    void reject(Long id);

    void reSettle(Long id);

    BigDecimal getSalePrice(Long orderId, Long productId, Long skuId);

}
