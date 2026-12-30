package com.ruoyi.erp.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.erp.common.enums.CapitalPoolResultEnums;
import com.ruoyi.model.domain.ErpCapitalTransfer;
import com.ruoyi.model.ErpCapitalTransferModel;

import java.util.List;

/**
 * 资金池：转账Service接口
 *
 * @author ruoyi
 * @date 2023-02-15
 */
public interface IErpCapitalTransferService extends IService<ErpCapitalTransfer> {

    List<ErpCapitalTransferModel> getListByQuery(ErpCapitalTransferModel model);

    CapitalPoolResultEnums doApprove(ErpCapitalTransferModel erpCapitalDW);

    CapitalPoolResultEnums doAuditor(ErpCapitalTransferModel erpCapitalDW);

    ErpCapitalTransferModel getDetailsById(Long id);

    Boolean doUploadPic(ErpCapitalTransferModel model);

    CapitalPoolResultEnums doCancel(ErpCapitalTransferModel model);
}
