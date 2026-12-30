package com.ruoyi.smc.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.shop.domain.ShopActivity;
import com.ruoyi.smc.mapper.SmcActivityMapper;
import com.ruoyi.smc.model.SmcActivityModel;
import com.ruoyi.smc.model.SmcHotProductModel;
import com.ruoyi.smc.service.ISmcActivityService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class SmcActivityServiceImpl extends ServiceImpl<SmcActivityMapper, ShopActivity> implements ISmcActivityService {

    @Autowired
    private SmcActivityMapper activityMapper;

    @Override
    public TableDataInfo getList(Integer pageIndex, Integer pageSize) {
        return getActivity(pageIndex, pageSize);
    }

    @Override
    public ShopActivity getDetail(Long id) {
        return getActivityDetail(id);
    }

    @Override
    public TableDataInfo getProductList(Long id,Integer franchiseeType, BigDecimal shareRatio, Integer pageIndex, Integer pageSize) {
        return getProducts(id, franchiseeType, shareRatio, pageIndex, pageSize);
    }

    //==========================private====================
    private TableDataInfo getActivity(Integer pageIndex, Integer pageSize){
        if (pageIndex != null && pageSize != null) {
            PageHelper.startPage(pageIndex, pageSize);
        }

        TableDataInfo table = new TableDataInfo();
        List<SmcActivityModel> list = activityMapper.getActivityList();
        table.setRows(list);
        table.setTotal(new PageInfo(list).getTotal());
        return table;
    }

    private ShopActivity getActivityDetail(Long id) {
        LambdaQueryWrapper<ShopActivity> wrapper = new LambdaQueryWrapper<ShopActivity>()
                .eq(ShopActivity::getId, id);
        return this.getOne(wrapper);
    }

    private TableDataInfo getProducts(Long id, Integer franchiseeType, BigDecimal shareRatio, Integer pageIndex, Integer pageSize){
        if (pageIndex != null && pageSize != null) {
            PageHelper.startPage(pageIndex, pageSize);
        }

        TableDataInfo table = new TableDataInfo();
        List<SmcHotProductModel> list = activityMapper.getProductList(franchiseeType, shareRatio, id);
        table.setRows(list);
        table.setTotal(new PageInfo(list).getTotal());
        return table;
    }
}
