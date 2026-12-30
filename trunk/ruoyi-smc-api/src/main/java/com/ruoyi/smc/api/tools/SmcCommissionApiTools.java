package com.ruoyi.smc.api.tools;

import com.ruoyi.common.annotation.DataSource;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.DataSourceType;
import com.ruoyi.model.domain.ErpAccount;
import com.ruoyi.model.exception.ApiErrorCode;
import com.ruoyi.model.exception.ApiException;
import com.ruoyi.shop.domain.ShopBankAccount;
import com.ruoyi.shop.domain.ShopWithdrawRecord;
import com.ruoyi.shop.handler.AccountChangeHandler;
import com.ruoyi.shop.service.IShopWithdrawRecordService;
import com.ruoyi.shop.tools.SendEmailTools;
import com.ruoyi.smc.model.SmcCommissionModel;
import com.ruoyi.smc.model.SmcRealUserModel;
import com.ruoyi.smc.service.ISmcCommissionService;
import com.ruoyi.smc.service.ISmcErpAccountService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Date;

@Component
public class SmcCommissionApiTools extends SmcBaseTools{

    @Autowired
    private ISmcCommissionService commissionService;
    @Autowired
    private ISmcErpAccountService erpAccountService;
    @Autowired
    private IShopWithdrawRecordService iShopWithdrawRecordService;
    @Autowired
    private AccountChangeHandler accountChangeHandler;
    @Autowired
    private SendEmailTools sendEmailTools;

    public BigDecimal getCommissionTotal(Long memberId){
        SmcCommissionModel  commissionModel = commissionService.getCommission(memberId);
        if(commissionModel != null) {
            return commissionModel.getFrozenBalance().add(commissionModel.getAvailableBalance());
        }else {
            return new BigDecimal(0);
        }
    }

    public SmcCommissionModel getCommission(Long memberId){
        return commissionService.getCommission(memberId);
    }

    public TableDataInfo getCommissionList(Integer status, String startTime, String endTime, Long memberId, Integer currentPage, Integer pageSize){
        if(StringUtils.isNotEmpty(startTime)){
            startTime = startTime + " 00:00:00";
        }
        if(StringUtils.isNotEmpty(endTime)){
            endTime = endTime + " 23:59:59";
        }
        return  commissionService.getList(status, startTime, endTime, memberId, currentPage, pageSize);
    }


    public void withdrawal(BigDecimal amount, String bankCardNO, String bankName, String idCareNO, SmcRealUserModel realUser){
        ErpAccount account;
        account = this.erpAccountService.getByMemberId(realUser.getId());

        if (account == null) {
            throw new ApiException(ApiErrorCode.CODE_02.getCode(), "找不到账户 ErpAccount");
        }
        if (account.getAvailableBalance().compareTo(amount) < 0) {
            throw new ApiException(ApiErrorCode.CODE_02.getCode(), "可用余额小于提现金额");
        }

        ShopWithdrawRecord shopWithdrawRecord = new ShopWithdrawRecord();
        shopWithdrawRecord.setWithdrawAmount(amount);
        shopWithdrawRecord.setWithdrawTime(new Date());
        shopWithdrawRecord.setOwerCard(idCareNO);
        shopWithdrawRecord.setBankCard(bankCardNO);
        shopWithdrawRecord.setSerialNo(String.valueOf(System.currentTimeMillis()));
        shopWithdrawRecord.setDistributorId(realUser.getDistributorId());
        shopWithdrawRecord.setMemberId(realUser.getId());
        shopWithdrawRecord.setFranchiseeId(realUser.getFranchiseeId());
        shopWithdrawRecord.setBankName(bankName);
        if (iShopWithdrawRecordService.save(shopWithdrawRecord)){
            // 4. 生成账户提现流水记录(提现处理中)
            this.accountChangeHandler.withdrawDepositProcess(account, amount, shopWithdrawRecord.getSerialNo());

            ShopBankAccount bankAccount = new ShopBankAccount();
            bankAccount.setAccountNo(bankCardNO);
            bankAccount.setBankName(bankName);
            bankAccount.setIdentityCard(idCareNO);
            // 5.发送通知邮件   bankAccount好像没用到
            sendEmailTools.sendEmailByDistributorWithdrawalApply(shopWithdrawRecord, bankAccount);
        }else {
            throw new ApiException(ApiErrorCode.CODE_02.getCode(), "保存提现记录失败");
        }
    }


    public TableDataInfo getWithdrawList(Integer status, String startTime, String endTime, Long memberId, Integer currentPage, Integer pageSize){
        if(StringUtils.isNotEmpty(startTime)){
            startTime = startTime + " 00:00:00";
        }
        if(StringUtils.isNotEmpty(endTime)){
            endTime = endTime + " 23:59:59";
        }
        return  commissionService.getWithdrawList(status, startTime, endTime, memberId, currentPage, pageSize);
    }

}
