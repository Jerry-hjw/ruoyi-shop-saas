package com.ruoyi.erp.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.model.domain.ErpExchangeApply;
import com.ruoyi.model.ErpExchangeApplyModel;

import java.util.List;

/**
 * 计划换汇Mapper接口
 *
 * @author ruoyi
 * @date 2023-02-15
 */
public interface ErpExchangeApplyMapper extends BaseMapper<ErpExchangeApply> {

    List<ErpExchangeApplyModel> getList(ErpExchangeApplyModel model);

    ErpExchangeApplyModel getDetails(Long id);
}
