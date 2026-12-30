package com.ruoyi.erp.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.model.domain.ErpCapitalDW;
import com.ruoyi.model.ErpCapitalDWModel;
import com.ruoyi.model.ErpCapitalOutlayModel;

import java.util.List;

/**
 * 资金池：存款/提现單Mapper接口
 *
 * @author ruoyi
 * @date 2023-02-15
 */
public interface ErpCapitalDWMapper extends BaseMapper<ErpCapitalDW> {

    ErpCapitalDWModel getDetails(Long id);

    List<ErpCapitalDWModel> getListByQuery(ErpCapitalDWModel erpCapitalDW);

    List<ErpCapitalOutlayModel> getListOutlay(ErpCapitalDWModel erpCapitalDW);
}
