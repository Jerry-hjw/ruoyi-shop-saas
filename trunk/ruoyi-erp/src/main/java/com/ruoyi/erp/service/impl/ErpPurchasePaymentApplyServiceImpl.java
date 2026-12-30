package com.ruoyi.erp.service.impl;


import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.erp.common.enums.CapitalPoolResultEnums;
import com.ruoyi.erp.common.enums.CapitalPoolSourceTypeEnums;
import com.ruoyi.erp.common.enums.ErpPurchasePaymentApplyStatusEnums;
import com.ruoyi.model.domain.ErpCapitalPool;
import com.ruoyi.model.domain.ErpPurchasePaymentApply;
import com.ruoyi.erp.mapper.ErpPurchasePaymentApplyMapper;
import com.ruoyi.model.ErpPurchasePaymentApplyModel;
import com.ruoyi.erp.service.IErpCapitalPoolService;
import com.ruoyi.erp.service.IErpPurchasePaymentApplyService;
import com.ruoyi.erp.service.IErpPurchasePaymentPlanService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 采购支付Service业务层处理
 *
 * @author ruoyi
 * @date 2023-02-15
 */
@Service
public class ErpPurchasePaymentApplyServiceImpl extends ServiceImpl<ErpPurchasePaymentApplyMapper, ErpPurchasePaymentApply> implements IErpPurchasePaymentApplyService {

    @Autowired
    private IErpCapitalPoolService erpCapitalPoolService;

    @Autowired
    private IErpPurchasePaymentPlanService erpPurchasePaymentPlanService;

    @Value("${common.platformCurrency:HKD}")
    protected String platformCurrency;
    @Override
    public List<ErpPurchasePaymentApplyModel> getListByQuery(ErpPurchasePaymentApplyModel query) {

        return baseMapper.getListByQuery(query);
    }

    @Override
    public List<ErpPurchasePaymentApply> getListByPlanID(Long PlanID) {
        LambdaQueryWrapper<ErpPurchasePaymentApply> lqw = new LambdaQueryWrapper<>();
        lqw.eq(ErpPurchasePaymentApply::getPaymentPlanId, PlanID);
        lqw.eq(ErpPurchasePaymentApply::getStatus, ErpPurchasePaymentApplyStatusEnums.COMPLETE.getCode());
        return list(lqw);
    }

    @Override
    public ErpPurchasePaymentApplyModel getPaymentApplyDetails(Long id) {
        return baseMapper.getDetailsById(id);
    }




    @Override
    @Transactional(rollbackFor = RuntimeException.class)
    public boolean doAuditor(Long applyId,Long auditorId) {
        boolean result;
        ErpPurchasePaymentApply erpPurchasePaymentApply = getById(applyId);
        if (!erpPurchasePaymentApply.getStatus().equals(ErpPurchasePaymentApplyStatusEnums.TO_REVIEWED.getCode())) {
            throw  new RuntimeException("状态不是待复核，请检查！");
        }
        erpPurchasePaymentApply.setAuditor(auditorId);
        erpPurchasePaymentApply.setAuditTime(new Date());
        erpPurchasePaymentApply.setStatus(ErpPurchasePaymentApplyStatusEnums.COMPLETE.getCode());
        CapitalPoolResultEnums CapitalPoolResult = erpCapitalPoolService.Remittance(erpPurchasePaymentApply);
        if (CapitalPoolResult==CapitalPoolResultEnums.SUCCESS){

            BigDecimal exchangeRate = BigDecimal.ONE;
            BigDecimal amountHkd = erpPurchasePaymentApply.getPayAmount();
            if (!erpPurchasePaymentApply.getCurrency().equals(platformCurrency)) {
                exchangeRate = erpPurchasePaymentApply.getExchangeRate();
                amountHkd = erpPurchasePaymentApply.getAmountHkd();
            }
            erpPurchasePaymentPlanService.payAmountFinish(erpPurchasePaymentApply.getPaymentPlanId(),erpPurchasePaymentApply.getCurrency(),
                    erpPurchasePaymentApply.getPayAmount(), exchangeRate,amountHkd);
            result =updateById(erpPurchasePaymentApply);
        } else{
            result=false;
        }
        return result;
    }

