package com.ruoyi.smc.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.annotation.DataSource;
import com.ruoyi.common.enums.DataSourceType;
import com.ruoyi.shop.domain.ShopAdvertisement;
import com.ruoyi.smc.mapper.SmcAdvertisementMapper;
import com.ruoyi.smc.model.SmcAdvertisementModel;
import com.ruoyi.smc.service.ISmcAdvertisementService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SmcAdvertisementServiceImpl extends ServiceImpl<SmcAdvertisementMapper, ShopAdvertisement> implements ISmcAdvertisementService {

    @Autowired
    SmcAdvertisementMapper advertisementMapper;

    @Override
    public List<SmcAdvertisementModel> getList() {
        return advertisementMapper.getAdvertisementList();
    }

    //==========================private====================
}
