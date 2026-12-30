package com.ruoyi.shop.service.impl;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.shop.domain.ShopBrand;
import com.ruoyi.shop.domain.ShopHomeBrand;
import com.ruoyi.shop.domain.ShopProduct;
import com.ruoyi.shop.domain.ShopProductCategory;
import com.ruoyi.shop.mapper.ShopBrandMapper;
import com.ruoyi.shop.model.ShopProductCategoryBrandModel;
import com.ruoyi.shop.service.IShopBrandService;
import com.ruoyi.shop.service.IShopHomeBrandService;
import com.ruoyi.shop.service.IShopProductCategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * 商城產品品牌Service业务层处理
 *
 * @author ruoyi
 * @date 2020-12-11
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Service
public class ShopBrandServiceImpl extends ServiceImpl<ShopBrandMapper, ShopBrand> implements IShopBrandService {

    @Autowired
    private IShopHomeBrandService iShopHomeBrandService;
    @Autowired
    private IShopProductCategoryService productCategoryService;

    @Override
    public List<ShopProductCategoryBrandModel> getProductCategoryBrandModelList(Long[] categoryIdArray) {
        List<ShopProductCategoryBrandModel> brandModelList = new ArrayList<>();
        if (categoryIdArray != null && categoryIdArray.length > 0) {
            for (Long categoryId : categoryIdArray) {
                ShopProductCategory category = this.productCategoryService.getById(categoryId);
                if (category != null && StringUtils.isNotBlank(category.getBrandIdList())) {
                    List<Long> brandIdList = JSON.parseArray(category.getBrandIdList(), Long.class);
                    if (brandIdList != null && brandIdList.size() > 0) {
                        brandModelList.addAll(this.getProductCategoryBrandModelList(brandIdList, false));
                    }
                }
            }
        }
        return brandModelList;
    }

    @Override
    public List<ShopProductCategoryBrandModel> getProductCategoryBrandModelList(List<Long> brandIdList, boolean isGetAllBrand) {
        if (isGetAllBrand) {
            return this.baseMapper.selectProductCategoryBrandModelList(null);
        } else {
            return this.baseMapper.selectProductCategoryBrandModelList(brandIdList);
        }
    }

    @Override
    public TableDataInfo getBrandList(String firstLetter, String name, Integer pageSize, Integer currentPage) {
        if (pageSize != null && currentPage != null) {
            PageHelper.startPage(currentPage, pageSize);
        }
        TableDataInfo rspData = new TableDataInfo();
        List<ShopBrand> list = baseMapper.getBrandList(firstLetter, name);
        rspData.setRows(list);
        rspData.setTotal(new PageInfo<>(list).getTotal());
        return rspData;
    }

    @Override
    public List<ShopProduct> getBrandDetail(String id, Integer pageSize, Integer currentPage) {
        int pageSizeIn = 8;
        int currentPageIn = 0;
        if (pageSize != null) {
            pageSizeIn = pageSize;
        }
        if (currentPage != null) {
            currentPageIn = (currentPage - 1) * pageSizeIn;
        }
        return baseMapper.getBrandDetail(id, pageSizeIn, currentPageIn);
    }

    @Override
    public List<ShopBrand> getBrandByProductCategoryId(Long productCategoryId) {
        return baseMapper.getBrandByProductCategoryId(productCategoryId);
    }

    @Override
    public void deleteByIds(Long[] ids) {
        removeByIds(Arrays.asList(ids));
        List<Long> brandIdList = iShopHomeBrandService.getHomeByBrandId();
        if (!brandIdList.isEmpty()) {
            for (Long id : ids) {
                if (brandIdList.contains(id)) {
                    iShopHomeBrandService.deleteByBrandId(id);
                }
            }
        }
    }

    @Override
    public boolean updateBrandAndHomeBrand(ShopBrand shopBrand) {
        try {
            updateById(shopBrand);
            List<ShopHomeBrand> shopHomeBrandList = iShopHomeBrandService.getHomeBrandBybrandId(shopBrand.getId());
            for (ShopHomeBrand shopHomeBrand : shopHomeBrandList) {
                shopHomeBrand.setBrandName(shopBrand.getName());
                iShopHomeBrandService.updateById(shopHomeBrand);
            }
            return true;
        } catch (Exception e) {
            return false;
        }

    }

    @Override
    public ShopBrand getShopBrandById(Long id) {
        LambdaQueryWrapper<ShopBrand> lqw = new LambdaQueryWrapper<>();
        lqw.eq(ShopBrand::getId, id);
        return super.getOne(lqw);
    }

    @Override
    public ShopBrand getByName(String name) {
        LambdaQueryWrapper<ShopBrand> lqw = new LambdaQueryWrapper<>();
        lqw.eq(ShopBrand::getName, name);
        return super.getOne(lqw);
    }

    @Override
    public Long getBrandProductCountById(Long brandId) {
        return this.baseMapper.countBrandProductById(brandId);
    }

}
