package com.ruoyi.smc.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.annotation.DataSource;
import com.ruoyi.common.enums.DataSourceType;
import com.ruoyi.shop.domain.ShopBrand;
import com.ruoyi.smc.mapper.SmcBrandMapper;
import com.ruoyi.smc.model.SmcBrandListModel;
import com.ruoyi.smc.service.ISmcBrandService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SmcBrandServiceImpl extends ServiceImpl<SmcBrandMapper, ShopBrand> implements ISmcBrandService {

    @Autowired
    private SmcBrandMapper brandMapper;

    @Override
    public List<SmcBrandListModel> getBrands() {
        return brandMapper.getBrands();
    }

    //============================private=================================


}
