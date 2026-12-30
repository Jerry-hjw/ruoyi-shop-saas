package com.ruoyi.erp.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.model.domain.ErpArea;
import com.ruoyi.model.domain.ErpWarehouse;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 仓库Mapper接口
 *
 * @author ruoyi
 * @date 2021-04-09
 */
public interface ErpWarehouseMapper extends BaseMapper<ErpWarehouse> {

    List<ErpArea> selectAreaList(Long warehouseId);


    ErpWarehouse getByTypeAndAreaId(@Param("warehouseType") Integer warehouseType, @Param("areaId") Long areaId);

    Long checkWarhouseUsed(Long warehouseId);
}
