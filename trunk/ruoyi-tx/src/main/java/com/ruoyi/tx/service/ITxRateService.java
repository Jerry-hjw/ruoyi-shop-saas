package com.ruoyi.tx.service;

import com.ruoyi.tx.domain.TxRate;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * 货币汇率Service接口
 *
 * @author ruoyi
 * @date 2021-07-26
 */
public interface ITxRateService extends IService<TxRate> {

    List<TxRate> getTxRates(TxRate txRate);

}
