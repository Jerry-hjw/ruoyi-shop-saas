package com.ruoyi.tx.service.impl;

import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.tx.domain.TxCurrency;
import com.ruoyi.tx.mapper.TxCurrencyMapper;
import com.ruoyi.tx.service.ITxCurrencyService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.Date;
import java.util.List;


/**
 * 货币代码管理 Service业务层处理
 *
 * @author ruoyi
 * @date 2020-08-12
 */
@Service
public class TxCurrencyServiceImpl extends ServiceImpl<TxCurrencyMapper, TxCurrency> implements ITxCurrencyService{

    @Autowired
    private TxCurrencyMapper txCurrencyMapper;

    @Override
    public List<TxCurrency> list(TxCurrency txCurrency) {
        return txCurrencyMapper.selectCurrencyList(txCurrency);
    }

    @Override
    public TxCurrency getById(Long currencyId) {
        return txCurrencyMapper.selectById(currencyId);
    }

    @Override
    public int insertCurrency(TxCurrency txCurrency) {
        txCurrency.setCreateTime(new Date());
        txCurrency.setStatus("0");
        int rows = txCurrencyMapper.insert(txCurrency);
        return rows;
    }

    @Override
    public int updateCurrencyById(TxCurrency txCurrency) {
        txCurrency.setUpdateTime(new Date());
        TxCurrency currency = this.txCurrencyMapper.selectById(txCurrency.getId());
        BeanUtils.copyProperties(txCurrency, currency);
        return txCurrencyMapper.updateById(currency);
    }

    @Override
    public int deleteByIds(Long[] currencyIds) {
        List<Long> longList = Arrays.asList(currencyIds);
        return txCurrencyMapper.deleteBatchIds(longList);
    }

}
