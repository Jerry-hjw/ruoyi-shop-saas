package com.ruoyi.tx.mapper;

import com.ruoyi.tx.domain.TxRate;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import java.util.List;

/**
 * 货币汇率Mapper接口
 *
 * @author ruoyi
 * @date 2021-07-26
 */
public interface TxRateMapper extends BaseMapper<TxRate> {

    List<TxRate> getTxRate();
}
