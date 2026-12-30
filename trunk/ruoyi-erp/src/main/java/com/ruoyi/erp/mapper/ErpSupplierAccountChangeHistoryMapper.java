package com.ruoyi.erp.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.model.domain.ErpSupplierAccountChangeHistory;
import com.ruoyi.model.ErpSupplierAccountChangeHistoryModel;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 【供应商账号流水】Mapper接口
 *
 * @author ruoyi
 * @date 2021-09-16
 */
public interface ErpSupplierAccountChangeHistoryMapper extends BaseMapper<ErpSupplierAccountChangeHistory> {

    List<ErpSupplierAccountChangeHistoryModel> getSupplierAccountChangeHistoryList(@Param("model") ErpSupplierAccountChangeHistoryModel supplierAccountChangeHistoryModel);
}
