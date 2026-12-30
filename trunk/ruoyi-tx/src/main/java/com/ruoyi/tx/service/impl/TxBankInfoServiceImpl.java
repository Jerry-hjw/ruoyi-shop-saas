package com.ruoyi.tx.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.tx.mapper.TxBankInfoMapper;
import com.ruoyi.tx.domain.TxBankInfo;
import com.ruoyi.tx.service.ITxBankInfoService;

import java.util.List;

/**
 * 银行信息Service业务层处理
 *
 * @author ruoyi
 * @date 2021-07-07
 */
@Service
public class TxBankInfoServiceImpl extends ServiceImpl<TxBankInfoMapper, TxBankInfo> implements ITxBankInfoService {

    private TxBankInfoMapper txBankInfoMapper;

    @Override
    public List<TxBankInfo> getBankInfo() {
        return txBankInfoMapper.getTxBankInfo();
    }

    @Override
    public List<TxBankInfo> getListByBankType(String bankType) {
        LambdaQueryWrapper<TxBankInfo> queryWrapper = new LambdaQueryWrapper<TxBankInfo>();
        queryWrapper.like(TxBankInfo::getBankType,bankType);
        queryWrapper.orderByAsc(TxBankInfo::getSort);
        return this.list(queryWrapper);
    }

    @Override
    public List<TxBankInfo> queryList(TxBankInfo txBankInfo) {
        return baseMapper.getList(txBankInfo);
    }
}