    @Override
    @Transactional(rollbackFor = RuntimeException.class)
    public boolean doApprove(ErpPurchasePaymentApplyModel model) {
        boolean result=true;
        ErpPurchasePaymentApply erpPurchasePaymentApply = getById(model.getId());
        if (!erpPurchasePaymentApply.getStatus().equals(ErpPurchasePaymentApplyStatusEnums.PENDING_APPROVAL.getCode())) {
            throw  new RuntimeException("状态不是待审批，请检查！");
        }
        ErpCapitalPool pool = erpCapitalPoolService.getById(erpPurchasePaymentApply.getCapitalPoolId());

        if (erpPurchasePaymentApply.getPayAmount().compareTo(pool.getBalance())>0) {
            throw  new RuntimeException(pool.getAccountName()+"账户可用余额不足");
        }
        erpPurchasePaymentApply.setApproveTime(new Date());
        erpPurchasePaymentApply.setApprover(model.getApprover());
        if (model.getApproveStatus() == 2) {
            erpPurchasePaymentApply.setRejectReason(model.getRejectReason());
            erpPurchasePaymentApply.setStatus(ErpPurchasePaymentApplyStatusEnums.REJECTED.getCode());
        } else {
            erpPurchasePaymentApply.setStatus(ErpPurchasePaymentApplyStatusEnums.TO_UPLOAD.getCode());
            BigDecimal exchangeRate = erpCapitalPoolService.FreezeAmountReturnRate(erpPurchasePaymentApply.getCapitalPoolId(), erpPurchasePaymentApply.getPayAmount(),
                                      CapitalPoolSourceTypeEnums.REMITTANCE, model.getId());
            //对于币种不是港币的需要对字段amountHkd进行赋值
            if (!erpPurchasePaymentApply.getCurrency().equals(platformCurrency)) {
                erpPurchasePaymentApply.setAmountHkd(erpPurchasePaymentApply.getPayAmount().multiply(exchangeRate));
            }

            if (exchangeRate!=null){
                erpPurchasePaymentApply.setExchangeRate(exchangeRate);
            } else{
                result=false;
            }
        }
        if (result){
            if (model.getApproveStatus() != 2) {
                erpPurchasePaymentPlanService.applyPayAmount(erpPurchasePaymentApply.getPaymentPlanId(),erpPurchasePaymentApply.getPayAmount());
            }
            result=updateById(erpPurchasePaymentApply);
        }
        return result;
    }


    @Override
    public Boolean doUploadPic(ErpPurchasePaymentApplyModel model) {
        ErpPurchasePaymentApply erpPurchasePaymentApply = getById(model.getId());
        if (!erpPurchasePaymentApply.getStatus().equals(ErpPurchasePaymentApplyStatusEnums.TO_UPLOAD.getCode())) {
            throw  new RuntimeException("当前状态不可以上传付款凭证，请检查！");
        }
        erpPurchasePaymentApply.setPayCertificate(model.getPayCertificate());
        erpPurchasePaymentApply.setPayer(model.getPayer());
        erpPurchasePaymentApply.setPaymentTime(new Date());
        erpPurchasePaymentApply.setFee(model.getFee());
        erpPurchasePaymentApply.setStatus(ErpPurchasePaymentApplyStatusEnums.TO_REVIEWED.getCode());
        return updateById(erpPurchasePaymentApply);
    }

    @Override
    public CapitalPoolResultEnums doCancel(ErpPurchasePaymentApplyModel model) {
        CapitalPoolResultEnums result;
        ErpPurchasePaymentApply erpPurchasePaymentApply = getById(model.getId());
        if (!erpPurchasePaymentApply.getStatus().equals(ErpPurchasePaymentApplyStatusEnums.TO_UPLOAD.getCode())
                && !erpPurchasePaymentApply.getStatus().equals(ErpPurchasePaymentApplyStatusEnums.TO_REVIEWED.getCode())) {
            throw  new RuntimeException("当前状态不可以中止，请检查！");
        }
        erpPurchasePaymentApply.setStatus(ErpPurchasePaymentApplyStatusEnums.CANCEL.getCode());
        result = erpCapitalPoolService.UnfreezeAmount(erpPurchasePaymentApply.getCapitalPoolId(), erpPurchasePaymentApply.getPayAmount(),
                CapitalPoolSourceTypeEnums.REMITTANCE, model.getId());
        if (result==CapitalPoolResultEnums.SUCCESS){
            erpPurchasePaymentPlanService.cancelPayAmount(erpPurchasePaymentApply.getPaymentPlanId(),erpPurchasePaymentApply.getPayAmount());
            result= updateById(erpPurchasePaymentApply)?CapitalPoolResultEnums.SUCCESS:CapitalPoolResultEnums.FAILED;
        }

        return result;
    }
}
