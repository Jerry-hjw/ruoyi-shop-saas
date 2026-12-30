package com.ruoyi.tx.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.tx.domain.TxCurrency;

import java.util.List;

/**
 * 货币代码管理 Service接口
 *
 * @author ruoyi
 * @date 2020-08-12
 */
public interface ITxCurrencyService extends IService<TxCurrency> {

    /**
     *
     * @param txCurrency
     * @return
     */
    public List<TxCurrency> list(TxCurrency txCurrency);

    public TxCurrency getById(Long currencyId);

    public int insertCurrency(TxCurrency txCurrency);

    public int updateCurrencyById(TxCurrency txCurrency);

    public int deleteByIds(Long[] currencyIds);

}
