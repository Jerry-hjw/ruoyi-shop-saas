package com.ruoyi.erp.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.constant.Constants;
import com.ruoyi.erp.common.enums.CapitalPoolResultEnums;
import com.ruoyi.erp.common.enums.CapitalPoolSourceTypeEnums;
import com.ruoyi.erp.common.enums.ErpCapitalDwStatusEnums;
import com.ruoyi.model.domain.ErpCapitalDW;
import com.ruoyi.model.domain.ErpCapitalPool;
import com.ruoyi.erp.mapper.ErpCapitalDWMapper;
import com.ruoyi.model.ErpCapitalDWModel;
import com.ruoyi.model.ErpCapitalOutlayModel;
import com.ruoyi.erp.service.IErpCapitalDWService;
import com.ruoyi.erp.service.IErpCapitalPoolService;
import com.ruoyi.erp.util.ErpCommonUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * 资金池：存款/提现單Service业务层处理
 *
 * @author ruoyi
 * @date 2023-02-15
 */
@Service
public class ErpCapitalDWServiceImpl extends ServiceImpl<ErpCapitalDWMapper, ErpCapitalDW> implements IErpCapitalDWService {
    @Autowired
    private IErpCapitalPoolService erpCapitalPoolService;
    @Value("${common.platformCurrency:HKD}")
    protected String platformCurrency;
    @Value("${common.shopType:OVERSEA}")
    private String shopType;
    @Override
    public List<ErpCapitalDWModel> getListByQuery(ErpCapitalDWModel erpCapitalDW) {
        return baseMapper.getListByQuery(erpCapitalDW);
    }

    @Override
    @Transactional(rollbackFor = RuntimeException.class)
    public CapitalPoolResultEnums doApprove(ErpCapitalDWModel erpCapitalDWModel) {
        CapitalPoolResultEnums result=null;
        ErpCapitalDW erpCapitalDWObj = getById(erpCapitalDWModel.getId());
        if (!erpCapitalDWObj.getStatus().equals(ErpCapitalDwStatusEnums.PENDING_APPROVAL.getCode())) {
            throw  new RuntimeException("状态不是待审批，请检查！");
        }
        erpCapitalDWObj.setApproveTime(new Date());
        erpCapitalDWObj.setApprover(erpCapitalDWModel.getApprover());
        if (erpCapitalDWModel.getApproveStatus() == 2) {
            erpCapitalDWObj.setRejectReason(erpCapitalDWModel.getRejectReason());
            erpCapitalDWObj.setStatus(ErpCapitalDwStatusEnums.REJECTED.getCode());
        } else {
            erpCapitalDWObj.setStatus(ErpCapitalDwStatusEnums.TO_UPLOAD.getCode());
            if (erpCapitalDWObj.getAdjustType()==2){
                result= erpCapitalPoolService.FreezeAmount(erpCapitalDWObj.getAccountId(),erpCapitalDWObj.getAmount(),
                        CapitalPoolSourceTypeEnums.WITHDRAWL,erpCapitalDWObj.getId());

            }
        }
        if (erpCapitalDWObj.getAdjustType()==1 || (erpCapitalDWObj.getAdjustType()==2 &&(result==CapitalPoolResultEnums.SUCCESS)) ||erpCapitalDWModel.getApproveStatus() == 2){
            if (updateById(erpCapitalDWObj)){
                result=CapitalPoolResultEnums.SUCCESS;
            }else{
                result= CapitalPoolResultEnums.FAILED;
            }
        }
        return result;
    }

    @Override
    @Transactional(rollbackFor = RuntimeException.class)
    public CapitalPoolResultEnums doAuditor(ErpCapitalDWModel erpCapitalDWModel) {
        CapitalPoolResultEnums result;
        ErpCapitalDW erpCapitalDWObj = getById(erpCapitalDWModel.getId());
        if (!erpCapitalDWObj.getStatus().equals(ErpCapitalDwStatusEnums.TO_REVIEWED.getCode())) {
            throw  new RuntimeException("状态不是待复核，请检查！");
        }

        erpCapitalDWObj.setAuditTime(new Date());
        erpCapitalDWObj.setAuditor(erpCapitalDWModel.getAuditor());
        erpCapitalDWObj.setStatus(ErpCapitalDwStatusEnums.COMPLETE.getCode());
        if (erpCapitalDWObj.getAdjustType()==1){
            result= erpCapitalPoolService.deposite(erpCapitalDWObj);
        }else{
            result= erpCapitalPoolService.withdraw(erpCapitalDWObj);
        }

        if (result==CapitalPoolResultEnums.SUCCESS){
            if (!updateById(erpCapitalDWObj)){
                result= CapitalPoolResultEnums.FAILED;
            }
        }
        return result;
    }

    @Override
    public ErpCapitalDWModel getDetailsById(Long id) {

        return baseMapper.getDetails(id);
    }

