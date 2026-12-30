package com.ruoyi.erp.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.model.domain.ErpSupplierMonthlySettleDetail;
import com.ruoyi.model.ErpSupplierMonthlySettleDetailModel;

import java.util.List;

/**
 * 【请填写功能名称】Service接口
 *
 * @author ruoyi
 * @date 2021-10-22
 */
public interface IErpSupplierMonthlySettleDetailService extends IService<ErpSupplierMonthlySettleDetail> {

    List<ErpSupplierMonthlySettleDetailModel> getModelList(Long settleId, Integer settleMonth);

}
