package com.ruoyi.erp.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.model.domain.ErpWarehouseSub;
import com.ruoyi.model.ErpWarehouseSubModel;

import java.util.List;

/**
 * 【子仓库】Service接口
 *
 * @author ruoyi
 * @date 2021-12-01
 */
public interface IErpWarehouseSubService extends IService<ErpWarehouseSub> {

    List<ErpWarehouseSubModel> selectModelList(ErpWarehouseSubModel erpWarehouseSubModel);
}
