package com.ruoyi.smc.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.shop.domain.ShopBankAccount;
import com.ruoyi.shop.domain.ShopOrder;
import com.ruoyi.smc.model.SmcBankListModel;

import java.util.List;

public interface ISmcBankService extends IService<ShopBankAccount> {

    List<SmcBankListModel> getList(Long memberId);

    void saveBank(Long memberId, Long distributorId, Long franchiseeId, String accountName, String identityId, String bankName, String accountNo, String phone);

    void editBank(Long id, String identityId, String bankName, String accountNo, String phone);

    void editBankIsDefault(Long id, Long memberId, Integer isDefault);

    void deleteBank(Long id);

    ShopBankAccount selectBank(Long id);

    List<SmcBankListModel> getDefaultBank(Long memberId);

}
