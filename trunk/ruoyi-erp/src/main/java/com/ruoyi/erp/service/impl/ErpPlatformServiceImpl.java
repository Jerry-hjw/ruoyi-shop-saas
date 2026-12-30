package com.ruoyi.erp.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.erp.common.enums.WarehouseTypeEnum;
import com.ruoyi.model.domain.ErpPlatform;
import com.ruoyi.erp.mapper.ErpPlatformMapper;
import com.ruoyi.model.PlatformListModel;
import com.ruoyi.erp.service.IErpPlatformService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 平台Service业务层处理
 *
 * @author ruoyi
 * @date 2023-04-21
 */
@Service
public class ErpPlatformServiceImpl extends ServiceImpl<ErpPlatformMapper, ErpPlatform> implements IErpPlatformService {
    @Value("${common.platformType}")
    private String platformType;
    @Override
    public ErpPlatform getByTips(String abbreviation) {
        LambdaQueryWrapper<ErpPlatform> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ErpPlatform::getAbbreviation, abbreviation);
        return this.getOne(queryWrapper);
    }
    public long getDefaultWarehouseID(Integer warehouseType) {
        ErpPlatform erpPlatform=getByTips(platformType);
        if (erpPlatform==null){
            throw new RuntimeException("系统配置文件错误，Platform Type无效");
        }
        if(warehouseType.equals(WarehouseTypeEnum.BONDED.getCode())){
            return erpPlatform.getBondedWarehouseId();
        }else{
            return erpPlatform.getDefaultWarehouseId();
        }

    }

    @Override
    public List<PlatformListModel> getList(String current) {
        return baseMapper.getList(current);
    }
}
