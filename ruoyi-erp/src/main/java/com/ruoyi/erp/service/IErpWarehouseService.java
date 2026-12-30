package com.ruoyi.erp.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.model.domain.ErpArea;
import com.ruoyi.model.domain.ErpWarehouse;
import com.ruoyi.model.domain.ErpWarehouseProducts;

import java.util.List;
import java.util.Map;

/**
 * 仓库Service接口
 *
 * @author ruoyi
 * @date 2021-04-09
 */
public interface IErpWarehouseService extends IService<ErpWarehouse> {

    /**
     * 获取所有的仓库记录
     *
     * @return Map(key : id, value : name)
     */
    Map<String, String> getIdAndNameList();

    /**
     * 跟据 warehouseId 查询AREA 数据
     *
     * @param warehouseId
     * @return
     */
    List<ErpArea> selectAreaList(Long warehouseId);

    /**
     * 保存仓库配送地区列表
     *
     * @param areaIdList  地区ID 列表
     * @param warehouseId 仓库ID
     * @return
     */
    boolean saveWarehouseArea(List<Long> areaIdList, Long warehouseId);

    /**
     * 根据仓库类型和地区查询具体仓库
     *
     * @param warehouseType 仓库类型
     * @param areaId        地区ID
     * @return
     */
    ErpWarehouse getByTypeAndAreaId(Integer warehouseType, Long areaId);

    boolean deleteWarehouse(Long warehouseId);

    ErpWarehouse getByCode(String code);

    String buildRfid(String productRfid, ErpWarehouseProducts warehouseProducts);

    Integer getWarehouseType(Long warehouseId);
}
