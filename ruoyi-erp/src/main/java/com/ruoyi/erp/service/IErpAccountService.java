package com.ruoyi.erp.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.model.domain.ErpAccount;

/**
 * 账户管理Service接口
 *
 * @author ruoyi
 * @date 2021-04-15
 */
public interface IErpAccountService extends IService<ErpAccount> {

    /**
     * 根据账号编号获取系统账号
     *
     * @param accountNo 账号编号
     * @return 对应的系统账号
     */
    ErpAccount getSystemAccountByAccountNo(String accountNo);

    ErpAccount getDistributorAccountById(Long DistributorId);

    ErpAccount getByMemberId(Long memberId);

}
