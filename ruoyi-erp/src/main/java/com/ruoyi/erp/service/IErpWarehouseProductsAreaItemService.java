package com.ruoyi.erp.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.model.domain.ErpWarehouseProductsAreaItem;
import com.ruoyi.erp.form.WarehouseProductAreaQueryForm;

import java.util.List;

/**
 * 【仓库区域】Service接口
 *
 * @author ruoyi
 * @date 2022-01-18
 */
public interface IErpWarehouseProductsAreaItemService extends IService<ErpWarehouseProductsAreaItem> {

    List<ErpWarehouseProductsAreaItem> getList(WarehouseProductAreaQueryForm queryForm);

    int countList(WarehouseProductAreaQueryForm queryForm);
}
