package com.ruoyi.shop.tools;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.shop.common.enums.*;
import com.ruoyi.shop.domain.*;
import com.ruoyi.shop.model.PosProductInfoModel;
import com.ruoyi.shop.model.ShopCouponModel;
import com.ruoyi.shop.model.coupon.ShopCouponHistoryModel;
import com.ruoyi.shop.model.order.MemberCouponModel;
import com.ruoyi.shop.model.order.PlaceOrderModel;
import com.ruoyi.shop.model.order.ProductModel;
import com.ruoyi.shop.service.*;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

@Component
public class CouponTools {

//    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    private IShopCouponService shopCouponService;

    @Autowired
    private IShopCouponHistoryService shopCouponHistoryService;

//    @Autowired
//    private IShopCartItemService shopCartItemService;

    @Autowired
    private IShopCouponProductCategoryRelationService shopCouponProductCategoryRelationService;

    @Autowired
    private IShopCouponProductRelationService shopCouponProductRelationService;

    @Autowired
    private IShopProductService shopProductService;

    @Autowired
    private IShopCouponBrandRelationService shopCouponBrandRelationService;

    //区分是否有已领取优惠券
    public List<ShopCouponModel> addCouponList(List<ShopCouponHistoryModel> couponInfoList, List<ShopCouponModel> couponList1) {
        List<List<ShopCouponHistoryModel>> coll = new ArrayList<>();
        //根据优惠券将用户所领取的优惠券分组
        for (ShopCouponModel coupon : couponList1) {
            List<ShopCouponHistoryModel> couponInfoList1 = new ArrayList<>();
            for (ShopCouponHistoryModel couponInfo : couponInfoList) {
                //如果用户所领取的优惠券所绑定的优惠券ID和当前优惠券ID相等时，添加进couponInfoList1
                if (couponInfo.getCouponId().equals(coupon.getId())) {
                    couponInfo.setShopCouponModel(coupon);
                    couponInfoList1.add(couponInfo);
                }
            }
            //无论是否含有已使用的优惠券都添加进coll
            coll.add(couponInfoList1);
        }
        return getCouponList(coll, couponList1);
    }

    //判断是否限量并且未使用
    public static List<ShopCouponModel> getCouponList(List<List<ShopCouponHistoryModel>> coll, List<ShopCouponModel> couponList1) {
        for (List<ShopCouponHistoryModel> couponInfoList : coll) {
            for (ShopCouponHistoryModel couponInfo : couponInfoList) {
                //标记是否是未使用的
                if (couponInfo.getUseStatus().equals(CouponUseStatus.UNUSED.getCode())) {
                    couponInfo.getShopCouponModel().setFlag(1);
                }
                //标记是否领取已超出限领
                if (couponInfoList.size() >= couponInfo.getShopCouponModel().getPerLimit()) {
                    couponInfo.getShopCouponModel().setFlag(1);
                }
            }
            //如果有领取的优惠券则添加进couponList1
            if (couponInfoList.size() > 0) {
                couponList1.add(couponInfoList.get(0).getShopCouponModel());
            }
        }
        //去重，最后可得可领取的优惠券与已领取的优惠券
        HashSet<ShopCouponModel> set = new HashSet<>(couponList1);
        couponList1.clear();
        couponList1.addAll(set);
        return couponList1;
    }

