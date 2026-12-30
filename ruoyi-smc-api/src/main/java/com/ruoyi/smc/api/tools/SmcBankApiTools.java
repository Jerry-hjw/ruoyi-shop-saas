package com.ruoyi.smc.api.tools;

import com.ruoyi.model.exception.ApiErrorCode;
import com.ruoyi.model.exception.ApiException;
import com.ruoyi.shop.domain.ShopBankAccount;
import com.ruoyi.smc.model.SmcBankListModel;
import com.ruoyi.smc.model.SmcRealUserModel;
import com.ruoyi.smc.service.ISmcBankService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class SmcBankApiTools extends SmcBaseTools {

    @Autowired
    private ISmcBankService bankService;


    public List<SmcBankListModel> getBankList( Long memberId) {
        return bankService.getList(memberId);
    }

    public void addBankCard(SmcRealUserModel realUser, String accountName, String identityId, String bankName,
                            String accountNo, String phone) {
        if(StringUtils.isEmpty(accountName)){
            throw new ApiException(ApiErrorCode.CODE_02.getCode(), "请输入真实姓名");
        }
        if(StringUtils.isEmpty(identityId)){
            throw new ApiException(ApiErrorCode.CODE_02.getCode(), "请输入身份证号");
        }
        if(StringUtils.isEmpty(bankName)){
            throw new ApiException(ApiErrorCode.CODE_02.getCode(), "请输入开户银行");
        }
        if(StringUtils.isEmpty(accountNo)){
            throw new ApiException(ApiErrorCode.CODE_02.getCode(), "请输入银行卡卡号");
        }
        if(StringUtils.isEmpty(phone)){
            throw new ApiException(ApiErrorCode.CODE_02.getCode(), "请输入预留手机号");
        }

        bankService.saveBank(realUser.getId(), realUser.getDistributorId(), realUser.getFranchiseeId(), accountName, identityId, bankName, accountNo, phone);
    }

    public void editBankCard(Long id, String identityId, String bankName,
                            String accountNo, String phone) {
        ShopBankAccount bank= bankService.selectBank(id);
        if(bank == null){
            throw new ApiException(ApiErrorCode.CODE_02.getCode(), "银行卡不存在");
        }
        if(StringUtils.isEmpty(identityId)){
            throw new ApiException(ApiErrorCode.CODE_02.getCode(), "请输入身份证号");
        }
        if(StringUtils.isEmpty(bankName)){
            throw new ApiException(ApiErrorCode.CODE_02.getCode(), "请输入开户银行");
        }
        if(StringUtils.isEmpty(accountNo)){
            throw new ApiException(ApiErrorCode.CODE_02.getCode(), "请输入银行卡卡号");
        }
        if(StringUtils.isEmpty(phone)){
            throw new ApiException(ApiErrorCode.CODE_02.getCode(), "请输入预留手机号");
        }
        bankService.editBank(id, identityId, bankName, accountNo, phone);
    }

    public void editBankCardIsDefault(Long memberId, Long id, Integer isDefault) {
        ShopBankAccount bank= bankService.selectBank(id);
        if(bank == null){
            throw new ApiException(ApiErrorCode.CODE_02.getCode(), "银行卡不存在");
        }
        bankService.editBankIsDefault(id, memberId, isDefault);
    }

    public void deleteBankCard(Long id) {
        ShopBankAccount bank= bankService.selectBank(id);
        if(bank == null){
            throw new ApiException(ApiErrorCode.CODE_02.getCode(), "银行卡不存在");
        }
        bankService.deleteBank(id);
    }

    public List<SmcBankListModel> getDefaultBank( Long memberId) {
        return bankService.getDefaultBank(memberId);
    }
}
