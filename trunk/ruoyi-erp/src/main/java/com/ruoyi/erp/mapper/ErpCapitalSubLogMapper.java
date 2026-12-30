package com.ruoyi.erp.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.model.domain.ErpCapitalSubLog;

import java.util.List;

/**
 * 资金池:子流水Mapper接口
 *
 * @author ruoyi
 * @date 2023-02-15
 */
public interface ErpCapitalSubLogMapper extends BaseMapper<ErpCapitalSubLog> {

    List<ErpCapitalSubLog> getList(ErpCapitalSubLog erpCapitalSubLog);
}
