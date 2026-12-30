package com.ruoyi.erp.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.erp.common.enums.CapitalPoolItemTypeEnums;
import com.ruoyi.erp.common.enums.CapitalPoolResultEnums;
import com.ruoyi.erp.common.enums.CapitalPoolSourceTypeEnums;
import com.ruoyi.erp.common.enums.CapitalPoolSubAccTypeEnums;
import com.ruoyi.erp.common.exception.InsufficientBalanceException;
import com.ruoyi.erp.common.exception.lockRecordFailException;
import com.ruoyi.model.domain.*;
import com.ruoyi.erp.mapper.ErpCapitalPoolMapper;
import com.ruoyi.model.ErpCapitalPoolSummaryModel;
import com.ruoyi.erp.service.IErpCapitalPoolService;
import com.ruoyi.erp.service.IErpCapitalSubLogService;
import com.ruoyi.model.domain.*;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiPredicate;

/**
 * 资金池Service业务层处理
 *
 * @author ruoyi
 * @date 2023-02-14
 */
@Service
@Slf4j
public class ErpCapitalPoolServiceImpl extends ServiceImpl<ErpCapitalPoolMapper, ErpCapitalPool> implements IErpCapitalPoolService {
    @Autowired
    private IErpCapitalSubLogService erpCapitalSubLogService;
    protected final Logger logger = LoggerFactory.getLogger(this.getClass());
    @Value("${common.platformCurrency:HKD}")
    protected String platformCurrency;
    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED, rollbackFor = Exception.class)
    public CapitalPoolResultEnums Remittance(ErpPurchasePaymentApply erpPurchasePaymentApply) {
        ErpCapitalPool from_Acc;
        long AccId = erpPurchasePaymentApply.getCapitalPoolId();
        BigDecimal transferAmount = erpPurchasePaymentApply.getPayAmount();
        BigDecimal transferFee = erpPurchasePaymentApply.getFee();
        try {
            // 先锁 id 较大的那行，避免死锁
            from_Acc = baseMapper.selectByIdForUpdate(AccId);
        } catch (Exception e) {
            logger.error(e.getMessage());
            throw new lockRecordFailException();
        }
        if (from_Acc==null){
            String errorMsg=String.format("账户：%s 不存在.", AccId);
            throw new RuntimeException(errorMsg);
        }

        BigDecimal to_ca = from_Acc.getLockBalance();
        if (!isBanlanceEnough.test(to_ca, transferAmount)) {
            String errorMsg=String.format("账户：%s 的冻结余额不足.", from_Acc.getAccountName());
            logger.info(errorMsg);
            throw new InsufficientBalanceException(errorMsg);
        }
        List<ErpCapitalSubLog> erpCapitalSubLogList=new ArrayList<>();
        from_Acc.setLockBalance(to_ca.subtract(transferAmount));
        erpCapitalSubLogService.createCapitalLog(AccId, CapitalPoolSubAccTypeEnums.FREEZE_BALANCE.getCode(), to_ca, transferAmount, from_Acc.getCurrency(), CapitalPoolItemTypeEnums.REMITTANCE_OUT.getCode(),
                null, CapitalPoolSubAccTypeEnums.NONE.getCode(), null, null, null, CapitalPoolItemTypeEnums.NONE.getCode(),
                erpPurchasePaymentApply.getRemark(), CapitalPoolSourceTypeEnums.REMITTANCE.getCode(), erpPurchasePaymentApply.getId(),erpCapitalSubLogList);

        to_ca = from_Acc.getBalance();
        if (!isBanlanceEnough.test(to_ca, transferFee)) {
            String errorMsg=String.format("账户：%s 的冻结余额不足.", from_Acc.getAccountName());
            logger.info(errorMsg);
            throw new InsufficientBalanceException(errorMsg);
        }
        if (transferFee.compareTo(BigDecimal.ZERO)>0){
            from_Acc.setBalance(to_ca.subtract(transferFee));
            erpCapitalSubLogService.createCapitalLog(AccId, CapitalPoolSubAccTypeEnums.AVAILABLE_BALANCE.getCode(), to_ca, transferFee, from_Acc.getCurrency(), CapitalPoolItemTypeEnums.REMITTANCE_FEE.getCode(),
                    null, CapitalPoolSubAccTypeEnums.NONE.getCode(), null, null, null, CapitalPoolItemTypeEnums.NONE.getCode(),
                    erpPurchasePaymentApply.getRemark(), CapitalPoolSourceTypeEnums.REMITTANCE.getCode(), erpPurchasePaymentApply.getId(),erpCapitalSubLogList);
        }
        baseMapper.updateDepositPessimistic(from_Acc);
        if (erpCapitalSubLogList.size()>0){
            erpCapitalSubLogService.saveBatch(erpCapitalSubLogList);
        }
        return CapitalPoolResultEnums.SUCCESS;
    }

    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED,rollbackFor = Exception.class)
    public CapitalPoolResultEnums FreezeAmount(long AccId, BigDecimal freezeAmount, CapitalPoolSourceTypeEnums sourceTypeEnum, long SourceID) {
        ErpCapitalPool erpCapitalPool;
        try {
            // 先锁 id 较大的那行，避免死锁
            erpCapitalPool = baseMapper.selectByIdForUpdate(AccId);
        } catch (Exception e) {
            logger.error(e.getMessage());
            throw new lockRecordFailException();
        }
        if (erpCapitalPool==null){
            String errorMsg=String.format("账户：%s 不存在.", AccId);
            throw new RuntimeException(errorMsg);
        }
        if (!isBanlanceEnough.test(erpCapitalPool.getBalance(), freezeAmount)) {
            String errorMsg=String.format("账户：%s 的可用余额不足.", erpCapitalPool.getAccountName());
            logger.info(errorMsg);
            throw new InsufficientBalanceException(errorMsg);
        }
        BigDecimal from_ca = erpCapitalPool.getBalance();
        erpCapitalPool.setBalance(from_ca.subtract(freezeAmount));

        BigDecimal to_ca = erpCapitalPool.getLockBalance();
        erpCapitalPool.setLockBalance(to_ca.add(freezeAmount));

        baseMapper.updateDepositPessimistic(erpCapitalPool);
        erpCapitalSubLogService.createCapitalLog(AccId, CapitalPoolSubAccTypeEnums.AVAILABLE_BALANCE.getCode(), from_ca, freezeAmount, erpCapitalPool.getCurrency(), CapitalPoolItemTypeEnums.FREEZE.getCode(),
                AccId, CapitalPoolSubAccTypeEnums.FREEZE_BALANCE.getCode(), to_ca, freezeAmount, erpCapitalPool.getCurrency(), CapitalPoolItemTypeEnums.FREEZE.getCode(),
                "", sourceTypeEnum.getCode(), SourceID);
        return CapitalPoolResultEnums.SUCCESS;
    }

    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED,rollbackFor = Exception.class)
    public BigDecimal FreezeAmountReturnRate(long AccId, BigDecimal freezeAmount, CapitalPoolSourceTypeEnums sourceTypeEnum, long SourceID) {
        ErpCapitalPool erpCapitalPool;
        BigDecimal exchangeRate=null;
        try {
            // 先锁 id 较大的那行，避免死锁
            erpCapitalPool = baseMapper.selectByIdForUpdate(AccId);
        } catch (Exception e) {
            logger.error(e.getMessage());
            throw new lockRecordFailException();
        }
        if (erpCapitalPool==null){
            String errorMsg=String.format("账户：%s 不存在.", AccId);
            throw new RuntimeException(errorMsg);
        }
        List<ErpCapitalSubLog> erpCapitalSubLogList=new ArrayList<>();
        CapitalPoolResultEnums capitalPoolResult=FreezeAmount(erpCapitalPool,freezeAmount,sourceTypeEnum,SourceID,erpCapitalSubLogList);
        if (capitalPoolResult==CapitalPoolResultEnums.SUCCESS){
            baseMapper.updateDepositPessimistic(erpCapitalPool);
            if (erpCapitalSubLogList.size()>0){
                erpCapitalSubLogService.saveBatch(erpCapitalSubLogList);
            }
            exchangeRate=erpCapitalPool.getExchangeRate();
        }
        return exchangeRate;
    }

    private CapitalPoolResultEnums FreezeAmount(ErpCapitalPool erpCapitalPool, BigDecimal freezeAmount, CapitalPoolSourceTypeEnums sourceTypeEnum,
                                               long SourceID, List<ErpCapitalSubLog> erpCapitalSubLogList) {

        if (!isBanlanceEnough.test(erpCapitalPool.getBalance(), freezeAmount)) {
            logger.info(String.format("Account %s is not enough.", erpCapitalPool.getAccountId()));
            return CapitalPoolResultEnums.BALANCE_NOT_ENOUGH;
        }
        BigDecimal from_ca = erpCapitalPool.getBalance();
        erpCapitalPool.setBalance(from_ca.subtract(freezeAmount));

        BigDecimal to_ca = erpCapitalPool.getLockBalance();
        erpCapitalPool.setLockBalance(to_ca.add(freezeAmount));
        erpCapitalSubLogService.createCapitalLog(erpCapitalPool.getId(), CapitalPoolSubAccTypeEnums.AVAILABLE_BALANCE.getCode(), from_ca, freezeAmount, erpCapitalPool.getCurrency(), CapitalPoolItemTypeEnums.FREEZE.getCode(),
                erpCapitalPool.getId(), CapitalPoolSubAccTypeEnums.FREEZE_BALANCE.getCode(), to_ca, freezeAmount, erpCapitalPool.getCurrency(), CapitalPoolItemTypeEnums.FREEZE.getCode(),
                "", sourceTypeEnum.getCode(), SourceID,erpCapitalSubLogList);
        return CapitalPoolResultEnums.SUCCESS;
    }
    private CapitalPoolResultEnums UnfreezeAmount(ErpCapitalPool erpCapitalPool, BigDecimal unfreezeAmount, CapitalPoolSourceTypeEnums sourceTypeEnum,
                                                  long SourceID, List<ErpCapitalSubLog> erpCapitalSubLogList) {
        BigDecimal from_ca = erpCapitalPool.getLockBalance();
        if (!isBanlanceEnough.test(from_ca, unfreezeAmount)) {
            logger.info(String.format("Account %s is not enough.", erpCapitalPool.getAccountId()));
            return CapitalPoolResultEnums.BALANCE_NOT_ENOUGH;
        }
        erpCapitalPool.setLockBalance(from_ca.subtract(unfreezeAmount));
        BigDecimal to_ca = erpCapitalPool.getBalance();
        erpCapitalPool.setBalance(to_ca.add(unfreezeAmount));

        erpCapitalSubLogService.createCapitalLog(erpCapitalPool.getId(), CapitalPoolSubAccTypeEnums.FREEZE_BALANCE.getCode(), from_ca, unfreezeAmount, erpCapitalPool.getCurrency(), CapitalPoolItemTypeEnums.UNFREEZE.getCode(),
                erpCapitalPool.getId(), CapitalPoolSubAccTypeEnums.AVAILABLE_BALANCE.getCode(), to_ca, unfreezeAmount, erpCapitalPool.getCurrency(), CapitalPoolItemTypeEnums.UNFREEZE.getCode(),
                "", sourceTypeEnum.getCode(), SourceID,erpCapitalSubLogList);
        return CapitalPoolResultEnums.SUCCESS;
    }
    @Override
    public CapitalPoolResultEnums UnfreezeAmount(long AccId, BigDecimal unfreezeAmount, CapitalPoolSourceTypeEnums sourceTypeEnum, long SourceID) {
        ErpCapitalPool erpCapitalPool;
        try {
            // 先锁 id 较大的那行，避免死锁
            erpCapitalPool = baseMapper.selectByIdForUpdate(AccId);
        } catch (Exception e) {
            logger.error(e.getMessage());
            throw new lockRecordFailException();
        }
        if (erpCapitalPool==null){
            String errorMsg=String.format("账户：%s 不存在.", AccId);
            throw new RuntimeException(errorMsg);
        }
        BigDecimal from_ca = erpCapitalPool.getLockBalance();
        if (!isBanlanceEnough.test(from_ca, unfreezeAmount)) {
            String errorMsg=String.format("账户：%s 的冻结余额不足.", erpCapitalPool.getAccountName());
            logger.info(errorMsg);
            throw new InsufficientBalanceException(errorMsg);
        }
        erpCapitalPool.setLockBalance(from_ca.subtract(unfreezeAmount));
        BigDecimal to_ca = erpCapitalPool.getBalance();
        erpCapitalPool.setBalance(to_ca.add(unfreezeAmount));

        baseMapper.updateDepositPessimistic(erpCapitalPool);
        erpCapitalSubLogService.createCapitalLog(AccId, CapitalPoolSubAccTypeEnums.FREEZE_BALANCE.getCode(), from_ca, unfreezeAmount, erpCapitalPool.getCurrency(), CapitalPoolItemTypeEnums.UNFREEZE.getCode(),
                AccId, CapitalPoolSubAccTypeEnums.AVAILABLE_BALANCE.getCode(), to_ca, unfreezeAmount, erpCapitalPool.getCurrency(), CapitalPoolItemTypeEnums.UNFREEZE.getCode(),
                "", sourceTypeEnum.getCode(), SourceID);
        return CapitalPoolResultEnums.SUCCESS;
    }

    @Override
    public List<ErpCapitalPool> selectList(ErpCapitalPool erpCapitalPool) {
        return baseMapper.queryList(erpCapitalPool);
    }


    @Override
    public Boolean checkAccountNo(Long id, String accountNo) {
        LambdaQueryWrapper<ErpCapitalPool> lqw = new LambdaQueryWrapper<>();
        lqw.eq(ErpCapitalPool::getAccountId, accountNo);
        if (StringUtils.isNotNull(id)) {
            lqw.ne(ErpCapitalPool::getId, id);
        }
        return count(lqw)>0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateErpCapitalPool(ErpCapitalPool erpCapitalPool) {
            Boolean result =  checkAccountNo(erpCapitalPool.getId(),erpCapitalPool.getAccountId());
            if (result) {
                throw new RuntimeException("银行账号已存在，请勿重复输入！");
            }
        LambdaUpdateWrapper<ErpCapitalPool> luw = new LambdaUpdateWrapper<>();
        luw.set(ErpCapitalPool::getAccountName, erpCapitalPool.getAccountName());
        luw.set(ErpCapitalPool::getAccountId, erpCapitalPool.getAccountId());
        luw.set(ErpCapitalPool::getBankId, erpCapitalPool.getBankId());
        luw.set(ErpCapitalPool::getCurrency, erpCapitalPool.getCurrency());
        luw.eq(ErpCapitalPool::getId, erpCapitalPool.getId());
        return  update(luw);
    }

    @Override
    public List<ErpCapitalPoolSummaryModel> summaryList() {
        List<ErpCapitalPoolSummaryModel> summaryList=new ArrayList<>();
        LambdaQueryWrapper<ErpCapitalPool> lqw = new LambdaQueryWrapper<>();
        lqw.orderByDesc(ErpCapitalPool::getCurrency);
        List<ErpCapitalPool> erpCapitalPoolList =this.list(lqw);
        String currency=null;
        BigDecimal totalAmount=BigDecimal.ZERO;
        BigDecimal totalLockAmount=BigDecimal.ZERO;
        BigDecimal totalPlusAmount=BigDecimal.ZERO;
        BigDecimal itemAmount;
        for (ErpCapitalPool erpCapitalPool : erpCapitalPoolList) {
            if (currency==null){
                currency=erpCapitalPool.getCurrency();
            }else{
                if (!erpCapitalPool.getCurrency().equals(currency)){

                    summaryList.add(createSummaryItem(currency,totalAmount,totalLockAmount,totalPlusAmount));
                    currency=erpCapitalPool.getCurrency();
                    totalAmount=BigDecimal.ZERO;
                    totalLockAmount=BigDecimal.ZERO;
                    totalPlusAmount=BigDecimal.ZERO;
                }
            }
            totalAmount=totalAmount.add(erpCapitalPool.getBalance());
            totalLockAmount=totalLockAmount.add(erpCapitalPool.getLockBalance());
            itemAmount=erpCapitalPool.getLockBalance().add(erpCapitalPool.getBalance());
            totalPlusAmount=totalPlusAmount.add(itemAmount.multiply(erpCapitalPool.getExchangeRate()));
        }
        if (erpCapitalPoolList.size()>0){
            summaryList.add(createSummaryItem(currency,totalAmount,totalLockAmount,totalPlusAmount));
        }

        return summaryList;
    }
    private ErpCapitalPoolSummaryModel createSummaryItem(String currency,BigDecimal totalAmount,BigDecimal totalLockAmount,BigDecimal totalPlusAmount){
        ErpCapitalPoolSummaryModel summaryItem;
        summaryItem=new ErpCapitalPoolSummaryModel();
        summaryItem.setCurrency(currency);
        summaryItem.setBalance(totalAmount);
        summaryItem.setLockBalance(totalLockAmount);
        BigDecimal totalSumAmount=totalAmount.add(totalLockAmount);
        summaryItem.setSumBalance(totalSumAmount);
        if (currency.equals(platformCurrency)){
            summaryItem.setExchangeRate(BigDecimal.ONE);
        }else{
            if (totalSumAmount.compareTo(BigDecimal.ZERO)>0){
                BigDecimal exchangeRate=totalPlusAmount.divide(totalSumAmount,6,RoundingMode.HALF_UP);
                summaryItem.setExchangeRate(exchangeRate);
            }else{
                summaryItem.setExchangeRate(BigDecimal.ZERO);
            }
        }

        return summaryItem;
    }
    /**
     * 转账操作，悲观锁
     *
     * @param erpCapitalTransfer 转账申请单
     */
    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED, rollbackFor = Exception.class)
    public CapitalPoolResultEnums transferPessimistic(ErpCapitalTransfer erpCapitalTransfer) {
        ErpCapitalPool from_Acc, to_Acc;
        long toAccId = erpCapitalTransfer.getToAccountId();
        long fromAccId = erpCapitalTransfer.getFromAccountId();
        BigDecimal transferAmount = erpCapitalTransfer.getTranferAmount();
        try {
            // 先锁 id 较大的那行，避免死锁
            if (fromAccId > toAccId) {
                from_Acc = baseMapper.selectByIdForUpdate(fromAccId);
                to_Acc = baseMapper.selectByIdForUpdate(toAccId);
            } else {
                to_Acc = baseMapper.selectByIdForUpdate(toAccId);
                from_Acc = baseMapper.selectByIdForUpdate(fromAccId);
            }
        } catch (Exception e) {
            logger.error(e.getMessage());
            throw new lockRecordFailException();
        }
        if (from_Acc==null){
            String errorMsg=String.format("账户：%s 不存在.", fromAccId);
            throw new RuntimeException(errorMsg);
        }
        if (to_Acc==null){
            String errorMsg=String.format("账户：%s 不存在.", toAccId);
            throw new RuntimeException(errorMsg);
        }
        if (!isBanlanceEnough.test(from_Acc.getLockBalance(), transferAmount)) {
            String errorMsg=String.format("账户：%s 的冻结余额不足.", from_Acc.getAccountName());
            logger.info(errorMsg);
            throw new InsufficientBalanceException(errorMsg);
        }
        BigDecimal from_ca, to_ca;
        from_ca = from_Acc.getLockBalance() == null ? BigDecimal.ZERO : from_Acc.getLockBalance();
        from_Acc.setLockBalance(from_ca.subtract(transferAmount));
        if (!erpCapitalTransfer.getCurrency().equals(platformCurrency))
        {
            if (!from_Acc.getExchangeRate().equals(to_Acc.getExchangeRate())) {
                calExhcangeRate(to_Acc, transferAmount, from_Acc.getExchangeRate());
            }
        }
        to_ca = to_Acc.getBalance() == null ? BigDecimal.ZERO : to_Acc.getBalance();
        to_Acc.setBalance(to_ca.add(transferAmount));

        baseMapper.updateDepositPessimistic(from_Acc);
        baseMapper.updateDepositPessimistic(to_Acc);
        erpCapitalSubLogService.createCapitalLog(fromAccId, CapitalPoolSubAccTypeEnums.FREEZE_BALANCE.getCode(), from_ca, transferAmount, from_Acc.getCurrency(), CapitalPoolItemTypeEnums.TRANSFER_OUT.getCode(),
                toAccId, CapitalPoolSubAccTypeEnums.AVAILABLE_BALANCE.getCode(), to_ca, transferAmount, to_Acc.getCurrency(), CapitalPoolItemTypeEnums.TRANSFER_IN.getCode(), erpCapitalTransfer.getRemark(),
                CapitalPoolSourceTypeEnums.TRANSFER.getCode(), erpCapitalTransfer.getId());
        return CapitalPoolResultEnums.SUCCESS;
    }

    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED, rollbackFor = Exception.class)
    public CapitalPoolResultEnums deposite(ErpCapitalDW erpCapitalDW) {
        ErpCapitalPool to_Acc;
        long AccId = erpCapitalDW.getAccountId();
        BigDecimal exchangeRate = erpCapitalDW.getExchangeRateHkd();
        BigDecimal transferAmount = erpCapitalDW.getAmount();
        try {
            to_Acc = baseMapper.selectByIdForUpdate(AccId);
        } catch (Exception e) {
            logger.error(e.getMessage());
            throw new lockRecordFailException();
        }

        if (to_Acc==null){
            String errorMsg=String.format("账户：%s 不存在.", AccId);
            throw new RuntimeException(errorMsg);
        }
        BigDecimal to_ca = to_Acc.getBalance() == null ? BigDecimal.ZERO : to_Acc.getBalance();
        if (!erpCapitalDW.getCurrency().equals(platformCurrency))
        {
            if (!exchangeRate.equals(to_Acc.getExchangeRate())) {
                calExhcangeRate(to_Acc, transferAmount, exchangeRate);
            }
        }

        to_Acc.setBalance(to_ca.add(transferAmount));
        baseMapper.updateDepositPessimistic(to_Acc);
        erpCapitalSubLogService.createCapitalLog(null, CapitalPoolSubAccTypeEnums.NONE.getCode(), null, null, "", CapitalPoolItemTypeEnums.NONE.getCode(),
                AccId, CapitalPoolSubAccTypeEnums.AVAILABLE_BALANCE.getCode(), to_ca, transferAmount, to_Acc.getCurrency(), CapitalPoolItemTypeEnums.DEPOSIT.getCode(),
                erpCapitalDW.getRemark(), CapitalPoolSourceTypeEnums.DEPOSIT.getCode(), erpCapitalDW.getId());
        return CapitalPoolResultEnums.SUCCESS;
    }

    private void calExhcangeRate(ErpCapitalPool to_Acc, BigDecimal transferAmount, BigDecimal exchangeRate) {
        BigDecimal oldBalance, newBalance, oldRate, newRate;
        oldRate = to_Acc.getExchangeRate() == null ? BigDecimal.ZERO : to_Acc.getExchangeRate();
        oldBalance = to_Acc.getBalance().add(to_Acc.getLockBalance());
        newBalance = oldBalance.add(transferAmount);
        newRate = oldBalance.multiply(oldRate).add(transferAmount.multiply(exchangeRate));
        newRate = newRate.divide(newBalance, 6, RoundingMode.HALF_UP);
        to_Acc.setExchangeRate(newRate);
    }

    @Transactional(isolation = Isolation.READ_COMMITTED, rollbackFor = Exception.class)
    @Override
    public CapitalPoolResultEnums withdraw(ErpCapitalDW erpCapitalDW) {
        ErpCapitalPool from_Acc;
        long AccId = erpCapitalDW.getAccountId();
        BigDecimal transferAmount = erpCapitalDW.getAmount();
        try {
            // 先锁 id 较大的那行，避免死锁
            from_Acc = baseMapper.selectByIdForUpdate(AccId);
        } catch (Exception e) {
            logger.error(e.getMessage());
            throw new lockRecordFailException();
        }
        if (from_Acc==null){
            String errorMsg=String.format("账户：%s 不存在.", AccId);
            throw new RuntimeException(errorMsg);
        }
        if (!isBanlanceEnough.test(from_Acc.getLockBalance(), transferAmount)) {
            String errorMsg=String.format("账户：%s 的冻结余额不足.", from_Acc.getAccountName());
            logger.info(errorMsg);
            throw new InsufficientBalanceException(errorMsg);
        }

        BigDecimal to_ca = from_Acc.getLockBalance();
        from_Acc.setLockBalance(to_ca.subtract(transferAmount));
        baseMapper.updateDepositPessimistic(from_Acc);
        erpCapitalSubLogService.createCapitalLog(AccId, CapitalPoolSubAccTypeEnums.FREEZE_BALANCE.getCode(), to_ca, transferAmount, from_Acc.getCurrency(), CapitalPoolItemTypeEnums.WITHDRAWL.getCode(),
                null, CapitalPoolSubAccTypeEnums.NONE.getCode(), null, null, null, CapitalPoolItemTypeEnums.NONE.getCode(),
                erpCapitalDW.getRemark(), CapitalPoolSourceTypeEnums.WITHDRAWL.getCode(), erpCapitalDW.getId());
        return CapitalPoolResultEnums.SUCCESS;
    }

    @Transactional(isolation = Isolation.READ_COMMITTED, rollbackFor = Exception.class)
    @Override
    public CapitalPoolResultEnums Exchange(ErpExchangeApply erpExchangeApply) {
        ErpCapitalPool from_Acc, to_Acc;
        CapitalPoolResultEnums result;
        long toAccId = erpExchangeApply.getToAccountId();
        long fromAccId = erpExchangeApply.getFromAccountId();
        List<ErpCapitalSubLog> erpCapitalSubLogList = new ArrayList<>();
        BigDecimal fromAmount = erpExchangeApply.getExchangeAmountFrom();
        try {
            // 先锁 id 较大的那行，避免死锁
            if (fromAccId > toAccId) {
                from_Acc = baseMapper.selectByIdForUpdate(fromAccId);
                to_Acc = baseMapper.selectByIdForUpdate(toAccId);
            } else {
                to_Acc = baseMapper.selectByIdForUpdate(toAccId);
                from_Acc = baseMapper.selectByIdForUpdate(fromAccId);
            }
        } catch (Exception e) {
            logger.error(e.getMessage());
            throw new lockRecordFailException();
        }
        if (from_Acc==null){
            String errorMsg=String.format("账户：%s 不存在.", fromAccId);
            throw new RuntimeException(errorMsg);
        }
        if (to_Acc==null){
            String errorMsg=String.format("账户：%s 不存在.", toAccId);
            throw new RuntimeException(errorMsg);
        }
        BigDecimal fromMarginAmount=erpExchangeApply.getExchangeAmountFrom().subtract(erpExchangeApply.getPlanExchangeAmountFrom());
        switch (erpExchangeApply.getExchangeAmountFrom().compareTo(erpExchangeApply.getPlanExchangeAmountFrom())){
            case 1:
                result=FreezeAmount(from_Acc,fromMarginAmount,CapitalPoolSourceTypeEnums.EXCAHNGE,erpExchangeApply.getId(),erpCapitalSubLogList);
                if (result!=CapitalPoolResultEnums.SUCCESS){
                    return result;
                }
                break;
            case 0:
                break;
            case -1:
                result=UnfreezeAmount(from_Acc,fromMarginAmount.negate(),CapitalPoolSourceTypeEnums.EXCAHNGE,erpExchangeApply.getId(),erpCapitalSubLogList);
                if (result!=CapitalPoolResultEnums.SUCCESS){
                    return result;
                }
                break;
            default:
        }
        if (!isBanlanceEnough.test(from_Acc.getLockBalance(), fromAmount)) {
            String errorMsg=String.format("账户：%s 的冻结余额不足.", from_Acc.getAccountName());
            logger.info(errorMsg);
            throw new InsufficientBalanceException(errorMsg);
        }
        BigDecimal from_ca, to_ca, exchangeRate_HKD, toAmount;
        from_ca = from_Acc.getLockBalance() == null ? BigDecimal.ZERO : from_Acc.getLockBalance();
        from_Acc.setLockBalance(from_ca.subtract(fromAmount));

        to_ca =  to_Acc.getBalance() == null ? BigDecimal.ZERO : to_Acc.getBalance();
        toAmount = erpExchangeApply.getExchangeAmountTo();
        if (!erpExchangeApply.getCurrencyTo().equals(platformCurrency)){
            exchangeRate_HKD = BigDecimal.ONE.divide(erpExchangeApply.getExchangeRate(),6,RoundingMode.HALF_UP);
            if (!erpExchangeApply.getCurrencyFrom().equals(platformCurrency)) {
                exchangeRate_HKD =exchangeRate_HKD.multiply(erpExchangeApply.getExchangeRateHkd()).setScale(6, RoundingMode.HALF_UP);
            }

            if (!exchangeRate_HKD.equals(to_Acc.getExchangeRate())) {
                calExhcangeRate(to_Acc, toAmount, exchangeRate_HKD);
            }
        }

        to_Acc.setBalance(to_ca.add(toAmount));
        baseMapper.updateDepositPessimistic(from_Acc);
        baseMapper.updateDepositPessimistic(to_Acc);
        erpCapitalSubLogService.createCapitalLog(fromAccId, CapitalPoolSubAccTypeEnums.FREEZE_BALANCE.getCode(), from_ca, fromAmount, from_Acc.getCurrency(), CapitalPoolItemTypeEnums.EXCAHNGE_OUT.getCode(),
                toAccId, CapitalPoolSubAccTypeEnums.AVAILABLE_BALANCE.getCode(), to_ca, toAmount, to_Acc.getCurrency(), CapitalPoolItemTypeEnums.EXCAHNGE_IN.getCode(),
                erpExchangeApply.getRemark(), CapitalPoolSourceTypeEnums.EXCAHNGE.getCode(), erpExchangeApply.getId(),erpCapitalSubLogList);
        if (erpCapitalSubLogList.size()>0){
            erpCapitalSubLogService.saveBatch(erpCapitalSubLogList);
        }
        return CapitalPoolResultEnums.SUCCESS;
    }

    private final BiPredicate<BigDecimal, BigDecimal> isBanlanceEnough = (banlance, transferAmount) -> banlance.compareTo(transferAmount) >= 0;

}
