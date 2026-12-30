package com.ruoyi.tx.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.tx.domain.TxCurrency;

import java.util.List;

/**
 * 货币代码管理 Mapper接口
 *
 * @author ruoyi
 * @date 2020-08-12
 */
public interface TxCurrencyMapper extends BaseMapper<TxCurrency> {

    public List<TxCurrency> selectCurrencyList(TxCurrency txCurrency);

}