    //添加指定商品或分类名称
    public String setLimitName(ShopCouponModel shopCouponModel){
        if(CouponUseTypeEnum.SPECIFIC_CATEGORY.getCode().equals(shopCouponModel.getUseType())){
            if(shopCouponModel.getShopCouponProductCategoryRelationList() == null || shopCouponModel.getShopCouponProductCategoryRelationList().size() == 0){
                List<ShopCouponProductCategoryRelation> shopCouponProductCategoryRelationList = shopCouponProductCategoryRelationService.getListByCouponId(shopCouponModel.getId());
                shopCouponModel.setShopCouponProductCategoryRelationList(shopCouponProductCategoryRelationList);
            }
            return setCategoryName(shopCouponModel.getShopCouponProductCategoryRelationList(), "\t");
        }else if((CouponUseTypeEnum.SPECIFIC_PRODUCT.getCode().equals(shopCouponModel.getUseType()))){
            if(shopCouponModel.getShopCouponProductRelationList() == null || shopCouponModel.getShopCouponProductRelationList().size() == 0){
                List<ShopCouponProductRelation> shopCouponProductRelationList = shopCouponProductRelationService.getListByCouponId(shopCouponModel.getId());
                shopCouponModel.setShopCouponProductRelationList(shopCouponProductRelationList);
            }
            return setProductName(shopCouponModel.getShopCouponProductRelationList(), "\t");
        }else if((CouponUseTypeEnum.SPECIFIC_BRAND.getCode().equals(shopCouponModel.getUseType()))){
            if(shopCouponModel.getShopCouponBrandRelationList() == null || shopCouponModel.getShopCouponBrandRelationList().size() == 0){
                List<ShopCouponBrandRelation> shopCouponBrandRelationList = shopCouponBrandRelationService.getListByCouponId(shopCouponModel.getId());
                shopCouponModel.setShopCouponBrandRelationList(shopCouponBrandRelationList);
            }
            return setBrandName(shopCouponModel.getShopCouponBrandRelationList(), "\t");
        }
        return "";
    }
    //获取优惠券限用说明
    public String getDetailMessage(ShopCouponModel shopCouponModel) {
        if (CouponUseTypeEnum.SPECIFIC_CATEGORY.getCode().equals(shopCouponModel.getUseType())) {
            if (shopCouponModel.getShopCouponProductCategoryRelationList() == null || shopCouponModel.getShopCouponProductCategoryRelationList().size() == 0) {
                List<ShopCouponProductCategoryRelation> shopCouponProductCategoryRelationList = shopCouponProductCategoryRelationService.getListByCouponId(shopCouponModel.getId());
                shopCouponModel.setShopCouponProductCategoryRelationList(shopCouponProductCategoryRelationList);
            }
            return setCategoryName(shopCouponModel.getShopCouponProductCategoryRelationList(), "、");
        } else if ((CouponUseTypeEnum.SPECIFIC_PRODUCT.getCode().equals(shopCouponModel.getUseType()))) {
            if (shopCouponModel.getShopCouponProductRelationList() == null || shopCouponModel.getShopCouponProductRelationList().size() == 0) {
                List<ShopCouponProductRelation> shopCouponProductRelationList = shopCouponProductRelationService.getListByCouponId(shopCouponModel.getId());
                shopCouponModel.setShopCouponProductRelationList(shopCouponProductRelationList);
            }
            return setProductName(shopCouponModel.getShopCouponProductRelationList(), "、");
        } else if ((CouponUseTypeEnum.SPECIFIC_BRAND.getCode().equals(shopCouponModel.getUseType()))) {
            if (shopCouponModel.getShopCouponBrandRelationList() == null || shopCouponModel.getShopCouponBrandRelationList().size() == 0) {
                List<ShopCouponBrandRelation> shopCouponBrandRelationList = shopCouponBrandRelationService.getListByCouponId(shopCouponModel.getId());
                shopCouponModel.setShopCouponBrandRelationList(shopCouponBrandRelationList);
            }
            return setBrandName(shopCouponModel.getShopCouponBrandRelationList(), "、");
        }
        return "";
    }
    //添加指定商品名称
    public String setProductName(List<ShopCouponProductRelation> shopCouponProductRelationList, String split){
        StringBuilder name = new StringBuilder();
        for(ShopCouponProductRelation shopCouponProductRelation:shopCouponProductRelationList){
            if(StringUtils.isNotEmpty(shopCouponProductRelation.getProductName())){
                name.append(split);
                name.append(shopCouponProductRelation.getProductName());
            }
        }
        return name.toString();
    }
    //添加指定分类名称
    public String setCategoryName(List<ShopCouponProductCategoryRelation> shopCouponProductCategoryRelationList, String split){
        StringBuilder name = new StringBuilder();
        for(ShopCouponProductCategoryRelation shopCouponProductCategoryRelation:shopCouponProductCategoryRelationList){
            if(StringUtils.isNotEmpty(shopCouponProductCategoryRelation.getProductCategoryName())){
                name.append(split);
                name.append(shopCouponProductCategoryRelation.getProductCategoryName());
            }
        }
        return name.toString();
    }

    //添加指定品牌名称
    public String setBrandName(List<ShopCouponBrandRelation> shopCouponBrandRelationList, String split){
        StringBuilder name = new StringBuilder();
        for(ShopCouponBrandRelation shopCouponBrandRelation:shopCouponBrandRelationList){
            if(StringUtils.isNotEmpty(shopCouponBrandRelation.getBrandName())){
                name.append(split);
                name.append(shopCouponBrandRelation.getBrandName());
            }
        }
        return name.toString();
    }

    /**
     * 将商品通过优惠券类型归类
     * @param shopCouponModelList 优惠券列表
     * @param shopCartItem 购物车
     */
    public void checkItBeUsed(List<ShopCouponHistoryModel> shopCouponModelList,ShopCartItem shopCartItem){
        for(ShopCouponHistoryModel shopCouponHistoryModel:shopCouponModelList){
            if(shopCouponHistoryModel.getShopCartItemList() == null){
                shopCouponHistoryModel.setShopCartItemList(new ArrayList<>());
            }
            //判断该商品是否能使用改优惠券
            Long couponId = this.checkItBeUsed(shopCartItem,shopCouponHistoryModel.getShopCouponModel());
            if(couponId != null){
                //如果为运费券的话添加标记，如果为金额券的话添加进优惠券的购物车list中
                if(CouponTypeEnum.SHIPPING.getCode().equals(shopCouponHistoryModel.getShopCouponModel().getType())){
                    shopCouponHistoryModel.setFlag(true);
                }else{
                    shopCouponHistoryModel.getShopCartItemList().add(shopCartItem);
                }
            }
        }
    }

    /**
     * 检查金额或者数量条件是否满足
     */
    public void checkAmountCondition(List<ShopCouponHistoryModel> shopCouponModelList){
        ShopCouponModel shopCouponModel;
        for(ShopCouponHistoryModel shopCouponHistoryModel:shopCouponModelList){
            shopCouponModel = shopCouponHistoryModel.getShopCouponModel();
            if(CouponTypeEnum.SHIPPING.getCode().equals(shopCouponModel.getType())){
                continue;
            }
            //通过折扣类型判断该优惠券是否可使用
            if(CouponDiscountTypeEnum.FULL_FOLD.getCode().equals(shopCouponModel.getDiscountType())){
                long count = 0L;
                for(ShopCartItem shopCartItem : shopCouponHistoryModel.getShopCartItemList()){
                    count = count + shopCartItem.getQuantity();
                }
                if(new BigDecimal(count).compareTo(shopCouponModel.getMinPoint()) >-1){
                    shopCouponHistoryModel.setFlag(true);
                }
            }else{
                BigDecimal totalPrice = BigDecimal.ZERO;
                for(ShopCartItem shopCartItem : shopCouponHistoryModel.getShopCartItemList()){
                    totalPrice = totalPrice.add(shopCartItem.getPrice().multiply(new BigDecimal(shopCartItem.getQuantity())));
                }
                if(totalPrice.compareTo(shopCouponModel.getMinPoint()) > -1){
                    shopCouponHistoryModel.setFlag(true);
                }
            }
        }
    }

