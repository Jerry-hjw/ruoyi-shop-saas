package com.ruoyi.shop.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.annotation.DLock;
import com.ruoyi.erp.common.constant.CacheKeyConstant;
import com.ruoyi.shop.common.enums.CouponStatusEnum;
import com.ruoyi.shop.common.enums.CouponTypeEnum;
import com.ruoyi.shop.common.enums.CouponUpdateType;
import com.ruoyi.shop.common.enums.CouponUseTypeEnum;
import com.ruoyi.shop.domain.*;
import com.ruoyi.shop.mapper.ShopCouponMapper;
import com.ruoyi.shop.model.ShopCouponAndHistoryModel;
import com.ruoyi.shop.model.ShopCouponModel;
import com.ruoyi.shop.model.ShopProductCategoryModel;
import com.ruoyi.shop.service.*;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;


/**
 * 優惠券Service业务层处理
 *
 * @author ruoyi
 * @date 2020-12-22
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Service
public class ShopCouponServiceImpl extends ServiceImpl<ShopCouponMapper, ShopCoupon> implements IShopCouponService {

    private final IShopProductService productService;

    private final IShopProductCategoryService productCategoryService;

    private final IShopCouponProductCategoryRelationService couponProductCategoryRelationService;

    private final IShopCouponProductRelationService couponProductRelationService;

    private final ShopCouponMapper couponMapper;

    private final IShopCouponBrandRelationService couponBrandRelationService;

    @Override
    public boolean saveCoupon(ShopCoupon shopCoupon) {

        shopCoupon.setStatus(CouponStatusEnum.OPENING.getCode());
        shopCoupon.setUseCount(0L);
        shopCoupon.setReceiveCount(0L);
        shopCoupon.setCount(shopCoupon.getPublishCount());
        shopCoupon.setCreateTime(new Date());
        super.save(shopCoupon);

        if (shopCoupon.getType() == CouponTypeEnum.NORMAL.getCode().intValue()) {
            // 指定分類
            if (shopCoupon.getUseType() == CouponUseTypeEnum.SPECIFIC_CATEGORY.getCode().intValue()) {
                this.saveCouponProductCategoryRelation(shopCoupon.getId(), shopCoupon.getIds());
            }
            // 指定商品
            if (shopCoupon.getUseType() == CouponUseTypeEnum.SPECIFIC_PRODUCT.getCode().intValue()) {
                this.saveCouponProductRelation(shopCoupon.getId(), shopCoupon.getIds());
            }
            // 指定品牌
            if (shopCoupon.getUseType() == CouponUseTypeEnum.SPECIFIC_BRAND.getCode().intValue()) {
                this.saveCouponBrandRelation(shopCoupon.getId(), shopCoupon.getIds());
            }
        }
        return true;
    }

    /**
     * 關聯修改步驟
     * 1、刪除關聯表數據
     * 2、重新插入新關聯
     *
     * @param shopCoupon
     * @return
     */
    @Override
    public boolean updateCoupon(ShopCoupon shopCoupon) {
        if (shopCoupon.getType().intValue() == CouponTypeEnum.NORMAL.getCode()) {
            // 指定分類
            if (shopCoupon.getUseType() == CouponUseTypeEnum.SPECIFIC_CATEGORY.getCode().intValue()) {
                this.couponProductCategoryRelationService.deleteByCouponId(shopCoupon.getId());
                this.saveCouponProductCategoryRelation(shopCoupon.getId(), shopCoupon.getIds());
            }
            // 指定商品
            if (shopCoupon.getUseType() == CouponUseTypeEnum.SPECIFIC_PRODUCT.getCode().intValue()) {
                this.couponProductRelationService.deleteByCouponId(shopCoupon.getId());
                this.saveCouponProductRelation(shopCoupon.getId(), shopCoupon.getIds());
            }
            //指定品牌
            if (shopCoupon.getUseType() == CouponUseTypeEnum.SPECIFIC_BRAND.getCode().intValue()) {
                this.couponBrandRelationService.deleteByCouponId(shopCoupon.getId());
                this.saveCouponBrandRelation(shopCoupon.getId(), shopCoupon.getIds());
            }
        }
        return super.updateById(shopCoupon);
    }

    @Override
    public List<ShopCouponAndHistoryModel> getListByMember(Long memberId, Integer useStatus, String pageSize, String currentPage) {
        int pageSizeIn = 8;
        int currentPageIn = 0;
        if (StringUtils.isNotEmpty(pageSize)) {
            pageSizeIn = Integer.parseInt(pageSize);
        }
        if (StringUtils.isNotEmpty(currentPage)) {
            currentPageIn = (Integer.parseInt(currentPage) - 1) * pageSizeIn;
        }
        return couponMapper.getListByMember(memberId, useStatus, pageSizeIn, currentPageIn);
    }

    @Override
    public ShopCouponAndHistoryModel getShopCouponAndHistoryModel(Long id) {
        return couponMapper.getShopCouponAndHistoryModel(id);
    }

    @Override
    public List<ShopCouponModel> getCouponListByUseType(Integer gainType, Integer platform, Integer useType, Long objId) {
        if (CouponUseTypeEnum.SPECIFIC_CATEGORY.getCode().equals(useType)) {
            return couponMapper.getCouponListByCategory(gainType, platform, useType, objId);
        } else if (CouponUseTypeEnum.SPECIFIC_PRODUCT.getCode().equals(useType)) {
            return couponMapper.getCouponListByProduct(gainType, platform, useType, objId);
        } else if (CouponUseTypeEnum.SPECIFIC_BRAND.getCode().equals(useType)) {
            return couponMapper.getCouponListByBrand(gainType, platform, useType, objId);
        } else {
            return couponMapper.getCouponListCommon(gainType, platform, useType);
        }
    }

    @Override
    @DLock(key = "#shopCoupon.id", use = CacheKeyConstant.COUPON_UPDATE)
    public boolean updateByCount(ShopCoupon shopCoupon, Long num, Integer type) {
        if (CouponUpdateType.RECEIVE.getCode().equals(type)) {
            shopCoupon.setCount(shopCoupon.getCount() - num);
            shopCoupon.setReceiveCount(shopCoupon.getReceiveCount() + num);
        } else {
            shopCoupon.setUseCount(shopCoupon.getUseCount() + num);
        }
        return this.updateById(shopCoupon);
    }

    @Override
    public boolean deleteById(Long id) {
        ShopCoupon shopCoupon = this.getById(id);
        if (shopCoupon == null) {
            return false;
        }
        if (shopCoupon.getType() == CouponTypeEnum.NORMAL.getCode().intValue()) {
            // 指定分類
            if (shopCoupon.getUseType() == CouponUseTypeEnum.SPECIFIC_CATEGORY.getCode().intValue()) {
                couponProductCategoryRelationService.remove(new LambdaQueryWrapper<ShopCouponProductCategoryRelation>().eq(ShopCouponProductCategoryRelation::getCouponId, shopCoupon.getId()));
            }
            // 指定商品
            if (shopCoupon.getUseType() == CouponUseTypeEnum.SPECIFIC_PRODUCT.getCode().intValue()) {
                couponProductRelationService.remove(new LambdaQueryWrapper<ShopCouponProductRelation>().eq(ShopCouponProductRelation::getCouponId, shopCoupon.getId()));
            }
            // 指定品牌
            if (shopCoupon.getUseType() == CouponUseTypeEnum.SPECIFIC_BRAND.getCode().intValue()) {
                couponBrandRelationService.remove(new LambdaQueryWrapper<ShopCouponBrandRelation>().eq(ShopCouponBrandRelation::getCouponId, shopCoupon.getId()));
            }
        }
        return this.removeById(shopCoupon.getId());
    }


    public void saveCouponProductCategoryRelation(Long couponId, Long[] categoryIds) {
        ShopProductCategoryModel categoryModel;
        ShopCouponProductCategoryRelation couponProductCategoryRelation;
        Date createTime = new Date();
        for (Long categoryId : categoryIds) {
            couponProductCategoryRelation = new ShopCouponProductCategoryRelation();
            couponProductCategoryRelation.setCouponId(couponId);
            couponProductCategoryRelation.setProductCategoryId(categoryId);
            couponProductCategoryRelation.setCreateTime(createTime);

            categoryModel = this.productCategoryService.getProductCategoryModelById(categoryId);
            couponProductCategoryRelation.setProductCategoryName(categoryModel.getName());
            couponProductCategoryRelation.setParentCategoryName(categoryModel.getParentName());

            this.couponProductCategoryRelationService.save(couponProductCategoryRelation);
        }
    }

    public void saveCouponProductRelation(Long couponId, Long[] productIds) {
        ShopProduct product;
        ShopCouponProductRelation couponProductRelation;
        Date createTime = new Date();
        for (Long productId : productIds) {
            couponProductRelation = new ShopCouponProductRelation();
            couponProductRelation.setCouponId(couponId);
            couponProductRelation.setProductId(productId);
            couponProductRelation.setCreateTime(createTime);

            product = this.productService.getById(productId);
            couponProductRelation.setProductName(product.getName());
            couponProductRelation.setProductSn(product.getProductSn());

            this.couponProductRelationService.save(couponProductRelation);
        }
    }

    public void saveCouponBrandRelation(Long couponId, Long[] brandIds) {
        Date createTime = new Date();
        List<ShopCouponBrandRelation> shopCouponBrandRelations = new ArrayList<>();
        for (Long brandId : brandIds) {
            ShopCouponBrandRelation couponBrandRelation = new ShopCouponBrandRelation();
            couponBrandRelation.setCouponId(couponId);
            couponBrandRelation.setBrandId(brandId);
            couponBrandRelation.setCreateTime(createTime);
            shopCouponBrandRelations.add(couponBrandRelation);
        }
        if (shopCouponBrandRelations.size() > 0) {
            this.couponBrandRelationService.saveBatch(shopCouponBrandRelations);
        }
    }

}
