package com.ruoyi.smc.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.annotation.DataSource;
import com.ruoyi.common.enums.DataSourceType;
import com.ruoyi.shop.domain.ShopBankAccount;
import com.ruoyi.smc.mapper.SmcBankMapper;
import com.ruoyi.smc.model.SmcBankListModel;
import com.ruoyi.smc.service.ISmcBankService;
import org.apache.commons.lang.time.DateFormatUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Service
public class SmcBankServiceImpl extends ServiceImpl<SmcBankMapper, ShopBankAccount> implements ISmcBankService {

    @Autowired
    private SmcBankMapper bankMapper;

    @Override
    public List<SmcBankListModel> getList(Long memberId) {
        return this.getBankList(memberId);
    }

    @Override
    public void saveBank(Long memberId, Long distributorId, Long franchiseeId, String accountName, String identityId, String bankName, String accountNo, String phone) {
        this.saveBankCard(memberId, distributorId, franchiseeId, accountName, identityId, bankName, accountNo, phone);
    }

    @Override
    public void editBank(Long id, String identityId, String bankName, String accountNo, String phone) {
        this.editBankCard(id, identityId, bankName, accountNo, phone);
    }

    @Override
    public void editBankIsDefault(Long id, Long memberId, Integer isDefault) {
        this.editBankCardIsDefault(id, memberId, isDefault);
    }

    @Override
    public void deleteBank(Long id) {
        this.removeById(id);
    }

    @Override
    public ShopBankAccount selectBank(Long id) {
        LambdaQueryWrapper<ShopBankAccount> queryWrapper = new LambdaQueryWrapper<ShopBankAccount>();
        queryWrapper.eq(ShopBankAccount::getId, id);
        return this.getOne(queryWrapper);
    }

    @Override
    public List<SmcBankListModel> getDefaultBank(Long memberId) {
        return getDefaultBankCard(memberId);
    }

    //-----------------------------private---------------------------------

    //获取银行卡列表
    private List<SmcBankListModel> getBankList(Long memberId) {
        return bankMapper.getBankList(memberId);
//        LambdaQueryWrapper<ShopBankAccount> queryWrapper = new LambdaQueryWrapper<ShopBankAccount>();
//        queryWrapper.eq(ShopBankAccount::getMemberId, memberId);
//        queryWrapper.orderByDesc(ShopBankAccount::getCreateTime);
//        return this.list(queryWrapper);
    }

    //新增银行卡
    private void saveBankCard(Long memberId, Long distributorId, Long franchiseeId, String accountName, String identityId, String bankName, String accountNo, String phone) {
        ShopBankAccount shopBankAccount = new ShopBankAccount();
        shopBankAccount.setDistributorId(distributorId);
        shopBankAccount.setMemberId(memberId);
        shopBankAccount.setFranchiseeId(franchiseeId);
        shopBankAccount.setAccountName(accountName);
        shopBankAccount.setAccountNo(accountNo);
        shopBankAccount.setBankName(bankName);
        shopBankAccount.setCreateTime(new Date());
        shopBankAccount.setIdentityCard(identityId);
        shopBankAccount.setIsDefault(0);
        shopBankAccount.setPhone(phone);
        this.save(shopBankAccount);
    }

    //修改银行卡
    private void editBankCard(Long Id, String identityId, String bankName, String accountNo, String phone){
        ShopBankAccount shopBankAccount = new ShopBankAccount();
        shopBankAccount.setId(Id);
        shopBankAccount.setAccountNo(accountNo);
        shopBankAccount.setBankName(bankName);
        shopBankAccount.setIdentityCard(identityId);
        shopBankAccount.setPhone(phone);
        this.updateById(shopBankAccount);
    }

    //设置银行卡默认
    private void editBankCardIsDefault(Long id, Long memberId, Integer isDefault){
        LambdaQueryWrapper<ShopBankAccount> lqw = new LambdaQueryWrapper<>();
        lqw.eq(ShopBankAccount::getMemberId, memberId);
        lqw.eq(ShopBankAccount::getIsDefault,1);
        ShopBankAccount shopBankAccount = this.getOne(lqw);
        if (shopBankAccount != null){
            shopBankAccount.setIsDefault(0);
            this.updateById(shopBankAccount);
        }

        LambdaQueryWrapper<ShopBankAccount> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ShopBankAccount::getId, id);
        ShopBankAccount bank = this.getOne(queryWrapper);
        if(bank != null){
            bank.setIsDefault(isDefault);
            this.updateById(bank);
        }
    }

    //获取默认银行卡
    private List<SmcBankListModel> getDefaultBankCard(Long memberId){
        List<SmcBankListModel> list = new ArrayList<>();
        LambdaQueryWrapper<ShopBankAccount> lqw = new LambdaQueryWrapper<>();
        lqw.eq(ShopBankAccount::getMemberId, memberId);
        lqw.eq(ShopBankAccount::getIsDefault,1);
        ShopBankAccount shopBankAccount = this.getOne(lqw);

        if (shopBankAccount != null){
            SmcBankListModel model = new SmcBankListModel();
            model.setId(shopBankAccount.getId());
            model.setDistributorId(shopBankAccount.getDistributorId());
            model.setAccountName(shopBankAccount.getAccountName());
            model.setIdentityCard(shopBankAccount.getIdentityCard());
            model.setBankName(shopBankAccount.getBankName());
            model.setAccountNo(shopBankAccount.getAccountNo());
            model.setPhone(shopBankAccount.getPhone());
//            model.setCreateTime(DateFormatUtils.format(shopBankAccount.getCreateTime(), "yyyy-MM-dd HH:mm:ss"));
            model.setIsDefault(shopBankAccount.getIsDefault());
            model.setMemberId(shopBankAccount.getMemberId());
            model.setFranchiseeId(shopBankAccount.getFranchiseeId());
            list.add(model);
        }
        return list;
    }
}