    /**
     * 检查是否可使用
     */
    public BigDecimal checkItBeUsedByPos(List<PosProductInfoModel> shopProductList, BigDecimal totalPrice, ShopCouponModel shopCouponModel){
        if (shopCouponModel.getUseType().equals(CouponUseTypeEnum.ALL.getCode())) {
            int size = 0;
            for (PosProductInfoModel info : shopProductList){
                size += info.getQty();
            }
            return getDiscountAmount2(totalPrice, size, shopCouponModel);

        }else if((CouponUseTypeEnum.SPECIFIC_PRODUCT.getCode().equals(shopCouponModel.getUseType()))){
            List<ShopCouponProductRelation> shopCouponProductRelationList = shopCouponProductRelationService.getListByCouponId(shopCouponModel.getId());
            shopCouponModel.setShopCouponProductRelationList(shopCouponProductRelationList);
            BigDecimal price = BigDecimal.ZERO;
            int size = 0;
            for (PosProductInfoModel product : shopProductList) {
                for(ShopCouponProductRelation shopCouponProductRelation:shopCouponProductRelationList) {
                    if (product.getProductId().equals(shopCouponProductRelation.getProductId())) {
                        size += product.getQty();
                        price = price.add(product.getPrice().multiply(BigDecimal.valueOf(product.getQty())));
                        break;
                    }
                }
            }
            return getDiscountAmount2(price, size, shopCouponModel);
        }else if(CouponUseTypeEnum.SPECIFIC_CATEGORY.getCode().equals(shopCouponModel.getUseType())) {
            List<ShopCouponProductCategoryRelation> shopCouponProductCategoryRelationList = shopCouponProductCategoryRelationService.getListByCouponId(shopCouponModel.getId());
            shopCouponModel.setShopCouponProductCategoryRelationList(shopCouponProductCategoryRelationList);
            BigDecimal price = BigDecimal.ZERO;
            int size = 0;
            for (PosProductInfoModel product : shopProductList) {
                for(ShopCouponProductCategoryRelation categoryRelation:shopCouponProductCategoryRelationList){
                    if (categoryRelation.getProductCategoryId().equals(product.getCategoryId())) {
                        size += product.getQty();
                        price = price.add(product.getPrice().multiply(BigDecimal.valueOf(product.getQty())));
                        break;
                    }
                }
            }
            return getDiscountAmount2(price, size, shopCouponModel);
        }else if((CouponUseTypeEnum.SPECIFIC_BRAND.getCode().equals(shopCouponModel.getUseType()))){
            List<ShopCouponBrandRelation> shopCouponBrandRelationList = shopCouponBrandRelationService.getListByCouponId(shopCouponModel.getId());
            shopCouponModel.setShopCouponBrandRelationList(shopCouponBrandRelationList);
            BigDecimal price = BigDecimal.ZERO;
            int size = 0;
            for (PosProductInfoModel product : shopProductList) {
                for(ShopCouponBrandRelation shopCouponBrandRelation:shopCouponBrandRelationList){
                    if (product.getBrandId().equals(shopCouponBrandRelation.getBrandId())) {
                        size += product.getQty();
                        price = price.add(product.getPrice().multiply(BigDecimal.valueOf(product.getQty())));
                        break;
                    }
                }
            }
            return getDiscountAmount2(price, size, shopCouponModel);
        }
        return BigDecimal.ZERO;
    }

    private BigDecimal getDiscountAmount2(BigDecimal price, int size, ShopCoupon shopCouponModel){
        if(shopCouponModel.getDiscountType().equals(CouponDiscountTypeEnum.FULL_FOLD.getCode())) {
            if(size >= shopCouponModel.getMinPoint().intValue()){
                return price.multiply(BigDecimal.valueOf(10).subtract(shopCouponModel.getAmount()).divide(BigDecimal.valueOf(10),2, RoundingMode.HALF_UP));
            }
        }else if(shopCouponModel.getDiscountType().equals(CouponDiscountTypeEnum.FULL_DISCOUNT.getCode())){
            if (price.compareTo(shopCouponModel.getMinPoint()) >= 0){
                return price.multiply(BigDecimal.valueOf(10).subtract(shopCouponModel.getAmount()).divide(BigDecimal.valueOf(10),2, RoundingMode.HALF_UP));
            }
        }else {
            if (price.compareTo(shopCouponModel.getMinPoint()) >= 0) {
                return shopCouponModel.getAmount();
            }
        }
        return BigDecimal.ZERO;
    }


