package com.ruoyi.shop.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.shop.domain.ShopAdjustCurrentAccount;
import com.ruoyi.shop.domain.ShopOrder;
import com.ruoyi.shop.handler.AccountChangeHandler;
import com.ruoyi.shop.mapper.ShopAdjustCurrentAccountMapper;
import com.ruoyi.shop.service.IShopAdjustCurrentAccountService;
import org.springframework.stereotype.Service;

import java.beans.Transient;
import java.util.List;

/**
 * 流水调整Service业务层处理
 *
 * @author ruoyi
 * @date 2022-04-14
 */
@Service
public class ShopAdjustCurrentAccountServiceImpl extends ServiceImpl<ShopAdjustCurrentAccountMapper, ShopAdjustCurrentAccount> implements IShopAdjustCurrentAccountService {

    private final AccountChangeHandler accountChangeHandler;

    public ShopAdjustCurrentAccountServiceImpl(AccountChangeHandler accountChangeHandler) {
        this.accountChangeHandler = accountChangeHandler;
    }

    @Override
    @Transient
    public Boolean handleCurrentAccount(ShopAdjustCurrentAccount shopAdjustCurrentAccount, ShopOrder shopOrder) {
        this.save(shopAdjustCurrentAccount);
        this.accountChangeHandler.generatePayAccountChangeHistory2(shopOrder);
        return true;
    }

    @Override
    public List<ShopAdjustCurrentAccount> selectList(ShopAdjustCurrentAccount queryForm) {
        return baseMapper.selectList(queryForm);
    }
}
