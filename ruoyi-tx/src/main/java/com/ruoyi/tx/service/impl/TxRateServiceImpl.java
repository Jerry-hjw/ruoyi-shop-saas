package com.ruoyi.tx.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.tx.mapper.TxRateMapper;
import com.ruoyi.tx.domain.TxRate;
import com.ruoyi.tx.service.ITxRateService;

import java.util.List;

/**
 * 货币汇率Service业务层处理
 *
 * @author ruoyi
 * @date 2021-07-26
 */
@Service
public class TxRateServiceImpl extends ServiceImpl<TxRateMapper, TxRate> implements ITxRateService {

    @Autowired
    private TxRateMapper txRateMapper;

    @Override
    public List<TxRate> getTxRates(TxRate txRate) {
        return txRateMapper.getTxRate();
    }
}
