package com.ruoyi.tx.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.tx.domain.TxMcc;

import java.util.List;

/**
 * Mcc行业代码 Service接口
 *
 * @author ruoyi
 * @date 2020-08-13
 */
public interface ITxMccService extends IService<TxMcc> {

    public List<TxMcc> list(TxMcc txMcc);

    public int insertMcc(TxMcc txMcc);

    public String importMcc(List<TxMcc> mccList);
}
