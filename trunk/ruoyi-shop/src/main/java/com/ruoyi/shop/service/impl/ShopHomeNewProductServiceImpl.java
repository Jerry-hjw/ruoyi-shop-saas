package com.ruoyi.shop.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.shop.domain.ShopHomeNewProduct;
import com.ruoyi.shop.form.H5ProductQueryForm;
import com.ruoyi.shop.mapper.ShopHomeNewProductMapper;
import com.ruoyi.shop.model.GetRecommendModel;
import com.ruoyi.shop.model.ShopHomeNewProductExample;
import com.ruoyi.shop.service.IShopHomeNewProductService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 新鲜好物Service业务层处理
 *
 * @author ruoyi
 * @date 2021-03-02
 */
@Service
public class ShopHomeNewProductServiceImpl extends ServiceImpl<ShopHomeNewProductMapper, ShopHomeNewProduct> implements IShopHomeNewProductService {


    @Override
    public int create(List<ShopHomeNewProduct> homeNewProductList) {
        for (ShopHomeNewProduct shopHomeNewProduct : homeNewProductList) {
            shopHomeNewProduct.setRecommendStatus(1);
            shopHomeNewProduct.setSort(0);
            this.save(shopHomeNewProduct);
        }
        return homeNewProductList.size();
    }

    @Override
    public boolean updateSort(Long id, Integer sort) {
        ShopHomeNewProduct shopHomeNewProduct = new ShopHomeNewProduct();
        shopHomeNewProduct.setId(id);
        shopHomeNewProduct.setSort(sort);
        return this.updateById(shopHomeNewProduct);
    }

    @Override
    public int updateRecommendStatus(List<Long> ids, Integer recommendStatus) {
        ShopHomeNewProductExample example = new ShopHomeNewProductExample();
        example.createCriteria().andIdIn(ids);
        ShopHomeNewProduct record = new ShopHomeNewProduct();
        record.setRecommendStatus(recommendStatus);
        return baseMapper.updateByExampleSelective(record, example);
    }

    @Override
    public List<ShopHomeNewProduct> getNewProductByProductId(Long id) {
        return baseMapper.getNewProductByProductId(id);
    }

    @Override
    public List<ShopHomeNewProduct> getRecommendNewProduct() {
        return baseMapper.getRecommendNewProduct();
    }

    @Override
    public void deleteByProductId(Long id) {
        baseMapper.deleteByProductId(id);
    }

    @Override
    public TableDataInfo getRecommendList(H5ProductQueryForm queryForm) {
        if (StringUtils.isNotNull(queryForm.getPageSize()) && StringUtils.isNotNull(queryForm.getCurrentPage())) {
            PageHelper.startPage(queryForm.getCurrentPage(), queryForm.getPageSize());
        }
        TableDataInfo rspData = new TableDataInfo();
        List<GetRecommendModel> list = baseMapper.getRecommendList(queryForm);
        rspData.setRows(list);
        rspData.setTotal(new PageInfo<>(list).getTotal());
        return rspData;
    }

}