    @Override
    public Boolean doUploadPic(ErpCapitalDWModel erpCapitalDW) {
        ErpCapitalDW item = getById(erpCapitalDW.getId());
        if (!item.getStatus().equals(ErpCapitalDwStatusEnums.TO_UPLOAD.getCode())) {
            throw  new RuntimeException("状态不是待上传凭证，请检查！");
        }
        item.setTransferCertificate(erpCapitalDW.getTransferCertificate());
        item.setStatus(ErpCapitalDwStatusEnums.TO_REVIEWED.getCode());
        item.setExecutor(erpCapitalDW.getExecutor());
        item.setExecutionTime(new Date());
        return updateById(item);
    }

    @Override
    @Transactional(rollbackFor = RuntimeException.class)
    public CapitalPoolResultEnums doCancel(ErpCapitalDWModel erpCapitalDWModel) {
        CapitalPoolResultEnums result=null;
        ErpCapitalDW erpCapitalDWObj = getById(erpCapitalDWModel.getId());
        if (!erpCapitalDWObj.getStatus().equals(ErpCapitalDwStatusEnums.TO_UPLOAD.getCode())
                && !erpCapitalDWObj.getStatus().equals(ErpCapitalDwStatusEnums.TO_REVIEWED.getCode())) {
            throw  new RuntimeException("当前状态不可以中止，请检查！");
        }
        erpCapitalDWObj.setStatus(ErpCapitalDwStatusEnums.CANCEL.getCode());
        if (erpCapitalDWObj.getAdjustType()==2){
            result= erpCapitalPoolService.UnfreezeAmount(erpCapitalDWObj.getAccountId(),erpCapitalDWObj.getAmount(),
                    CapitalPoolSourceTypeEnums.WITHDRAWL,erpCapitalDWObj.getId());
        }

        if (erpCapitalDWObj.getAdjustType()==1 || (erpCapitalDWObj.getAdjustType()==2 &&(result==CapitalPoolResultEnums.SUCCESS))){
            if (updateById(erpCapitalDWObj)){
                result=CapitalPoolResultEnums.SUCCESS;
            }else{
                result= CapitalPoolResultEnums.FAILED;
            }
        }
        return result;
    }

    @Override
    public List<ErpCapitalOutlayModel> getListOutlay(ErpCapitalDWModel erpCapitalDW) {
        return baseMapper.getListOutlay(erpCapitalDW);
    }

    @Override
    @Transactional(rollbackFor = RuntimeException.class)
    public boolean autoDeposit(String shopOrderSn, Long userId, Long accountId, BigDecimal amount,String transferCertificate) {
        boolean result=false;

        ErpCapitalPool erpCapitalPool= erpCapitalPoolService.getById(accountId);
        if (erpCapitalPool==null){
            throw new RuntimeException("资金池账户："+accountId+"不存在！");
        }
        boolean isVaildCurrency=true;
        if (!erpCapitalPool.getCurrency().equals(platformCurrency)){
            if (!shopType.equals(Constants.SHOP_TYPE_OVERSEA)&& erpCapitalPool.getCurrency().equals(ErpCommonUtil.MOP)) {
                isVaildCurrency=false;
            }
        }
        if (!isVaildCurrency){
            throw new RuntimeException("本平台的资金池不允许收："+erpCapitalPool.getCurrency());
        }
        Date dateNow=new Date();
        ErpCapitalDW erpCapitalDW=new ErpCapitalDW();
        erpCapitalDW.setCreator(userId);
        erpCapitalDW.setApprover(userId);
        erpCapitalDW.setAuditor(userId);
        erpCapitalDW.setExecutor(userId);
        erpCapitalDW.setCreateTime(dateNow);
        erpCapitalDW.setApproveTime(dateNow);
        erpCapitalDW.setAuditTime(dateNow);
        erpCapitalDW.setExecutionTime(dateNow);
        erpCapitalDW.setTransferCertificate(transferCertificate);
        erpCapitalDW.setStatus(ErpCapitalDwStatusEnums.COMPLETE.getCode());
        erpCapitalDW.setAdjustType(1);
        erpCapitalDW.setAmount(amount);
        erpCapitalDW.setAccountId(accountId);
        erpCapitalDW.setCurrency(erpCapitalPool.getCurrency());
        erpCapitalDW.setSourceOrderId(shopOrderSn);
        if (Objects.equals(erpCapitalPool.getCurrency(), platformCurrency)){
            erpCapitalDW.setExchangeRateHkd(BigDecimal.ONE);
            erpCapitalDW.setAmountHkd(amount);
        }else{
            BigDecimal exchangeRate=new BigDecimal("0.969462");
            erpCapitalDW.setExchangeRateHkd(exchangeRate);
            BigDecimal amountPlatform=exchangeRate.multiply(exchangeRate).setScale(2, RoundingMode.HALF_UP);
            erpCapitalDW.setAmountHkd(amountPlatform);
        }
        if (save(erpCapitalDW)){
            CapitalPoolResultEnums  capitalPoolResult= erpCapitalPoolService.deposite(erpCapitalDW);
            if (capitalPoolResult==CapitalPoolResultEnums.SUCCESS){
                result=true;
            }
        }

        return result;
    }


}
