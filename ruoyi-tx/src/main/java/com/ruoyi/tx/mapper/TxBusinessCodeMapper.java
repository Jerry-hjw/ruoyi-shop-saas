package com.ruoyi.tx.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.tx.domain.TxBusinessCode;
import java.util.List;

public interface TxBusinessCodeMapper extends BaseMapper<TxBusinessCode> {

    List<TxBusinessCode> selectBusinessList(TxBusinessCode txBusinessCode);

}
