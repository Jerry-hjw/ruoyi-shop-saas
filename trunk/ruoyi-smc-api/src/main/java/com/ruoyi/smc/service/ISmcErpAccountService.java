package com.ruoyi.smc.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.model.domain.ErpAccount;

public interface ISmcErpAccountService extends IService<ErpAccount> {

    ErpAccount getByMemberId(Long memberId);

}