    /**
     * 检查是否可使用
     * @return
     */
    public Long checkItBeUsed(ShopCartItem shopCartItem,ShopCouponModel shopCouponModel){
        Long id = null;
        if(CouponUseTypeEnum.SPECIFIC_CATEGORY.getCode().equals(shopCouponModel.getUseType())){
            List<ShopCouponProductCategoryRelation> shopCouponProductCategoryRelationList = shopCouponProductCategoryRelationService.getByCouponIdAndProductId(shopCouponModel.getId(),shopCartItem.getProductCategoryId());
            if(shopCouponProductCategoryRelationList != null && shopCouponProductCategoryRelationList.size()>0){
                id = shopCouponModel.getId();
            }
        }else if((CouponUseTypeEnum.SPECIFIC_PRODUCT.getCode().equals(shopCouponModel.getUseType()))){
            List<ShopCouponProductRelation> shopCouponProductRelationList = shopCouponProductRelationService.getListByCouponId(shopCouponModel.getId());
            shopCouponModel.setShopCouponProductRelationList(shopCouponProductRelationList);
            for(ShopCouponProductRelation shopCouponProductRelation:shopCouponProductRelationList){
                if(shopCartItem.getProductId().equals(shopCouponProductRelation.getProductId())){
                    id = shopCouponModel.getId();
                    break;
                }
            }
        }else if((CouponUseTypeEnum.SPECIFIC_BRAND.getCode().equals(shopCouponModel.getUseType()))){
            List<ShopCouponBrandRelation> shopCouponBrandRelationList = shopCouponBrandRelationService.getListByCouponId(shopCouponModel.getId());
            shopCouponModel.setShopCouponBrandRelationList(shopCouponBrandRelationList);
            for(ShopCouponBrandRelation shopCouponBrandRelation:shopCouponBrandRelationList){
                if (shopCartItem.getProductBrand().equals(shopCouponBrandRelation.getBrandName())) {
                    id = shopCouponModel.getId();
                    break;
                }
            }
        }else{
            id = shopCouponModel.getId();
        }
        return id;
    }

//    //检查优惠券是否可用
//    public boolean checkCouponCanUse(List<ErpWarehouseProductsModel> erpWarehouseProductsLists, PosCouponInfoModel posCouponInfoModel){
//        if(posCouponInfoModel.getUseType().equals(CouponUseTypeEnum.ALL.getCode())){
//            return true;
//        } else {
//            for (ErpWarehouseProductsModel erpWarehouseProducts : erpWarehouseProductsLists) {
//                if (CouponUseTypeEnum.SPECIFIC_CATEGORY.getCode().equals(posCouponInfoModel.getUseType())) {
//                    List<ShopCouponProductCategoryRelation> shopCouponProductCategoryRelationList =
//                            shopCouponProductCategoryRelationService.getByCouponIdAndProductId(posCouponInfoModel.getId(), erpWarehouseProducts.getProductCategoryId());
//                    if (shopCouponProductCategoryRelationList != null && shopCouponProductCategoryRelationList.size() > 0) {
//                        return true;
//                    }
//                } else if ((CouponUseTypeEnum.SPECIFIC_PRODUCT.getCode().equals(posCouponInfoModel.getUseType()))) {
//                    List<ShopCouponProductRelation> shopCouponProductRelationList = shopCouponProductRelationService.getListByCouponId(posCouponInfoModel.getId());
//                    for (ShopCouponProductRelation shopCouponProductRelation : shopCouponProductRelationList) {
//                        if (erpWarehouseProducts.getProductId().equals(shopCouponProductRelation.getProductId())) {
//                            return true;
//                        }
//                    }
//                } else if ((CouponUseTypeEnum.SPECIFIC_BRAND.getCode().equals(posCouponInfoModel.getUseType()))) {
//                    List<ShopCouponBrandRelation> shopCouponBrandRelationList = shopCouponBrandRelationService.getListByCouponId(posCouponInfoModel.getId());
//                    for (ShopCouponBrandRelation shopCouponBrandRelation : shopCouponBrandRelationList) {
//                        if (erpWarehouseProducts.getBrandId().equals(shopCouponBrandRelation.getBrandId())) {
//                            return true;
//                        }
//                    }
//                }
//            }
//        }
//        return false;
//    }
//
//    public BigDecimal checkCouponAmount2(List<ShopCartItem> shopProductList, PosCouponInfoModel shopCouponModel, BigDecimal totalPrice) {
//        if (shopCouponModel.getUseType().equals(CouponUseTypeEnum.ALL.getCode())) {
//            int size = 0;
//            for (ShopCartItem info : shopProductList){
//                size += info.getQuantity();
//            }
//            return getDiscountAmount(totalPrice, size, shopCouponModel);
//        }else if((CouponUseTypeEnum.SPECIFIC_PRODUCT.getCode().equals(shopCouponModel.getUseType()))){
//            List<ShopCouponProductRelation> shopCouponProductRelationList = shopCouponProductRelationService.getListByCouponId(shopCouponModel.getId());
//            BigDecimal price = BigDecimal.ZERO;
//            int size = 0;
//            for (ShopCartItem product : shopProductList) {
//                for(ShopCouponProductRelation shopCouponProductRelation:shopCouponProductRelationList) {
//                    if (product.getProductId().equals(shopCouponProductRelation.getProductId())) {
//                        size += product.getQuantity();
//                        price = price.add(product.getPrice().multiply(BigDecimal.valueOf(product.getQuantity())));
//                        break;
//                    }
//                }
//            }
//            return getDiscountAmount(price, size, shopCouponModel);
//        }else if(CouponUseTypeEnum.SPECIFIC_CATEGORY.getCode().equals(shopCouponModel.getUseType())) {
//            List<ShopCouponProductCategoryRelation> shopCouponProductCategoryRelationList = shopCouponProductCategoryRelationService.getListByCouponId(shopCouponModel.getId());
//            BigDecimal price = BigDecimal.ZERO;
//            int size = 0;
//            for (ShopCartItem product : shopProductList) {
//                for(ShopCouponProductCategoryRelation categoryRelation:shopCouponProductCategoryRelationList){
//                    if (categoryRelation.getProductCategoryId().equals(product.getProductCategoryId())) {
//                        size += product.getQuantity();
//                        price = price.add(product.getPrice().multiply(BigDecimal.valueOf(product.getQuantity())));
//                        break;
//                    }
//                }
//            }
//            return getDiscountAmount(price, size, shopCouponModel);
//        }else if((CouponUseTypeEnum.SPECIFIC_BRAND.getCode().equals(shopCouponModel.getUseType()))){
//            List<ShopCouponBrandRelation> shopCouponBrandRelationList = shopCouponBrandRelationService.getListByCouponId(shopCouponModel.getId());
//            BigDecimal price = BigDecimal.ZERO;
//            int size = 0;
//            for (ShopCartItem product : shopProductList) {
//                for(ShopCouponBrandRelation shopCouponBrandRelation:shopCouponBrandRelationList){
//                    if (product.getProductBrand().equals(shopCouponBrandRelation.getBrandName())) {
//                        size += product.getQuantity();
//                        price = price.add(product.getPrice().multiply(BigDecimal.valueOf(product.getQuantity())));
//                        break;
//                    }
//                }
//            }
//            return getDiscountAmount(price, size, shopCouponModel);
//        }
//        return BigDecimal.ZERO;
//    }

//    private BigDecimal getDiscountAmount(BigDecimal price, int size, PosCouponInfoModel shopCouponModel){
//        if(shopCouponModel.getDiscountType().equals(CouponDiscountTypeEnum.FULL_FOLD.getCode())) {
//            if(size >= shopCouponModel.getMinPoint().intValue()){
//                return price.multiply (BigDecimal.valueOf(10).subtract(shopCouponModel.getAmount()).divide(BigDecimal.valueOf(10),2, RoundingMode.HALF_UP));
//            }
//        }else if(shopCouponModel.getDiscountType().equals(CouponDiscountTypeEnum.FULL_DISCOUNT.getCode())){
//            if (price.compareTo(shopCouponModel.getMinPoint()) >= 0){
//                return price.multiply (BigDecimal.valueOf(10).subtract(shopCouponModel.getAmount()).divide(BigDecimal.valueOf(10),2, RoundingMode.HALF_UP));
//            }
//        }else {
//            if (price.compareTo(shopCouponModel.getMinPoint()) >= 0) {
//                return shopCouponModel.getAmount();
//            }
//        }
//        return BigDecimal.ZERO;
//    }

