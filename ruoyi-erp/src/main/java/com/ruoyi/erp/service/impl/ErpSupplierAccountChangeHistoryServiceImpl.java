package com.ruoyi.erp.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.model.domain.ErpSupplierAccountChangeHistory;
import com.ruoyi.erp.mapper.ErpSupplierAccountChangeHistoryMapper;
import com.ruoyi.model.ErpSupplierAccountChangeHistoryModel;
import com.ruoyi.erp.service.IErpSupplierAccountChangeHistoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 【供应商账户流水】Service业务层处理
 *
 * @author ruoyi
 * @date 2021-09-16
 */
@Service
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class ErpSupplierAccountChangeHistoryServiceImpl extends ServiceImpl<ErpSupplierAccountChangeHistoryMapper, ErpSupplierAccountChangeHistory> implements IErpSupplierAccountChangeHistoryService {

    private final ErpSupplierAccountChangeHistoryMapper supplierAccountChangeHistoryMapper;

    @Override
    public List<ErpSupplierAccountChangeHistoryModel> getSupplierAccountChangeHistoryList(ErpSupplierAccountChangeHistoryModel supplierAccountChangeHistoryModel) {
        return supplierAccountChangeHistoryMapper.getSupplierAccountChangeHistoryList(supplierAccountChangeHistoryModel);
    }
}
