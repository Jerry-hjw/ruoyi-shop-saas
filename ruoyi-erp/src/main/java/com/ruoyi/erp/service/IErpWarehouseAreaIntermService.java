package com.ruoyi.erp.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.model.domain.ErpWarehouseAreaInterm;

/**
 * 【请填写功能名称】Service接口
 *
 * @author ruoyi
 * @date 2021-06-02
 */
public interface IErpWarehouseAreaIntermService extends IService<ErpWarehouseAreaInterm> {
    boolean saveTakeArea(ErpWarehouseAreaInterm warehouseAreaInterm) throws Exception;

    ErpWarehouseAreaInterm getByWarehouseId(Long warehouseId);
}
