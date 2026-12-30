package com.ruoyi.tx.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.tx.domain.TxMcc;

import java.util.List;

/**
 * Mcc行业代码 Mapper接口
 *
 * @author ruoyi
 * @date 2020-08-13
 */
public interface TxMccMapper extends BaseMapper<TxMcc> {

    List<TxMcc> selectMccList(TxMcc txMcc);
}
