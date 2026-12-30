package com.ruoyi.erp.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.model.domain.ErpCapitalSubLog;

import java.math.BigDecimal;
import java.util.List;

/**
 * 资金池:子流水Service接口
 *
 * @author ruoyi
 * @date 2023-02-15
 */
public interface IErpCapitalSubLogService extends IService<ErpCapitalSubLog> {

    void createCapitalLog(Long fromAccId, int fromSubAccount, BigDecimal formBeforeCA, BigDecimal fromTransAmount, String fromCurrency, int fromItemType,
                          Long toAccId, int toSubAccount, BigDecimal toBeforeCA, BigDecimal toTransAmount, String toCurrency, int toItemType, String remark,
                          int sourceType, Long sourceID);
    void createCapitalLog(Long fromAccId, int fromSubAccount, BigDecimal formBeforeCA, BigDecimal fromTransAmount, String fromCurrency, int fromItemType,
                          Long toAccId, int toSubAccount, BigDecimal toBeforeCA, BigDecimal toTransAmount, String toCurrency, int toItemType, String remark,
                          int sourceType, Long sourceID,List<ErpCapitalSubLog> erpCapitalSubLogList);
    List<ErpCapitalSubLog> selectList(ErpCapitalSubLog erpCapitalSubLog);
}
