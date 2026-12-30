package com.ruoyi.erp.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.model.domain.ErpCapitalPool;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.List;

/**
 * 资金池Mapper接口
 *
 * @author ruoyi
 * @date 2023-02-14
 */
public interface ErpCapitalPoolMapper extends BaseMapper<ErpCapitalPool> {
    ErpCapitalPool selectByIdForUpdate(@Param("id") long id);

    void updateDepositPessimistic(ErpCapitalPool erpCapitalPool);

    BigDecimal getSumBalance();

    List<ErpCapitalPool> queryList(ErpCapitalPool erpCapitalPool);
}
