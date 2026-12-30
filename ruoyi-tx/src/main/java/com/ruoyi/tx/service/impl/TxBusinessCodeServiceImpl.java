package com.ruoyi.tx.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.tx.domain.TxBusinessCode;
import com.ruoyi.tx.mapper.TxBusinessCodeMapper;
import com.ruoyi.tx.service.ITxBusinessCodeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
public class TxBusinessCodeServiceImpl extends ServiceImpl<TxBusinessCodeMapper, TxBusinessCode> implements ITxBusinessCodeService {


    @Autowired
    private TxBusinessCodeMapper txBusinessCodeMapper;

    public List<TxBusinessCode> list(TxBusinessCode txBusinessCode){
        List<TxBusinessCode> txBusinessCodes = txBusinessCodeMapper.selectBusinessList(txBusinessCode);
        return txBusinessCodes;
    }

    public int insertBusinessCode(TxBusinessCode txBusinessCode){
        txBusinessCode.setCreateTime(new Date());
        return txBusinessCodeMapper.insert(txBusinessCode);
    }

    public String importBusinessCode(List<TxBusinessCode> businessCodeList){
        for (TxBusinessCode businessCode : businessCodeList){
            this.insertBusinessCode(businessCode);
        }
        return "导入成功";
    }
}