        //计算优惠金额
//    public BigDecimal checkCouponAmount(List<ErpWarehouseProductsModel> erpWarehouseProductsLists, PosCouponInfoModel posCouponInfoModel, BigDecimal totalAmount) {
//        BigDecimal amount = BigDecimal.ZERO;
//        BigDecimal ten =  new BigDecimal("10.0");
//        //判断金额 -- 满金额（折扣、直接减） 、 满件数（折扣）
//        if (posCouponInfoModel.getDiscountType().equals(CouponDiscountTypeEnum.FULL_REDUCTION.getCode())) {//满额直接减
//            amount = posCouponInfoModel.getAmount();
//        } else if (posCouponInfoModel.getDiscountType().equals(CouponDiscountTypeEnum.FULL_DISCOUNT.getCode())) {//满额折扣
//            if (CouponUseTypeEnum.ALL.getCode().equals(posCouponInfoModel.getUseType())) {
//                amount = totalAmount.subtract(totalAmount.multiply(posCouponInfoModel.getAmount()).divide(ten));
//            } else {
//                List<ErpWarehouseProductsModel> categoryList = new ArrayList<>();//分类
//                List<ErpWarehouseProductsModel> productList = new ArrayList<>();//指定
//                List<ErpWarehouseProductsModel> brandList = new ArrayList<>();//品牌
//
//                for (ErpWarehouseProductsModel erpWarehouseProducts : erpWarehouseProductsLists) {
//                    if (CouponUseTypeEnum.SPECIFIC_CATEGORY.getCode().equals(posCouponInfoModel.getUseType())) {
//                        List<ShopCouponProductCategoryRelation> shopCouponProductCategoryRelationList =
//                                shopCouponProductCategoryRelationService.getByCouponIdAndProductId(posCouponInfoModel.getId(), erpWarehouseProducts.getProductCategoryId());
//                        if (shopCouponProductCategoryRelationList != null && shopCouponProductCategoryRelationList.size() > 0) {
//                            categoryList.add(erpWarehouseProducts);
//                        }
//                    } else if ((CouponUseTypeEnum.SPECIFIC_PRODUCT.getCode().equals(posCouponInfoModel.getUseType()))) {
//                        List<ShopCouponProductRelation> shopCouponProductRelationList = shopCouponProductRelationService.getListByCouponId(posCouponInfoModel.getId());
//                        for (ShopCouponProductRelation shopCouponProductRelation : shopCouponProductRelationList) {
//                            if (erpWarehouseProducts.getProductId().equals(shopCouponProductRelation.getProductId())) {
//                                productList.add(erpWarehouseProducts);
//                            }
//                        }
//                    } else if ((CouponUseTypeEnum.SPECIFIC_BRAND.getCode().equals(posCouponInfoModel.getUseType()))) {
//                        List<ShopCouponBrandRelation> shopCouponBrandRelationList = shopCouponBrandRelationService.getListByCouponId(posCouponInfoModel.getId());
//                        for (ShopCouponBrandRelation shopCouponBrandRelation : shopCouponBrandRelationList) {
//                            if (erpWarehouseProducts.getBrandId().equals(shopCouponBrandRelation.getBrandId())) {
//                                brandList.add(erpWarehouseProducts);
//                            }
//                        }
//                    }
//                }
//                if(categoryList.size() > 0){
//                    BigDecimal categoryAmount = BigDecimal.ZERO;
//                    for(ErpWarehouseProductsModel categoryL : categoryList){
//                        categoryAmount = categoryAmount.add(categoryL.getPrice());
//                    }
//                    //分类商品的金额>=满减金额
//                    if(categoryAmount.compareTo(posCouponInfoModel.getMinPoint()) >= 0){
//                        amount = categoryAmount.subtract(categoryAmount.multiply(posCouponInfoModel.getAmount()).divide(ten));
//                    }
//                }
//                if(productList.size() > 0){
//                    BigDecimal productAmount = BigDecimal.ZERO;
//                    for(ErpWarehouseProductsModel productL : productList){
//                        productAmount = productAmount.add(productL.getPrice());
//                    }
//                    //指定商品的金额>=满减金额
//                    if(productAmount.compareTo(posCouponInfoModel.getMinPoint()) >= 0){
//                        amount = productAmount.subtract(productAmount.multiply(posCouponInfoModel.getAmount()).divide(ten));
//                    }
//                }
//                if(brandList.size() > 0){
//                    BigDecimal BrandAmount = BigDecimal.ZERO;
//                    for(ErpWarehouseProductsModel brandL : brandList){
//                        BrandAmount = BrandAmount.add(brandL.getPrice());
//                    }
//                    //品牌商品的金额>=满减金额
//                    if(BrandAmount.compareTo(posCouponInfoModel.getMinPoint()) >= 0){
//                        amount = BrandAmount.subtract(BrandAmount.multiply(posCouponInfoModel.getAmount()).divide(ten));
//                    }
//                }
//            }
//        } else {//满件折扣
//            if (CouponUseTypeEnum.ALL.getCode().equals(posCouponInfoModel.getUseType())) {
//                if(erpWarehouseProductsLists.size() > 0 && new BigDecimal(erpWarehouseProductsLists.size()).compareTo(posCouponInfoModel.getMinPoint()) >= 0){
//                    amount = totalAmount.subtract(totalAmount.multiply(posCouponInfoModel.getAmount()).divide(ten));
//                }
//            } else {
//                List<ErpWarehouseProductsModel> categoryList = new ArrayList<>();//分类
//                List<ErpWarehouseProductsModel> productList = new ArrayList<>();//指定
//                List<ErpWarehouseProductsModel> brandList = new ArrayList<>();//品牌
//
//                for (ErpWarehouseProductsModel erpWarehouseProducts : erpWarehouseProductsLists) {
//                    if (CouponUseTypeEnum.SPECIFIC_CATEGORY.getCode().equals(posCouponInfoModel.getUseType())) {
//                        List<ShopCouponProductCategoryRelation> shopCouponProductCategoryRelationList =
//                                shopCouponProductCategoryRelationService.getByCouponIdAndProductId(posCouponInfoModel.getId(), erpWarehouseProducts.getProductCategoryId());
//                        if (shopCouponProductCategoryRelationList != null && shopCouponProductCategoryRelationList.size() > 0) {
//                            categoryList.add(erpWarehouseProducts);
//                        }
//                    } else if ((CouponUseTypeEnum.SPECIFIC_PRODUCT.getCode().equals(posCouponInfoModel.getUseType()))) {
//                        List<ShopCouponProductRelation> shopCouponProductRelationList = shopCouponProductRelationService.getListByCouponId(posCouponInfoModel.getId());
//                        for (ShopCouponProductRelation shopCouponProductRelation : shopCouponProductRelationList) {
//                            if (erpWarehouseProducts.getProductId().equals(shopCouponProductRelation.getProductId())) {
//                                productList.add(erpWarehouseProducts);
//                            }
//                        }
//                    } else if ((CouponUseTypeEnum.SPECIFIC_BRAND.getCode().equals(posCouponInfoModel.getUseType()))) {
//                        List<ShopCouponBrandRelation> shopCouponBrandRelationList = shopCouponBrandRelationService.getListByCouponId(posCouponInfoModel.getId());
//                        for (ShopCouponBrandRelation shopCouponBrandRelation : shopCouponBrandRelationList) {
//                            if (erpWarehouseProducts.getBrandId().equals(shopCouponBrandRelation.getBrandId())) {
//                                brandList.add(erpWarehouseProducts);
//                            }
//                        }
//                    }
//                }
//                //分类商品的件数满足条件
//                if(categoryList.size() > 0 && new BigDecimal(categoryList.size()).compareTo(posCouponInfoModel.getMinPoint()) >= 0){
//                    BigDecimal categoryAmount = BigDecimal.ZERO;
//                    for(ErpWarehouseProductsModel categoryL : categoryList){
//                        categoryAmount = categoryAmount.add(categoryL.getPrice());
//                    }
//                    amount = categoryAmount.subtract(categoryAmount.multiply(posCouponInfoModel.getAmount()).divide(ten));
//                }
//                //分类商品的件数满足条件
//                if(productList.size() > 0 && new BigDecimal(productList.size()).compareTo(posCouponInfoModel.getMinPoint()) >= 0){
//                    BigDecimal productAmount = BigDecimal.ZERO;
//                    for(ErpWarehouseProductsModel productL : productList){
//                        productAmount = productAmount.add(productL.getPrice());
//                    }
//                    amount = productAmount.subtract(productAmount.multiply(posCouponInfoModel.getAmount()).divide(ten));
//                }
//                //分类商品的件数满足条件
//                if(brandList.size() > 0 && new BigDecimal(brandList.size()).compareTo(posCouponInfoModel.getMinPoint()) >= 0){
//                    BigDecimal BrandAmount = BigDecimal.ZERO;
//                    for(ErpWarehouseProductsModel brandL : brandList){
//                        BrandAmount = BrandAmount.add(brandL.getPrice());
//                    }
//                    amount = BrandAmount.subtract(BrandAmount.multiply(posCouponInfoModel.getAmount()).divide(ten));
//                }
//            }
//        }
//        return amount;
//    }

