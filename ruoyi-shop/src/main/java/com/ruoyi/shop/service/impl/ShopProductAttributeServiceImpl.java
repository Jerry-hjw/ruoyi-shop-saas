package com.ruoyi.shop.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.pagehelper.PageHelper;
import com.ruoyi.common.core.page.PageDomain;
import com.ruoyi.common.core.page.TableSupport;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.sql.SqlUtil;
import com.ruoyi.shop.common.enums.ProductAttributeCateType;
import com.ruoyi.shop.domain.ShopProductAttribute;
import com.ruoyi.shop.mapper.ShopProductAttributeMapper;
import com.ruoyi.shop.model.ShopProductAttributeAndValueModel;
import com.ruoyi.shop.model.ShopProductAttributeExample;
import com.ruoyi.shop.model.ShopProductAttributeModel;
import com.ruoyi.shop.service.IShopProductAttributeCategoryService;
import com.ruoyi.shop.service.IShopProductAttributeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * 商品属性参数Service业务层处理
 *
 * @author ruoyi
 * @date 2020-12-21
 */
@Service
public class ShopProductAttributeServiceImpl extends ServiceImpl<ShopProductAttributeMapper, ShopProductAttribute> implements IShopProductAttributeService {

    @Autowired
    IShopProductAttributeCategoryService iShopProductAttributeCategoryService;

    @Override
    public List<ShopProductAttributeModel> getList(ShopProductAttributeModel shopProductAttribute) {
        try {
            System.out.println(baseMapper.getList(shopProductAttribute));
        } catch (Exception e) {
            System.out.println(shopProductAttribute);
            System.out.println(baseMapper);
        }
        PageDomain pageDomain = TableSupport.buildPageRequest();
        Integer pageNum = pageDomain.getPageNum();
        Integer pageSize = pageDomain.getPageSize();
        if (StringUtils.isNotNull(pageNum) && StringUtils.isNotNull(pageSize)) {
            String orderBy = SqlUtil.escapeOrderBySql(pageDomain.getOrderBy());
            PageHelper.startPage(pageNum, pageSize, orderBy);
        }
        return baseMapper.getList(shopProductAttribute);
    }


    @Override
    public List<ShopProductAttribute> getList(Long cid, Integer type, Integer pageSize, Integer pageNum) {
        PageHelper.startPage(pageNum, pageSize);
        ShopProductAttributeExample example = new ShopProductAttributeExample();
        example.setOrderByClause("sort desc");
        example.createCriteria().andProductAttributeCategoryIdEqualTo(cid).andTypeEqualTo(type);
        return baseMapper.selectByExample(example);
    }

    @Override
    public List<ShopProductAttribute> getList(Long cid, Integer type) {
        LambdaQueryWrapper<ShopProductAttribute> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ShopProductAttribute::getProductAttributeCategoryId, cid);
        queryWrapper.eq(ShopProductAttribute::getType, type);
        queryWrapper.orderByDesc(ShopProductAttribute::getSort);
        return this.list(queryWrapper);
    }

    @Override
    public boolean saveAndCate(ShopProductAttribute shopProductAttribute) {
        boolean r = this.save(shopProductAttribute);
        if (r) {
            r = iShopProductAttributeCategoryService.addProductAttributeCategoryTypeNum(ProductAttributeCateType.ATTRIBUTE.getCode(), shopProductAttribute.getProductAttributeCategoryId(), 1L);
            if (!r) {
                throw new RuntimeException();
            }
        }
        return r;
    }

    @Override
    public boolean delete(Long[] ids) {
        boolean r = true;
        ShopProductAttribute shopProductAttribute;
        for (Long id : ids) {
            shopProductAttribute = this.getById(id);
            r = iShopProductAttributeCategoryService.addProductAttributeCategoryTypeNum(ProductAttributeCateType.ATTRIBUTE.getCode(), shopProductAttribute.getProductAttributeCategoryId(), -1L);
            if (!r) {
                throw new RuntimeException();
            }
            r = this.removeById(id);
            if (!r) {
                throw new RuntimeException();
            }
        }
        return r;
    }

    @Override
    public List<ShopProductAttribute> getList(Long[] ids) {
        List<ShopProductAttribute> list = new ArrayList<>();
        for (Long id : ids) {
            list.add(this.getById(id));
        }
        return list;
    }

    @Override
    public List<ShopProductAttributeAndValueModel> getShopProductAttributeAndValueList(Long productId, Integer warehouseType) {
        return baseMapper.getShopProductAttributeAndValueList(productId, warehouseType);
    }

    @Override
    public List<ShopProductAttribute> getListByCategoryId(Long categoryId) {
        return this.baseMapper.selectListByCategoryId(categoryId);
    }

    @Override
    public ShopProductAttribute getByNameAndType(Long pacID, String name, Integer type) {
        return baseMapper.getByNameAndType(pacID, name, type);
    }

}
