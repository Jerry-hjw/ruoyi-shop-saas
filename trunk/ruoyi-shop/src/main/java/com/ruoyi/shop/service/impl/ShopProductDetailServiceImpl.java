package com.ruoyi.shop.service.impl;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.shop.domain.ShopProductDetail;
import com.ruoyi.shop.form.H5ProductQueryForm;
import com.ruoyi.shop.mapper.ShopProductDetailMapper;
import com.ruoyi.shop.model.ShopCateProductDetailModel;
import com.ruoyi.shop.model.ShopProductDetailModel;
import com.ruoyi.shop.service.IShopProductDetailService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 仓库商品（视图） Service业务层处理
 *
 * @author ruoyi
 * @date 2021-03-10
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Service
public class ShopProductDetailServiceImpl extends ServiceImpl<ShopProductDetailMapper, ShopProductDetail> implements IShopProductDetailService {

    @Override
    public TableDataInfo getShopProductDetailTableDataInfo(H5ProductQueryForm queryForm) {
        if (StringUtils.isNotNull(queryForm.getPageSize()) && StringUtils.isNotNull(queryForm.getCurrentPage())) {
            PageHelper.startPage(queryForm.getCurrentPage(), queryForm.getPageSize());
        }
        TableDataInfo rspData = new TableDataInfo();
        List<ShopProductDetailModel> list = this.baseMapper.selectShopProductDetailModelList(queryForm);
        rspData.setRows(list);
        rspData.setTotal(new PageInfo<>(list).getTotal());
        return rspData;
    }

    @Override
    public List<ShopCateProductDetailModel> getCateProductList(Integer[] warehoustTypes, Integer catePageSize, Integer productPageSize) {
        return baseMapper.getCateProductList(StringUtils.strip(JSON.toJSONString(warehoustTypes), "[]"), catePageSize, productPageSize);
    }

    @Override
    public ShopProductDetail getByProductId(Long productId, Integer warehouseType) {
        LambdaQueryWrapper<ShopProductDetail> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ShopProductDetail::getProductId, productId);
        queryWrapper.eq(ShopProductDetail::getWarehouseType, warehouseType);
        return this.getOne(queryWrapper);
    }

}
