package com.ruoyi.erp.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.erp.common.enums.CapitalPoolResultEnums;
import com.ruoyi.erp.common.enums.CapitalPoolSourceTypeEnums;
import com.ruoyi.model.domain.*;
import com.ruoyi.model.ErpCapitalPoolSummaryModel;
import com.ruoyi.model.domain.*;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;


/**
 * 资金池Service接口
 *
 * @author ruoyi
 * @date 2023-02-14
 */
public interface IErpCapitalPoolService extends IService<ErpCapitalPool> {
    /**
     *汇款
     * @param erpPurchasePaymentApply
     * @return
     */
    @Transactional(isolation = Isolation.READ_COMMITTED, rollbackFor = Exception.class)
    CapitalPoolResultEnums Remittance(ErpPurchasePaymentApply erpPurchasePaymentApply);


    /**
     * 转账
     * @param erpCapitalTransfer
     * @return
     */
    @Transactional(isolation = Isolation.READ_COMMITTED, rollbackFor = Exception.class)
    CapitalPoolResultEnums transferPessimistic(ErpCapitalTransfer erpCapitalTransfer);

    /**
     * 存入
     * @param erpCapitalDW
     * @return
     */
    @Transactional(isolation = Isolation.READ_COMMITTED, rollbackFor = Exception.class)
    CapitalPoolResultEnums deposite(ErpCapitalDW erpCapitalDW);

    /**
     *提现
     * @param erpCapitalDW
     * @return
     */
    @Transactional(isolation = Isolation.READ_COMMITTED, rollbackFor = Exception.class)
    CapitalPoolResultEnums withdraw(ErpCapitalDW erpCapitalDW);

    /**
     * 换汇
     * @param erpExchangeApply
     * @return
     */
    @Transactional(isolation = Isolation.READ_COMMITTED, rollbackFor = Exception.class)
    CapitalPoolResultEnums Exchange(ErpExchangeApply erpExchangeApply);

    /**
     * 冻结金额
     * @param AccId 资金池账号
     * @param freezeAmount 冻结金额
     * @param sourceTypeEnum 类型
     * @param SourceID
     * @return
     */
    @Transactional(isolation = Isolation.READ_COMMITTED, rollbackFor = Exception.class)
    CapitalPoolResultEnums FreezeAmount(long AccId, BigDecimal freezeAmount, CapitalPoolSourceTypeEnums sourceTypeEnum, long SourceID);

    /**
     *冻结金额  汇率
     * @param AccId
     * @param freezeAmount
     * @param sourceTypeEnum
     * @param SourceID
     * @return
     */
    @Transactional(isolation = Isolation.READ_COMMITTED, rollbackFor = Exception.class)
    BigDecimal FreezeAmountReturnRate(long AccId, BigDecimal freezeAmount, CapitalPoolSourceTypeEnums sourceTypeEnum, long SourceID);

    /**
     *解冻金额
     * @param AccId
     * @param freezeAmount
     * @param sourceTypeEnum
     * @param SourceID
     * @return
     */
    @Transactional(isolation = Isolation.READ_COMMITTED, rollbackFor = Exception.class)
    CapitalPoolResultEnums UnfreezeAmount(long AccId, BigDecimal freezeAmount, CapitalPoolSourceTypeEnums sourceTypeEnum, long SourceID);

    /***
     * 资金池列表
     * @param erpCapitalPool
     * @return
     */
    List<ErpCapitalPool> selectList(ErpCapitalPool erpCapitalPool);
    /**
     * 检查账号是否存在
     * @param id
     * @param accountNo
     * @return
     */
    Boolean checkAccountNo(Long id ,String accountNo);

    /**
     * 修改资金池
     * @param erpCapitalPool
     * @return
     */
    boolean updateErpCapitalPool(ErpCapitalPool erpCapitalPool);

    /**
     * 获取资金池账号汇总数据
     * @return
     */
    List<ErpCapitalPoolSummaryModel> summaryList();
}
