package com.ruoyi.erp.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.erp.common.enums.CapitalPoolResultEnums;
import com.ruoyi.erp.common.enums.CapitalPoolSourceTypeEnums;
import com.ruoyi.erp.common.enums.ErpExchangeApplyStatusEnums;
import com.ruoyi.model.domain.ErpExchangeApply;
import com.ruoyi.erp.mapper.ErpExchangeApplyMapper;
import com.ruoyi.model.ErpExchangeApplyModel;
import com.ruoyi.erp.service.IErpCapitalPoolService;
import com.ruoyi.erp.service.IErpExchangeApplyService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

/**
 * 计划换汇Service业务层处理
 *
 * @author ruoyi
 * @date 2023-02-15
 */
@Service
public class ErpExchangeApplyServiceImpl extends ServiceImpl<ErpExchangeApplyMapper, ErpExchangeApply> implements IErpExchangeApplyService {
    protected final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    private IErpCapitalPoolService erpCapitalPoolService;
    @Override
    public List<ErpExchangeApplyModel> getListByQuery(ErpExchangeApplyModel model) {
        return baseMapper.getList(model);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CapitalPoolResultEnums doApprove(ErpExchangeApplyModel model) {
        CapitalPoolResultEnums result=null;
        ErpExchangeApply erpExchangeApply = getById(model.getId());
        if (!erpExchangeApply.getStatus().equals(ErpExchangeApplyStatusEnums.PENDING_APPROVAL.getCode())) {
            throw  new RuntimeException("状态不是待审批，请检查！");
        }
        erpExchangeApply.setApproveTime(new Date());
        erpExchangeApply.setApprover(model.getApprover());
        if (model.getApproveStatus() == 2) {
            erpExchangeApply.setRejectReason(model.getRejectReason());
            erpExchangeApply.setStatus(ErpExchangeApplyStatusEnums.REJECTED.getCode());
        } else {
            erpExchangeApply.setStatus(ErpExchangeApplyStatusEnums.TO_UPLOAD.getCode());
            result= erpCapitalPoolService.FreezeAmount(erpExchangeApply.getFromAccountId(),erpExchangeApply.getPlanExchangeAmountFrom(),
                    CapitalPoolSourceTypeEnums.EXCAHNGE,erpExchangeApply.getId());
        }
        if (result==null || result==CapitalPoolResultEnums.SUCCESS){
            if (updateById(erpExchangeApply)){
                result=CapitalPoolResultEnums.SUCCESS;
            }else{
                result= CapitalPoolResultEnums.FAILED;
            }
        }
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CapitalPoolResultEnums doAuditor(ErpExchangeApplyModel model) {
        CapitalPoolResultEnums result;
        ErpExchangeApply erpExchangeApply = getById(model.getId());
        if (!erpExchangeApply.getStatus().equals(ErpExchangeApplyStatusEnums.TO_REVIEWED.getCode())) {
            throw  new RuntimeException("状态不是待复核，请检查！");
        }
        //TODO amountFrom
//        BigDecimal amountFrom= erpExchangeApply.getExchangeAmountTo().divide(erpExchangeApply.getExchangeRate(),6, RoundingMode.HALF_UP);
//        erpExchangeApply.setExchangeAmountFrom(amountFrom);
        erpExchangeApply.setAuditor(model.getAuditor());
        erpExchangeApply.setAuditTime(new Date());
        erpExchangeApply.setStatus(ErpExchangeApplyStatusEnums.COMPLETE.getCode());
        result= erpCapitalPoolService.Exchange(erpExchangeApply);
        if (result==CapitalPoolResultEnums.SUCCESS){
            if (!updateById(erpExchangeApply)){
                result= CapitalPoolResultEnums.FAILED;
            }
        }
        return result;
    }

    @Override
    public ErpExchangeApplyModel getDetailsById(Long id) {
        return baseMapper.getDetails(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean doUploadPic(ErpExchangeApplyModel model) {
        ErpExchangeApply erpExchangeApply = getById(model.getId());
        if (!erpExchangeApply.getStatus().equals(ErpExchangeApplyStatusEnums.TO_UPLOAD.getCode())) {
            throw  new RuntimeException("状态不是待上传凭证，请检查！");
        }
        erpExchangeApply.setExchangeCertificate(model.getExchangeCertificate());
        erpExchangeApply.setExchangeOperater(model.getExchangeOperater());
        erpExchangeApply.setExchangeTime(new Date());
        erpExchangeApply.setExchangeRateHkd(model.getExchangeRateHkd());
        erpExchangeApply.setExchangeRate(model.getExchangeRate());
        erpExchangeApply.setExchangeAmountFrom(model.getExchangeAmountFrom());
        erpExchangeApply.setExchangeAmountTo(model.getExchangeAmountTo());
        erpExchangeApply.setStatus(ErpExchangeApplyStatusEnums.TO_REVIEWED.getCode());
        return updateById(erpExchangeApply);
    }

    @Override
    public CapitalPoolResultEnums doCancel(ErpExchangeApplyModel model) {
        CapitalPoolResultEnums result;
        ErpExchangeApply erpExchangeApply = getById(model.getId());
        if (!erpExchangeApply.getStatus().equals(ErpExchangeApplyStatusEnums.TO_UPLOAD.getCode())
                && !erpExchangeApply.getStatus().equals(ErpExchangeApplyStatusEnums.TO_REVIEWED.getCode())) {
            throw  new RuntimeException("当前状态不可以中止，请检查！");
        }
        erpExchangeApply.setStatus(ErpExchangeApplyStatusEnums.CANCEL.getCode());
        result= erpCapitalPoolService.UnfreezeAmount(erpExchangeApply.getFromAccountId(),erpExchangeApply.getPlanExchangeAmountFrom(),
                CapitalPoolSourceTypeEnums.EXCAHNGE,erpExchangeApply.getId());
        if (result==CapitalPoolResultEnums.SUCCESS){
            if (updateById(erpExchangeApply)){
                result=CapitalPoolResultEnums.SUCCESS;
            }else{
                result= CapitalPoolResultEnums.FAILED;
            }
        }
        return result;
    }


}
