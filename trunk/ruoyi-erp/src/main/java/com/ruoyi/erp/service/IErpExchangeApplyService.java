package com.ruoyi.erp.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.erp.common.enums.CapitalPoolResultEnums;
import com.ruoyi.model.domain.ErpExchangeApply;
import com.ruoyi.model.ErpExchangeApplyModel;

import java.util.List;

/**
 * 计划换汇Service接口
 *
 * @author ruoyi
 * @date 2023-02-15
 */
public interface IErpExchangeApplyService extends IService<ErpExchangeApply> {

    List<ErpExchangeApplyModel> getListByQuery(ErpExchangeApplyModel model);

    CapitalPoolResultEnums doApprove(ErpExchangeApplyModel model);

    CapitalPoolResultEnums doAuditor(ErpExchangeApplyModel model);

    ErpExchangeApplyModel getDetailsById(Long id);

    Boolean doUploadPic(ErpExchangeApplyModel model);

    CapitalPoolResultEnums doCancel(ErpExchangeApplyModel model);
}
