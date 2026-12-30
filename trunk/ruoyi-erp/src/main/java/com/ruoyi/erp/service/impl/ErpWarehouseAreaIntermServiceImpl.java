package com.ruoyi.erp.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.model.domain.ErpWarehouse;
import com.ruoyi.model.domain.ErpWarehouseAreaInterm;
import com.ruoyi.erp.mapper.ErpWarehouseAreaIntermMapper;
import com.ruoyi.erp.mapper.ErpWarehouseMapper;
import com.ruoyi.erp.service.IErpWarehouseAreaIntermService;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 提货地点Service业务层处理
 *
 * @author ruoyi
 * @date 2021-06-02
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Service
public class ErpWarehouseAreaIntermServiceImpl extends ServiceImpl<ErpWarehouseAreaIntermMapper, ErpWarehouseAreaInterm>
        implements IErpWarehouseAreaIntermService {

    private final ErpWarehouseAreaIntermMapper warehouseAreaIntermMapper;

    private final ErpWarehouseMapper warehouseMapper;

    @Override
    public boolean saveTakeArea(ErpWarehouseAreaInterm warehouseAreaInterm) throws Exception {

        Map<String, Object> queryMap = new HashMap<>();
        queryMap.put("is_main_warehouse", 1);
        queryMap.put("take_area_id", warehouseAreaInterm.getTakeAreaId());
        List<ErpWarehouseAreaInterm> list = warehouseAreaIntermMapper.selectByMap(queryMap);

        if (warehouseAreaInterm.getId() != null) {
            ErpWarehouseAreaInterm areaInterm = warehouseAreaIntermMapper.selectById(warehouseAreaInterm.getId());
            if (areaInterm == null) {
                return false;
            }
            if (warehouseAreaInterm.getIsMainWarehouse() == 1) {// 主要提货点
                if (CollectionUtils.isEmpty(list)) {
                    return warehouseAreaIntermMapper.updateById(warehouseAreaInterm) > 0;
                } else {
                    if (list.size() == 1 && Objects.equals(list.get(0).getWarehouseId(), warehouseAreaInterm.getWarehouseId())) {
                        return warehouseAreaIntermMapper.updateById(warehouseAreaInterm) > 0;
                    } else {
                        ErpWarehouse warehouse = warehouseMapper.selectById(list.get(0).getWarehouseId());
                        throw new Exception("此提货地区已被编号为" + warehouse.getId() + "的" + warehouse.getName() + "设为主要提货地区");
                    }
                }
            } else {
                return warehouseAreaIntermMapper.updateById(warehouseAreaInterm) > 0;
            }
        } else {
            if (warehouseAreaInterm.getIsMainWarehouse() == 1 &&
                    !CollectionUtils.isEmpty(list) && !Objects.equals(list.get(0).getWarehouseId(), warehouseAreaInterm.getWarehouseId())) {
                ErpWarehouse warehouse = warehouseMapper.selectById(list.get(0).getWarehouseId());
                throw new Exception("此提货地区已被编号为" + warehouse.getId() + "的" + warehouse.getName() + "设为主要提货地区");
            }
            return warehouseAreaIntermMapper.insert(warehouseAreaInterm) > 0;
        }

    }

    @Override
    public ErpWarehouseAreaInterm getByWarehouseId(Long warehouseId) {
        LambdaQueryWrapper<ErpWarehouseAreaInterm> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ErpWarehouseAreaInterm::getWarehouseId, warehouseId);
        return warehouseAreaIntermMapper.selectOne(queryWrapper);
    }

}
