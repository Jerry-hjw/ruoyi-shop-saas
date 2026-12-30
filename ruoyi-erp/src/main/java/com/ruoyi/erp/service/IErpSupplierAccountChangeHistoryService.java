package com.ruoyi.erp.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.model.domain.ErpSupplierAccountChangeHistory;
import com.ruoyi.model.ErpSupplierAccountChangeHistoryModel;

import java.util.List;

/**
 * 【供应商账号流水】Service接口
 *
 * @author ruoyi
 * @date 2021-09-16
 */
public interface IErpSupplierAccountChangeHistoryService extends IService<ErpSupplierAccountChangeHistory> {

    List<ErpSupplierAccountChangeHistoryModel> getSupplierAccountChangeHistoryList(ErpSupplierAccountChangeHistoryModel supplierAccountChangeHistoryModel);
}
