package com.ruoyi.tx.service;

import com.ruoyi.tx.domain.TxBankInfo;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * 银行信息Service接口
 *
 * @author ruoyi
 * @date 2021-07-07
 */
public interface ITxBankInfoService extends IService<TxBankInfo> {

    List<TxBankInfo> getBankInfo();

    List<TxBankInfo> getListByBankType(String bankType);

    List<TxBankInfo> queryList(TxBankInfo txBankInfo);
}