    //下单时选择优惠券
    public void setPlaceOrderByCoupon(Long memberCouponId,Integer type, PlaceOrderModel placeOrderModel){
        //当选择不用优惠券时，清空对应优惠券金额
        if(memberCouponId == null || memberCouponId.equals(-1L)){
            if(CouponTypeEnum.SHIPPING.getCode().equals(type)){
                placeOrderModel.setMemberShipCouponModel(new MemberCouponModel());
                placeOrderModel.setShipCouponPrice(BigDecimal.ZERO);
            }else{
                placeOrderModel.setMemberCouponModel(new MemberCouponModel());
                placeOrderModel.setCouponPrice(BigDecimal.ZERO);
                placeOrderModel.setCouponProductPrice(BigDecimal.ZERO);
            }
            return;
        }
        ShopCouponHistory shopCouponHistory = shopCouponHistoryService.getById(memberCouponId);
        ShopCoupon shopCoupon = shopCouponService.getById(shopCouponHistory.getCouponId());
        //运费优惠券
        if(CouponTypeEnum.SHIPPING.getCode().equals(shopCoupon.getType())){
            //找到选中的运费优惠券
            for(MemberCouponModel memberCouponModel : placeOrderModel.getMemberCouponList()){
                if(memberCouponModel.getMemberCouponId().equals(memberCouponId)){
                    placeOrderModel.setMemberShipCouponModel(memberCouponModel);
                }
            }
            //计算优惠金额，如果运费小于优惠金额则取去运费为优惠金额
            BigDecimal shipPrice = placeOrderModel.getShipPrice();
            if(shopCoupon.getAmount().compareTo(shipPrice) < 0){
                placeOrderModel.setShipCouponPrice(shopCoupon.getAmount());
            }else{
                placeOrderModel.setShipCouponPrice(shipPrice);
            }
        }else{
            //找到选中的金额优惠券
            for(MemberCouponModel memberCouponModel : placeOrderModel.getMemberCouponList()){
                if(memberCouponModel.getMemberCouponId().equals(memberCouponId)){
                    placeOrderModel.setMemberCouponModel(memberCouponModel);
                }
            }
            //计算优惠金额
            if(CouponUseTypeEnum.ALL.getCode().equals(shopCoupon.getUseType())){
                if(CouponDiscountTypeEnum.FULL_REDUCTION.getCode().equals(shopCoupon.getDiscountType())){
                    placeOrderModel.setCouponPrice(shopCoupon.getAmount());
                }else{
                    placeOrderModel.setCouponPrice(placeOrderModel.getTotalPrice().subtract(shopCoupon.getAmount().multiply(new BigDecimal("0.1").multiply(placeOrderModel.getTotalPrice()))).setScale(2, RoundingMode.DOWN));
                }
                placeOrderModel.setCouponProductPrice(placeOrderModel.getTotalPrice());
                //给所使用优惠券的商品添加标记
                for(ProductModel productModel:placeOrderModel.getProductModelList()){
                    productModel.setUseCoupon(true);
                }
            }else if(CouponUseTypeEnum.SPECIFIC_CATEGORY.getCode().equals(shopCoupon.getUseType())){
                BigDecimal totalProductPrice = BigDecimal.ZERO;
                List<ShopCouponProductCategoryRelation> shopCouponProductCategoryRelationList;
                if(CouponDiscountTypeEnum.FULL_REDUCTION.getCode().equals(shopCoupon.getDiscountType())){
                    placeOrderModel.setCouponPrice(shopCoupon.getAmount());
                    for(ProductModel productModel:placeOrderModel.getProductModelList()){
                        shopCouponProductCategoryRelationList = shopCouponProductCategoryRelationService.getByCouponIdAndProductId(shopCoupon.getId(), shopProductService.getById(productModel.getProductId()).getProductCategoryId());
                        if(shopCouponProductCategoryRelationList.size()>0){
                            totalProductPrice = totalProductPrice.add(productModel.getPrice().multiply(new BigDecimal(productModel.getQuantity())));
                            //给所使用优惠券的商品添加标记
                            productModel.setUseCoupon(true);
                        }else{
                            productModel.setUseCoupon(false);
                        }
                    }
                    placeOrderModel.setCouponProductPrice(totalProductPrice);
                }else{
                    for(ProductModel productModel:placeOrderModel.getProductModelList()){
                        shopCouponProductCategoryRelationList = shopCouponProductCategoryRelationService.getByCouponIdAndProductId(shopCoupon.getId(), shopProductService.getById(productModel.getProductId()).getProductCategoryId());
                        if(shopCouponProductCategoryRelationList.size()>0){
                            totalProductPrice = totalProductPrice.add(productModel.getPrice().multiply(new BigDecimal(productModel.getQuantity())));
                            //给所使用优惠券的商品添加标记
                            productModel.setUseCoupon(true);
                        }else{
                            productModel.setUseCoupon(false);
                        }
                    }
                    placeOrderModel.setCouponProductPrice(totalProductPrice);
                    placeOrderModel.setCouponPrice(totalProductPrice.subtract(shopCoupon.getAmount().multiply(new BigDecimal("0.1").multiply(totalProductPrice))).setScale(2, RoundingMode.DOWN));
                }
            }else if(CouponUseTypeEnum.SPECIFIC_BRAND.getCode().equals(shopCoupon.getUseType())){
                List<ShopCouponBrandRelation> shopCouponBrandRelationList;
                BigDecimal totalProductPrice = BigDecimal.ZERO;
                if(CouponDiscountTypeEnum.FULL_REDUCTION.getCode().equals(shopCoupon.getDiscountType())){
                    placeOrderModel.setCouponPrice(shopCoupon.getAmount());
                    for(ProductModel productModel:placeOrderModel.getProductModelList()){
                        shopCouponBrandRelationList = shopCouponBrandRelationService.getByCouponIdAndBrandId(shopCoupon.getId(), shopProductService.getById(productModel.getProductId()).getBrandId());
                        if(shopCouponBrandRelationList.size()>0){
                            totalProductPrice = totalProductPrice.add(productModel.getPrice().multiply(new BigDecimal(productModel.getQuantity())));
                            //给所使用优惠券的商品添加标记
                            productModel.setUseCoupon(true);
                        }else{
                            productModel.setUseCoupon(false);
                        }
                    }
                    placeOrderModel.setCouponProductPrice(totalProductPrice);
                }else{
                    for(ProductModel productModel:placeOrderModel.getProductModelList()){
                        shopCouponBrandRelationList = shopCouponBrandRelationService.getByCouponIdAndBrandId(shopCoupon.getId(), shopProductService.getById(productModel.getProductId()).getBrandId());
                        if(shopCouponBrandRelationList.size()>0){
                            totalProductPrice = totalProductPrice.add(productModel.getPrice().multiply(new BigDecimal(productModel.getQuantity())));
                            //给所使用优惠券的商品添加标记
                            productModel.setUseCoupon(true);
                        }else{
                            productModel.setUseCoupon(false);
                        }
                    }
                    placeOrderModel.setCouponProductPrice(totalProductPrice);
                    placeOrderModel.setCouponPrice(totalProductPrice.subtract(shopCoupon.getAmount().multiply(new BigDecimal("0.1").multiply(totalProductPrice))).setScale(2, RoundingMode.DOWN));
                }
            }else{
                List<ShopCouponProductRelation> shopCouponProductRelationList;
                BigDecimal totalProductPrice = BigDecimal.ZERO;
                if(CouponDiscountTypeEnum.FULL_REDUCTION.getCode().equals(shopCoupon.getDiscountType())){
                    placeOrderModel.setCouponPrice(shopCoupon.getAmount());
                    for(ProductModel productModel:placeOrderModel.getProductModelList()){
                        shopCouponProductRelationList = shopCouponProductRelationService.getByCouponIdAndProductId(shopCoupon.getId(), productModel.getProductId());
                        if(shopCouponProductRelationList.size()>0){
                            totalProductPrice = totalProductPrice.add(productModel.getPrice().multiply(new BigDecimal(productModel.getQuantity())));
                            //给所使用优惠券的商品添加标记
                            productModel.setUseCoupon(true);
                        }else{
                            productModel.setUseCoupon(false);
                        }
                    }
                    placeOrderModel.setCouponProductPrice(totalProductPrice);
                }else{
                    for(ProductModel productModel:placeOrderModel.getProductModelList()){
                        shopCouponProductRelationList = shopCouponProductRelationService.getByCouponIdAndProductId(shopCoupon.getId(), productModel.getProductId());
                        if(shopCouponProductRelationList.size()>0){
                            totalProductPrice = totalProductPrice.add(productModel.getPrice().multiply(new BigDecimal(productModel.getQuantity())));
                            //给所使用优惠券的商品添加标记
                            productModel.setUseCoupon(true);
                        }else{
                            productModel.setUseCoupon(false);
                        }
                    }
                    placeOrderModel.setCouponProductPrice(totalProductPrice);
                    placeOrderModel.setCouponPrice(totalProductPrice.subtract(shopCoupon.getAmount().multiply(new BigDecimal("0.1").multiply(totalProductPrice))).setScale(2, RoundingMode.DOWN));
                }
            }
        }

    }

    //退款时回退优惠券
    public void refundCoupon(ShopOrder shopOrder){
        List<ShopCouponHistory> couponHistoryList = shopCouponHistoryService.list(new LambdaQueryWrapper<ShopCouponHistory>()
                .eq(ShopCouponHistory::getOrderId, shopOrder.getId()));
        if (couponHistoryList != null && couponHistoryList.size() > 0) {
            for (ShopCouponHistory couponHistory : couponHistoryList) {
                shopCouponService.updateByCount(shopCouponService.getById(couponHistory.getCouponId()), -1L, CouponUpdateType.USE.getCode());
                couponHistory.setUseStatus(CouponUseStatus.UNUSED.getCode());
                shopCouponHistoryService.updateById(couponHistory);
            }
        }
    }


}
