package com.ruoyi.erp.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.model.domain.ErpCapitalSubLog;
import com.ruoyi.erp.mapper.ErpCapitalSubLogMapper;
import com.ruoyi.erp.service.IErpCapitalSubLogService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 资金池:子流水Service业务层处理
 *
 * @author ruoyi
 * @date 2023-02-15
 */
@Service
public class ErpCapitalSubLogServiceImpl extends ServiceImpl<ErpCapitalSubLogMapper, ErpCapitalSubLog> implements IErpCapitalSubLogService {

    @Override
    @Transactional
    public void createCapitalLog(Long fromAccId, int fromSubAccount, BigDecimal formBeforeCA, BigDecimal fromTransAmount, String fromCurrency, int fromItemType,
                                 Long toAccId, int toSubAccount, BigDecimal toBeforeCA, BigDecimal toTransAmount, String toCurrency, int toItemType,
                                 String remark, int sourceType, Long sourceID) {
        List<ErpCapitalSubLog> erpCapitalSubLogList = new ArrayList<>();
        createCapitalLog(fromAccId, fromSubAccount, formBeforeCA, fromTransAmount, fromCurrency, fromItemType, toAccId,
                toSubAccount, toBeforeCA, toTransAmount, toCurrency, toItemType, remark, sourceType, sourceID,erpCapitalSubLogList);
        if (erpCapitalSubLogList.size() > 0) {
            saveBatch(erpCapitalSubLogList);
        }

    }

    @Override
    public void createCapitalLog(Long fromAccId, int fromSubAccount, BigDecimal formBeforeCA, BigDecimal fromTransAmount, String fromCurrency, int fromItemType,
                                 Long toAccId, int toSubAccount, BigDecimal toBeforeCA, BigDecimal toTransAmount, String toCurrency, int toItemType, String remark,
                                 int sourceType, Long sourceID, List<ErpCapitalSubLog> erpCapitalSubLogList) {

        if (fromAccId != null) {
            ErpCapitalSubLog erpCapitalSubLog_From = new ErpCapitalSubLog();
            erpCapitalSubLog_From.setAccountId(fromAccId);
            erpCapitalSubLog_From.setSubAccount(fromSubAccount);
            erpCapitalSubLog_From.setSettleDay(new Date());
            erpCapitalSubLog_From.setSourceId(sourceID);
            erpCapitalSubLog_From.setSourceType(sourceType);
            erpCapitalSubLog_From.setItemType(fromItemType);
            erpCapitalSubLog_From.setCurrency(fromCurrency);
            erpCapitalSubLog_From.setBeforeCa(formBeforeCA);
            erpCapitalSubLog_From.setCredit(fromTransAmount.negate());
            erpCapitalSubLog_From.setAfterCa(formBeforeCA.subtract(fromTransAmount));
            erpCapitalSubLog_From.setRemark(remark);
            erpCapitalSubLogList.add(erpCapitalSubLog_From);
        }

        if (toAccId != null) {
            ErpCapitalSubLog erpCapitalSubLog_to = new ErpCapitalSubLog();
            erpCapitalSubLog_to.setAccountId(toAccId);
            erpCapitalSubLog_to.setSubAccount(toSubAccount);
            erpCapitalSubLog_to.setSettleDay(new Date());
            erpCapitalSubLog_to.setSourceId(sourceID);
            erpCapitalSubLog_to.setSourceType(sourceType);
            erpCapitalSubLog_to.setItemType(toItemType);
            erpCapitalSubLog_to.setCurrency(toCurrency);
            erpCapitalSubLog_to.setBeforeCa(toBeforeCA);
            erpCapitalSubLog_to.setDebit(toTransAmount);
            erpCapitalSubLog_to.setAfterCa(toBeforeCA.add(toTransAmount));
            erpCapitalSubLog_to.setRemark(remark);
            erpCapitalSubLogList.add(erpCapitalSubLog_to);
        }
    }

    @Override
    public List<ErpCapitalSubLog> selectList(ErpCapitalSubLog erpCapitalSubLog) {
        return baseMapper.getList(erpCapitalSubLog);
    }
}
