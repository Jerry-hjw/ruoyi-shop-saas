package com.ruoyi.erp.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.model.domain.ErpArea;
import com.ruoyi.erp.mapper.ErpAreaMapper;
import com.ruoyi.model.AreaModel;
import com.ruoyi.erp.service.IErpAreaService;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 商城地区Service业务层处理
 *
 * @author ruoyi
 * @date 2021-04-13
 */
@Service
public class ErpAreaServiceImpl extends ServiceImpl<ErpAreaMapper, ErpArea> implements IErpAreaService {

    @Override
    public Map<String, String> getAreaListByLevel(Integer level) {

        Map<String, String> areaMap = new HashMap<>();

        if (level == null) {
            return areaMap;
        }

        LambdaQueryWrapper<ErpArea> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ErpArea::getLevel, level);

        List<ErpArea> areaList = baseMapper.selectList(queryWrapper);

        if (CollectionUtils.isEmpty(areaList)) {
            return areaMap;
        }

        for (ErpArea area : areaList) {
            areaMap.put(String.valueOf(area.getId()), area.getName());
        }

        return areaMap;
    }

    @Override
    public Map<String, String> listUnuseArea(int level, int warehouseType) {
        Map<String, String> areaMap = new HashMap<>();

        List<ErpArea> areaList = baseMapper.listUnuseArea(level, warehouseType);

        if (CollectionUtils.isEmpty(areaList)) {
            return areaMap;
        }

        for (ErpArea area : areaList) {
            areaMap.put(String.valueOf(area.getId()), area.getName());
        }

        return areaMap;
    }

    @Override
    public List<AreaModel> getAreaModelList() {
        return baseMapper.getAreaModelList();
    }

}
