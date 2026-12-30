package com.ruoyi.tx.mapper;

import com.ruoyi.tx.domain.TxBankInfo;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import java.util.List;

/**
 * 银行信息Mapper接口
 *
 * @author ruoyi
 * @date 2021-07-07
 */
public interface TxBankInfoMapper extends BaseMapper<TxBankInfo> {

    List<TxBankInfo> getTxBankInfo();

    List<TxBankInfo> getList(TxBankInfo txBankInfo);
}
