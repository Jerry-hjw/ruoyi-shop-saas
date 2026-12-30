package com.ruoyi.erp.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.model.domain.ErpPlatform;
import com.ruoyi.model.PlatformListModel;

import java.util.List;

/**
 * 平台Service接口
 *
 * @author ruoyi
 * @date 2023-04-21
 */
public interface IErpPlatformService extends IService<ErpPlatform> {

    ErpPlatform getByTips(String abbreviation);
    long getDefaultWarehouseID(Integer warehouseType);
    List<PlatformListModel> getList(String current);
}
