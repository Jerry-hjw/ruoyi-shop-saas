package com.ruoyi.tx.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.tx.domain.TxBusinessCode;

import java.util.List;

public interface ITxBusinessCodeService extends IService<TxBusinessCode> {

    List<TxBusinessCode> list(TxBusinessCode txBusinessCode);

    int insertBusinessCode(TxBusinessCode txBusinessCode);

    String importBusinessCode(List<TxBusinessCode> businessCodeList);

}
