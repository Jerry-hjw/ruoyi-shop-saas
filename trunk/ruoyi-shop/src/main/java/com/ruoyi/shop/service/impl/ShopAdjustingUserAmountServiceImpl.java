package com.ruoyi.shop.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.annotation.DLock;
import com.ruoyi.common.enums.*;
import com.ruoyi.erp.common.constant.CacheKeyConstant;
import com.ruoyi.model.domain.ErpAccount;
import com.ruoyi.model.domain.ErpAccountChangeHistory;
import com.ruoyi.erp.service.IErpAccountChangeHistoryService;
import com.ruoyi.erp.service.IErpAccountService;
import com.ruoyi.shop.domain.ShopAdjustingUserAmount;
import com.ruoyi.shop.domain.ShopDistributor;
import com.ruoyi.shop.handler.AccountChangeHandler;
import com.ruoyi.shop.mapper.ShopAdjustingUserAmountMapper;
import com.ruoyi.shop.service.IShopAdjustingUserAmountService;
import com.ruoyi.shop.service.IShopDistributorService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 账户调整申请Service业务层处理
 *
 * @author ruoyi
 * @date 2022-04-17
 */
@Service
public class ShopAdjustingUserAmountServiceImpl extends ServiceImpl<ShopAdjustingUserAmountMapper, ShopAdjustingUserAmount> implements IShopAdjustingUserAmountService {

    private final IErpAccountChangeHistoryService erpAccountChangeHistoryService;
    private final IErpAccountService erpAccountService;
    private final IShopDistributorService shopDistributorService;
    private final Logger logger = LoggerFactory.getLogger(AccountChangeHandler.class);

    public ShopAdjustingUserAmountServiceImpl(IErpAccountChangeHistoryService erpAccountChangeHistoryService, IErpAccountService erpAccountService, IShopDistributorService shopDistributorService) {
        this.erpAccountChangeHistoryService = erpAccountChangeHistoryService;
        this.erpAccountService = erpAccountService;
        this.shopDistributorService = shopDistributorService;
    }

    @Override
    public List<ShopAdjustingUserAmount> selectList(ShopAdjustingUserAmount queryForm) {
        return baseMapper.selectList(queryForm);
    }

    @Override
    public Boolean handle(ShopAdjustingUserAmount oldshopAdjustingUserAmount, ShopAdjustingUserAmount newShopAdjustingUserAmount) {
        return this.generatePayAccountChangeHistory(oldshopAdjustingUserAmount);
    }

    public boolean updateSelectId(Long id, String selectId) {
        ShopAdjustingUserAmount shopAdjustingUserAmount = this.getById(id);
        shopAdjustingUserAmount.setSelectId(selectId);
        return this.updateById(shopAdjustingUserAmount);
    }

    @DLock(key = CacheKeyConstant.ACCOUNT_CHANGE_MANUAL)
    @Transactional
    public synchronized Boolean generatePayAccountChangeHistory(ShopAdjustingUserAmount shopAdjustingUserAmount) {
        // 判断是否已经生成账户流水，如果已生成则不需要重新生成
        String orderSn = "A-" + shopAdjustingUserAmount.getId();
        int count = this.erpAccountChangeHistoryService.count(new LambdaQueryWrapper<ErpAccountChangeHistory>()
                .eq(ErpAccountChangeHistory::getOriginalNo, orderSn)
                .ne(ErpAccountChangeHistory::getOriginalOrderType, OriginalOrderTypeEnum.B2B_ORDER.getCode()));
        if (count > 0) {
            return false;
        }

        // 流水记录 list, 计算完成后该 list 里流水记录实体按照顺序持久化到数据库
        List<ErpAccountChangeHistory> recordList = new ArrayList<>();
        ErpAccountChangeHistory record;

        // 平台利润户
        ErpAccount platformProfitAccount = this.erpAccountService.getSystemAccountByAccountNo(SystemAccountEnum.PLATFORM_PROFIT_ACCOUNT.getCode());
        ShopDistributor shopDistributor = shopDistributorService.getByMemberId(shopAdjustingUserAmount.getAccountId());
        if (shopDistributor == null) {
            return false;
        }
        // 分销商户
        ErpAccount distributorAccount = this.erpAccountService.getDistributorAccountById(shopDistributor.getId());

        // ⑩ 分销商账户      进   利润分成         -->（平台利润户-   分销商利账户+）
        // 若存在分销商，生成分销商 利润 流水记录
        //增加
        if (shopAdjustingUserAmount.getSubAccountType().equals(1)) {
            // (1).利润户    出，金额为 分销商分润
            record = this.createSystemAccountChangeHistory(platformProfitAccount, shopAdjustingUserAmount.getAmount().negate(), ProjectEnum.TRADE_PROFIT, OriginalOrderTypeEnum.ORDER, orderSn);
            recordList.add(record);
            // (2).分销商户 进 ，金额为 分销商利润
            record = this.createDistributorAccountChangeHistory(distributorAccount, shopAdjustingUserAmount.getAmount(), SubAccountTypeEnum.AVAILABLE_BALANCE, ProjectEnum.TRADE_PROFIT, OriginalOrderTypeEnum.ORDER, orderSn);
            recordList.add(record);

        }
        //扣除
        if (shopAdjustingUserAmount.getSubAccountType().equals(0)) {
            // (1).利润户    入，金额为 分销商分润
            record = this.createSystemAccountChangeHistory(platformProfitAccount, shopAdjustingUserAmount.getAmount(), ProjectEnum.TRADE_PROFIT, OriginalOrderTypeEnum.ORDER, orderSn);
            recordList.add(record);
            // (2).分销商户 出 ，金额为 分销商利润
            record = this.createDistributorAccountChangeHistory(distributorAccount, shopAdjustingUserAmount.getAmount().negate(), SubAccountTypeEnum.AVAILABLE_BALANCE, ProjectEnum.TRADE_PROFIT, OriginalOrderTypeEnum.ORDER, orderSn);
            recordList.add(record);
        }
        this.erpAccountChangeHistoryService.saveBatch(recordList);
        this.erpAccountService.updateById(platformProfitAccount);
        this.erpAccountService.updateById(distributorAccount);
        this.updateSelectId(shopAdjustingUserAmount.getId(), orderSn);
        return true;
    }

