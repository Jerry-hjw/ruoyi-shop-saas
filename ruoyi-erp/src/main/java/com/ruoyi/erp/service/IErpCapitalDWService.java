package com.ruoyi.erp.service;


import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.erp.common.enums.CapitalPoolResultEnums;
import com.ruoyi.model.domain.ErpCapitalDW;
import com.ruoyi.model.ErpCapitalDWModel;
import com.ruoyi.model.ErpCapitalOutlayModel;

import java.math.BigDecimal;
import java.util.List;

/**
 * 资金池：存款/提现單Service接口
 *
 * @author ruoyi
 * @date 2023-02-15
 */
public interface IErpCapitalDWService extends IService<ErpCapitalDW> {

    List<ErpCapitalDWModel> getListByQuery(ErpCapitalDWModel erpCapitalDW);

    CapitalPoolResultEnums doApprove(ErpCapitalDWModel erpCapitalDWModel);

    CapitalPoolResultEnums doAuditor(ErpCapitalDWModel erpCapitalDWModel);

    ErpCapitalDWModel getDetailsById(Long id);

    Boolean doUploadPic(ErpCapitalDWModel erpCapitalDW);

    CapitalPoolResultEnums doCancel(ErpCapitalDWModel erpCapitalDW);

    List<ErpCapitalOutlayModel> getListOutlay(ErpCapitalDWModel erpCapitalDW);

    boolean autoDeposit(String shopOrderSn, Long userId, Long accountId,  BigDecimal amount,String transferCertificate);

}
