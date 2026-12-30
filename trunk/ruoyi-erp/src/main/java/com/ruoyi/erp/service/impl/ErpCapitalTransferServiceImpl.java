package com.ruoyi.erp.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.erp.common.enums.CapitalPoolResultEnums;
import com.ruoyi.erp.common.enums.CapitalPoolSourceTypeEnums;
import com.ruoyi.erp.common.enums.ErpCapitalTransferStatusEnums;
import com.ruoyi.model.domain.ErpCapitalTransfer;
import com.ruoyi.erp.mapper.ErpCapitalTransferMapper;
import com.ruoyi.model.ErpCapitalTransferModel;
import com.ruoyi.erp.service.IErpCapitalPoolService;
import com.ruoyi.erp.service.IErpCapitalTransferService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

/**
 * 资金池：转账Service业务层处理
 *
 * @author ruoyi
 * @date 2023-02-15
 */
@Service
public class ErpCapitalTransferServiceImpl extends ServiceImpl<ErpCapitalTransferMapper, ErpCapitalTransfer> implements IErpCapitalTransferService {

    @Autowired
    private IErpCapitalPoolService erpCapitalPoolService;

    @Override
    public List<ErpCapitalTransferModel> getListByQuery(ErpCapitalTransferModel model) {
        return baseMapper.getList(model);
    }

    @Override
    @Transactional(rollbackFor = RuntimeException.class)
    public CapitalPoolResultEnums doApprove(ErpCapitalTransferModel model) {
        CapitalPoolResultEnums result = null;

        ErpCapitalTransfer erpCapitalTransfer = getById(model.getId());
        if (!erpCapitalTransfer.getStatus().equals(ErpCapitalTransferStatusEnums.PENDING_APPROVAL.getCode())) {
            throw new RuntimeException("状态不是待审批，请检查！");
        }
        erpCapitalTransfer.setApprover(model.getApprover());
        erpCapitalTransfer.setApproveTime(new Date());
        if (model.getApproveStatus() == 2) {
            erpCapitalTransfer.setRejectReason(model.getRejectReason());
            erpCapitalTransfer.setStatus(ErpCapitalTransferStatusEnums.REJECTED.getCode());
        } else {
            erpCapitalTransfer.setStatus(ErpCapitalTransferStatusEnums.TO_UPLOAD.getCode());
            result = erpCapitalPoolService.FreezeAmount(erpCapitalTransfer.getFromAccountId(), erpCapitalTransfer.getTranferAmount(),
                    CapitalPoolSourceTypeEnums.TRANSFER, erpCapitalTransfer.getId());
        }
        if (result == null || result == CapitalPoolResultEnums.SUCCESS) {
            if (updateById(erpCapitalTransfer)) {
                result = CapitalPoolResultEnums.SUCCESS;
            } else {
                result = CapitalPoolResultEnums.FAILED;
            }
        }
        return result;
    }

    @Override
    @Transactional(rollbackFor = RuntimeException.class)
    public CapitalPoolResultEnums doAuditor(ErpCapitalTransferModel model) {
        CapitalPoolResultEnums result;

        ErpCapitalTransfer erpCapitalTransfer = getById(model.getId());
        if (!erpCapitalTransfer.getStatus().equals(ErpCapitalTransferStatusEnums.TO_REVIEWED.getCode())) {
            throw new RuntimeException("状态不是待复核，请检查！");
        }
        erpCapitalTransfer.setAuditor(model.getAuditor());
        erpCapitalTransfer.setAuditTime(new Date());
        erpCapitalTransfer.setStatus(ErpCapitalTransferStatusEnums.COMPLETE.getCode());
        result = erpCapitalPoolService.transferPessimistic(erpCapitalTransfer);
        if (result == CapitalPoolResultEnums.SUCCESS) {
            if (!updateById(erpCapitalTransfer)) {
                result = CapitalPoolResultEnums.FAILED;
            }
        }
        return result;
    }

    @Override
    public ErpCapitalTransferModel getDetailsById(Long id) {
        return baseMapper.getDetails(id);
    }

    @Override
    public Boolean doUploadPic(ErpCapitalTransferModel model) {
        ErpCapitalTransfer erpCapitalTransfer = getById(model.getId());
        if (!erpCapitalTransfer.getStatus().equals(ErpCapitalTransferStatusEnums.TO_UPLOAD.getCode())) {
            throw new RuntimeException("状态不是待上传凭证，请检查！");
        }
        erpCapitalTransfer.setTransferCertificate(model.getTransferCertificate());
        erpCapitalTransfer.setStatus(ErpCapitalTransferStatusEnums.TO_REVIEWED.getCode());
        erpCapitalTransfer.setExecutor(model.getExecutor());
        erpCapitalTransfer.setExecutionTime(new Date());
        return updateById(erpCapitalTransfer);
    }

    @Override
    public CapitalPoolResultEnums doCancel(ErpCapitalTransferModel model) {
        CapitalPoolResultEnums result;
        ErpCapitalTransfer erpCapitalTransfer = getById(model.getId());
        if (!erpCapitalTransfer.getStatus().equals(ErpCapitalTransferStatusEnums.TO_UPLOAD.getCode())
                && !erpCapitalTransfer.getStatus().equals(ErpCapitalTransferStatusEnums.TO_REVIEWED.getCode())) {
            throw new RuntimeException("当前状态不可以中止，请检查！");
        }
        erpCapitalTransfer.setStatus(ErpCapitalTransferStatusEnums.CANCEL.getCode());
        result = erpCapitalPoolService.UnfreezeAmount(erpCapitalTransfer.getFromAccountId(), erpCapitalTransfer.getTranferAmount(),
                CapitalPoolSourceTypeEnums.TRANSFER, erpCapitalTransfer.getId());


        if (result == CapitalPoolResultEnums.SUCCESS) {
            if (!updateById(erpCapitalTransfer)) {
                result = CapitalPoolResultEnums.FAILED;
            }
        }
        return result;
    }
}
