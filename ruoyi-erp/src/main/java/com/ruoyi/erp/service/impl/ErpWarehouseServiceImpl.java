package com.ruoyi.erp.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.model.domain.ErpArea;
import com.ruoyi.model.domain.ErpWarehouse;
import com.ruoyi.model.domain.ErpWarehouseArea;
import com.ruoyi.model.domain.ErpWarehouseProducts;
import com.ruoyi.erp.mapper.ErpAreaMapper;
import com.ruoyi.erp.mapper.ErpWarehouseAreaMapper;
import com.ruoyi.erp.mapper.ErpWarehouseMapper;
import com.ruoyi.erp.service.IErpWarehouseService;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 仓库Service业务层处理
 *
 * @author ruoyi
 * @date 2021-04-09
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Service
public class ErpWarehouseServiceImpl extends ServiceImpl<ErpWarehouseMapper, ErpWarehouse> implements IErpWarehouseService {

    private final ErpWarehouseMapper erpWarehouseMapper;

    private final ErpWarehouseAreaMapper erpWarehouseAreaMapper;

    private final ErpAreaMapper erpAreaMapper;


    @Override
    public Map<String, String> getIdAndNameList() {

        Map<String, String> warehouseMap = new HashMap<>();

        LambdaQueryWrapper<ErpWarehouse> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.select(ErpWarehouse::getId, ErpWarehouse::getName, ErpWarehouse::getStatus);

        List<ErpWarehouse> ErpWarehouseList = erpWarehouseMapper.selectList(queryWrapper);

        if (CollectionUtils.isEmpty(ErpWarehouseList)) {
            return warehouseMap;
        }

        for (ErpWarehouse warehouse : ErpWarehouseList) {
            warehouseMap.put(String.valueOf(warehouse.getId()), warehouse.getName());
        }

        return warehouseMap;
    }


    @Override
    public List<ErpArea> selectAreaList(Long warehouseId) {
        return erpWarehouseMapper.selectAreaList(warehouseId);
    }


    @Override
    public boolean saveWarehouseArea(List<Long> areaIdList, Long warehouseId) {

        ErpWarehouse warehouse = erpWarehouseMapper.selectById(warehouseId);

        List<ErpArea> unuseAreaList = erpAreaMapper.listUnuseArea(1, warehouse.getType());

        List<ErpArea> warehouseAreas = erpWarehouseMapper.selectAreaList(warehouseId);


        //检查此地区是否己被同仓库类型的其他仓库绑定了
        boolean isUnuse;
        for (Long areaId : areaIdList) {
            isUnuse = false;
            for (ErpArea area : unuseAreaList) {
                if (areaId.compareTo(area.getId()) == 0) {
                    isUnuse = true;
                    break;
                }
            }
            for (ErpArea wArea : warehouseAreas) {
                if (areaId.compareTo(wArea.getId()) == 0) {
                    isUnuse = true;
                    break;
                }
            }
            if (!isUnuse) {
                return false;
            }
        }

        Map<String, Object> delMap = new HashMap<>();
        delMap.put("warehouse_id", warehouseId);
        int delResult = erpWarehouseAreaMapper.deleteByMap(delMap);

        ErpWarehouseArea warehouseArea;
        for (Long areaId : areaIdList) {
            warehouseArea = new ErpWarehouseArea();
            warehouseArea.setAreaId(areaId);
            warehouseArea.setWarehouseId(warehouseId);
            delResult = erpWarehouseAreaMapper.insert(warehouseArea);
        }

        return delResult > 0;
    }

    @Override
    public ErpWarehouse getByTypeAndAreaId(Integer warehouseType, Long areaId) {
        return erpWarehouseMapper.getByTypeAndAreaId(warehouseType, areaId);
    }


    @Override
    public boolean deleteWarehouse(Long warehouseId) {
        Long existWarehouseId = erpWarehouseMapper.checkWarhouseUsed(warehouseId);
        if (existWarehouseId != null) {
            return false;
        }

        erpWarehouseMapper.deleteById(warehouseId);
        return true;
    }


    @Override
    public ErpWarehouse getByCode(String code) {
        LambdaQueryWrapper<ErpWarehouse> lqw = new LambdaQueryWrapper<>();
        lqw.eq(ErpWarehouse::getCode, code);
        return super.getOne(lqw);
    }

    @Override
    public String buildRfid(String productRfid, ErpWarehouseProducts warehouseProducts) {
        String rfid = productRfid;
        String warehouseType = "0" + super.getById(warehouseProducts.getWarehouseId()).getType();
        String productCode = warehouseProducts.getProductCode();
        productCode = productCode.substring(productCode.length() - 5);
        rfid += warehouseType + productCode;
        rfid = StringUtils.rightPad(rfid, 24, "0");
        return rfid;
    }


    @Override
    public Integer getWarehouseType(Long warehouseId) {
        Integer warehouseType=null;
        LambdaQueryWrapper<ErpWarehouse> lqw = new LambdaQueryWrapper<>();
        lqw.select(ErpWarehouse::getType);
        lqw.eq(ErpWarehouse::getId, warehouseId);
        List<ErpWarehouse> warehouseList= list(lqw);
        if (warehouseList!=null && warehouseList.size()>0){
            warehouseType=warehouseList.get(0).getType();
        }
        return warehouseType;
    }



}
