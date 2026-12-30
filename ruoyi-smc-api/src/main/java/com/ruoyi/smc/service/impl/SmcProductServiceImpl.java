package com.ruoyi.smc.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.ruoyi.common.annotation.DataSource;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.DataSourceType;
import com.ruoyi.shop.domain.ShopProduct;
import com.ruoyi.smc.mapper.SmcProductMapper;
import com.ruoyi.smc.model.SmcHotProductModel;
import com.ruoyi.smc.model.SmcProductDetailModel;
import com.ruoyi.smc.model.SmcProductListModel;
import com.ruoyi.smc.service.ISmcProductService;
import org.apache.ibatis.annotations.Param;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class SmcProductServiceImpl extends ServiceImpl<SmcProductMapper, ShopProduct> implements ISmcProductService {

    @Autowired
    SmcProductMapper productMapper;

    @Override
    public SmcProductDetailModel getDetail(Integer franchiseeType, BigDecimal shareRatio,Long id, Integer warehouseType) {
        return productMapper.getProductDetail(franchiseeType, shareRatio, id, warehouseType);
    }

    @Override
    public SmcProductDetailModel getDetailByActivity(Integer franchiseeType, BigDecimal shareRatio,Long id) {
        return productMapper.getProductDetailByActivity(franchiseeType, shareRatio, id);
    }

    @Override
    public SmcProductDetailModel getDetailBySeckill( BigDecimal shareRatio,Long id) {
        return productMapper.getProductDetailBySeckill( shareRatio, id);
    }

    @Override
    public TableDataInfo searchProduct(Integer franchiseeType, BigDecimal shareRatio, Integer pageIndex, Integer pageSize, Integer[] warehouseType, Boolean sortByComprehensive,
                                       Boolean isSortBySalesDesc, Boolean isSortByPriceAsc, Boolean isSortByCreateTimeDesc, String searchValue, BigDecimal minPrice, BigDecimal maxPrice, Long[] brandId, Long[] categoryId) {
        return search(franchiseeType, shareRatio, pageIndex, pageSize, warehouseType, sortByComprehensive, isSortBySalesDesc, isSortByPriceAsc, isSortByCreateTimeDesc, searchValue, minPrice, maxPrice, brandId, categoryId);
    }

    //===================================private=======================================
    private TableDataInfo search(Integer franchiseeType, BigDecimal shareRatio, Integer pageIndex, Integer pageSize, Integer[] warehouseType, Boolean sortByComprehensive,
                                            Boolean isSortBySalesDesc, Boolean isSortByPriceAsc, Boolean isSortByCreateTimeDesc, String searchValue, BigDecimal minPrice, BigDecimal maxPrice,  Long[] brandId, Long[] categoryId){
        if (pageIndex != null && pageSize != null) {
            PageHelper.startPage(pageIndex, pageSize);
        }

        TableDataInfo table = new TableDataInfo();
        List<SmcProductListModel> list = productMapper.searchProduct(franchiseeType, shareRatio, warehouseType, brandId, categoryId, searchValue, minPrice, maxPrice, sortByComprehensive,  isSortByPriceAsc, isSortBySalesDesc, isSortByCreateTimeDesc);
        table.setRows(list);
        table.setTotal(new PageInfo(list).getTotal());
        return table;
    }
}
