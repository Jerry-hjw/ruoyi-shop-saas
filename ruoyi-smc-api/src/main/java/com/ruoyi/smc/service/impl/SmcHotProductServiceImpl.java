package com.ruoyi.smc.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.ruoyi.common.annotation.DataSource;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.DataSourceType;
import com.ruoyi.shop.domain.ShopHomeNewProduct;
import com.ruoyi.smc.mapper.SmcHotProductMapper;
import com.ruoyi.smc.model.SmcHighCommissionModel;
import com.ruoyi.smc.model.SmcHotProductModel;
import com.ruoyi.smc.service.ISmcHotProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class SmcHotProductServiceImpl extends ServiceImpl<SmcHotProductMapper, ShopHomeNewProduct> implements ISmcHotProductService {

    @Autowired
    private SmcHotProductMapper hotProductMapper;

    @Override
    public TableDataInfo getHotList(Integer franchiseeType, BigDecimal shareRatio, Integer pageIndex, Integer pageSize) {
        return getHot(franchiseeType, shareRatio, pageIndex, pageSize);
    }


    @Override
    public TableDataInfo getHighCommissionList(Integer franchiseeType, Integer pageIndex, Integer pageSize) {
        return getHighCommission(franchiseeType, pageIndex, pageSize);
    }


    @Override
    public SmcHighCommissionModel getHighCommissionProduct(Integer franchiseeType, Long productId, Integer warehouseType) {
        return hotProductMapper.getHighCommissionProduct(franchiseeType, productId, warehouseType);
    }


    //================================================================================
    private TableDataInfo getHot(Integer franchiseeType, BigDecimal shareRatio, Integer pageIndex, Integer pageSize){
        if (pageIndex != null && pageSize != null) {
            PageHelper.startPage(pageIndex, pageSize);
        }

        TableDataInfo table = new TableDataInfo();
        List<SmcHotProductModel> list = hotProductMapper.getHotList(franchiseeType, shareRatio);
        table.setRows(list);
        table.setTotal(new PageInfo(list).getTotal());
        return table;
    }

    private TableDataInfo getHighCommission(Integer franchiseeType, Integer pageIndex, Integer pageSize){
        if (pageIndex != null && pageSize != null) {
            PageHelper.startPage(pageIndex, pageSize);
        }

        TableDataInfo table = new TableDataInfo();
        List<SmcHighCommissionModel> list = hotProductMapper.getHighCommissionList(franchiseeType);
        table.setRows(list);
        table.setTotal(new PageInfo(list).getTotal());
        return table;
    }



}
