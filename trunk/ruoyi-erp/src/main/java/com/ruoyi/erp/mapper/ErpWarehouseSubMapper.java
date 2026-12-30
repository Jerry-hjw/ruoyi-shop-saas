package com.ruoyi.erp.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.model.domain.ErpWarehouseSub;
import com.ruoyi.model.ErpWarehouseSubModel;

import java.util.List;

/**
 * 【子仓库】Mapper接口
 *
 * @author ruoyi
 * @date 2021-12-01
 */
public interface ErpWarehouseSubMapper extends BaseMapper<ErpWarehouseSub> {

    List<ErpWarehouseSubModel> selectModelList(ErpWarehouseSubModel erpWarehouseSubModel);

}
