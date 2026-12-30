package com.ruoyi.shop.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.annotation.DataSource;
import com.ruoyi.common.enums.DataSourceType;
import com.ruoyi.shop.domain.ShopBankAccount;
import com.ruoyi.shop.domain.ShopMember;
import com.ruoyi.shop.mapper.ShopBankAccountMapper;
import com.ruoyi.shop.service.IShopBankAccountService;
import com.ruoyi.shop.service.IShopMemberService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 银行账户__REDACTED_PASSWORD__业务层处理
 *
 * @author ruoyi
 * @date 2021-05-15
 */
@Service
public class ShopBankAccountServiceImpl extends ServiceImpl<ShopBankAccountMapper, ShopBankAccount> implements IShopBankAccountService {

    @Autowired
    private IShopMemberService shopMemberService;
}
