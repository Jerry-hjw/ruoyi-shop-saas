package com.ruoyi.erp.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.enums.AccountTypeEnum;
import com.ruoyi.model.domain.ErpAccount;
import com.ruoyi.erp.mapper.ErpAccountMapper;
import com.ruoyi.erp.service.IErpAccountService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 账户管理Service业务层处理
 *
 * @author ruoyi
 * @date 2021-04-15
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Service
public class ErpAccountServiceImpl extends ServiceImpl<ErpAccountMapper, ErpAccount> implements IErpAccountService {

    private final ErpAccountMapper erpAccountMapper;

    /**
     * 根据账号编号获取系统账号
     *
     * @param accountNo 账号编号
     * @return 对应的系统账号
     */
    @Override
    public ErpAccount getSystemAccountByAccountNo(String accountNo) {
        return this.getOne(new LambdaQueryWrapper<ErpAccount>()
                .eq(ErpAccount::getType, AccountTypeEnum.SYSTEM.getCode()).eq(ErpAccount::getAccountNo, accountNo));
    }

    @Override
    public ErpAccount getDistributorAccountById(Long distributorId) {
        return this.getOne(new LambdaQueryWrapper<ErpAccount>().eq(ErpAccount::getDistributorId, distributorId));
    }

    @Override
    public ErpAccount getByMemberId(Long memberId) {
        return this.erpAccountMapper.getByMemberId(memberId);
    }

}