    /**
     * 创建系统账户流水记录
     * 如果变动金额为负，则做支出记录
     *
     * @param systemAccount 系统账户
     * @param amount        变动金额(分)
     * @return ErpAccountChangeHistory
     */
    public ErpAccountChangeHistory createSystemAccountChangeHistory(ErpAccount systemAccount, BigDecimal amount,
                                                                    ProjectEnum project, OriginalOrderTypeEnum originalOrderType, String orderSn) {
        // 系统账户都是可用金额
        ErpAccountChangeHistory record = new ErpAccountChangeHistory();
        record.setAccountId(systemAccount.getId());
        record.setSubAccountType(SubAccountTypeEnum.AVAILABLE_BALANCE.getCode());
        record.setProject(project.getCode());
        record.setOriginalOrderType(originalOrderType.getCode());
        record.setOriginalNo(orderSn);
        // 流水号
        record.setSerialNo(String.valueOf(IdWorker.getId()));
        // 变动前金额 - 拿系统账户的可用余额
        record.setBeforeChangeAmount(systemAccount.getAvailableBalance());
        if (amount.doubleValue() > 0) {
            // 存入金额
            record.setDepositedAmount(amount);
        } else {
            // 支出金额
            record.setWithdrawalAmount(amount);
        }
        // 变动后金额
        record.setAfterChangeAmount(systemAccount.getAvailableBalance().add(amount));
        // 更新系统账户可用余额
        systemAccount.setAvailableBalance(record.getAfterChangeAmount());
        record.setCreateTime(new Date());

        record.setIsNeedUnfreeze(NeedUnFreezeEnum.NOT_NEED.getCode());
        return record;
    }

    /**
     * 创建分销商账户流水记录
     * 如果变动金额为负，则做支出记录
     *
     * @param distributorAccount 分销商账户
     * @param amount             变动金额(分)
     * @return ErpAccountChangeHistory
     */
    public ErpAccountChangeHistory createDistributorAccountChangeHistory(ErpAccount distributorAccount, BigDecimal amount,
                                                                         SubAccountTypeEnum subAccountType, ProjectEnum project,
                                                                         OriginalOrderTypeEnum originalOrderType, String orderSn
    ) {
        ErpAccountChangeHistory record = new ErpAccountChangeHistory();
        record.setAccountId(distributorAccount.getId());
        record.setSubAccountType(subAccountType.getCode());
        record.setProject(project.getCode());
        record.setOriginalOrderType(originalOrderType.getCode());
        record.setOriginalNo(orderSn);
        // 流水号
        record.setSerialNo(String.valueOf(IdWorker.getId()));
        // 变动前金额：分销商账户的凍結餘額
        record.setBeforeChangeAmount(distributorAccount.getAvailableBalance());
        if (amount.doubleValue() > 0) {
            // 存入金额
            record.setDepositedAmount(amount);
            record.setDistributorProfitStatus(0);
        } else {
            // 支出金额
            record.setWithdrawalAmount(amount);
            record.setDistributorProfitStatus(1);
        }
        // 变动后金额
//        record.setAfterChangeAmount(distributorAccount.getFrozenBalance().add(amount));
        record.setAfterChangeAmount(distributorAccount.getAvailableBalance().add(amount));
        // 更新分销商账户冻结余额
//        distributorAccount.setFrozenBalance(record.getAfterChangeAmount());
        distributorAccount.setAvailableBalance(record.getAfterChangeAmount());
        record.setIsNeedUnfreeze(NeedUnFreezeEnum.NOT_NEED.getCode());
        record.setCreateTime(new Date());

        return record;
    }

}
