package com.ruoyi.erp.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.model.domain.ErpUnit;
import com.ruoyi.model.ErpCountPurchaseDtlModel;

import java.util.List;

/**
 * 计量单位Mapper接口
 *
 * @author ruoyi
 * @date 2021-04-08
 */
public interface ErpUnitMapper extends BaseMapper<ErpUnit> {
    List<ErpCountPurchaseDtlModel> countPurchaseDtl();
}
