package com.ruoyi.smc.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.annotation.DataSource;
import com.ruoyi.common.enums.DataSourceType;
import com.ruoyi.shop.domain.ShopProductCategory;
import com.ruoyi.smc.mapper.SmcCategoryMapper;
import com.ruoyi.smc.model.SmcCategoryListModel;
import com.ruoyi.smc.service.ISmcCategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SmcCategoryServiceImpl extends ServiceImpl<SmcCategoryMapper, ShopProductCategory> implements ISmcCategoryService {

    @Autowired
    private SmcCategoryMapper categoryMapper;


    @Override
    public List<SmcCategoryListModel> getCategoryList(Long parentId) {
        return categoryMapper.getCategoryList(parentId);
    }

}
