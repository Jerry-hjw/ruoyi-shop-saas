package com.ruoyi.erp.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.model.domain.ErpCapitalTransfer;
import com.ruoyi.model.ErpCapitalTransferModel;

import java.util.List;

/**
 * 资金池：转账Mapper接口
 *
 * @author ruoyi
 * @date 2023-02-15
 */
public interface ErpCapitalTransferMapper extends BaseMapper<ErpCapitalTransfer> {


    List<ErpCapitalTransferModel> getList(ErpCapitalTransferModel model);

    ErpCapitalTransferModel getDetails(Long id);
}
