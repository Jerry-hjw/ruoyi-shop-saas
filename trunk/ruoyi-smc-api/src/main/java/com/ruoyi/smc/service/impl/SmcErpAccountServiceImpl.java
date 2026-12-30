package com.ruoyi.smc.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.annotation.DataSource;
import com.ruoyi.common.enums.DataSourceType;
import com.ruoyi.model.domain.ErpAccount;
import com.ruoyi.smc.mapper.SmcErpAccountMapper;
import com.ruoyi.smc.service.ISmcErpAccountService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class SmcErpAccountServiceImpl extends ServiceImpl<SmcErpAccountMapper, ErpAccount> implements ISmcErpAccountService {

    @Autowired
    private SmcErpAccountMapper erpAccountMapper;

    @Override
    public ErpAccount getByMemberId(Long memberId) {
        return erpAccountMapper.getByMemberId(memberId);
    }

}
