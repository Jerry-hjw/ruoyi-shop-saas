package com.ruoyi.shop.api.tools;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.constant.SystemConfigConstant;
import com.ruoyi.common.core.domain.ErrorResult;
import com.ruoyi.common.core.domain.model.ShopMemberModel;
import com.ruoyi.common.core.redis.CacheUtil;
import com.ruoyi.common.enums.DeleteStatus;
import com.ruoyi.common.enums.*;
import com.ruoyi.erp.common.constant.CacheKeyConstant;
import com.ruoyi.model.domain.*;
import com.ruoyi.model.exception.ApiErrorCode;
import com.ruoyi.model.exception.ApiException;
import com.ruoyi.shop.common.enums.*;
import com.ruoyi.shop.domain.*;
import com.ruoyi.shop.model.SkuSpdataModel;
import com.ruoyi.shop.model.api.request.body.order.*;
import com.ruoyi.shop.model.api.response.body.order.*;
import com.ruoyi.shop.model.coupon.ShopCouponHistoryModel;
import com.ruoyi.shop.model.order.*;
import com.ruoyi.shop.utils.TaxUtil;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Component
public class ShopPlaceOrderApiTools extends ShopBaseTools {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    /**
     * 检查库存
     */
    public void handleCheckInventory(CheckInventoryResponseBody responseBody, CheckInventoryRequestBody requestBody, HttpServletRequest request) throws Exception {
        // 1. 检查用户是否登录
        ShopMemberModel memberModel = super.getLoginUser(request);
        //2. 校验数据是否正确
        this.checkCheckInventory(requestBody,memberModel);
        //3. 处理返回数据
        this.setCheckInventoryResponseBody(responseBody,requestBody, memberModel);
    }

    public void checkCheckInventory(CheckInventoryRequestBody requestBody, ShopMemberModel shopMemberModel) {
        this.checkShopFranchiseeStatus(shopMemberModel);
    }

    public void setCheckInventoryResponseBody(CheckInventoryResponseBody responseBody, CheckInventoryRequestBody requestBody, ShopMemberModel shopMemberModel) {
        List<ShopCartItem> shopCartItemList = shopCartItemService.getListByIds(requestBody.getCartItemIds());
        Long totalCount = 0L;
        for (ShopCartItem shopCartItem : shopCartItemList) {
            if (!shopCartItemService.checkInventory(shopCartItem.getId(), shopCartItem.getQuantity())) {
                responseBody.setName(shopCartItem.getProductName());
                responseBody.setResult(false);
                return;
            }
            boolean re = true;
            if(ActivityType.ACTIVITY.getCode().equals(shopCartItem.getActivityType())){
                re = verifyQuantity(shopCartItem.getActivityType(),shopCartItem.getActivityProductId(),shopCartItem.getProductSkuId(),shopMemberModel.getId(),shopCartItem.getQuantity());
            }else if(ActivityType.SECKILL.getCode().equals(shopCartItem.getActivityType())){
                re = verifyQuantity(shopCartItem.getActivityType(),shopCartItem.getSeckillProductId(),shopCartItem.getProductSkuId(),shopMemberModel.getId(),shopCartItem.getQuantity());
            }
            if(!re){
                throw new ApiException(ApiErrorCode.CODE_02.getCode(),shopCartItem.getProductName()+"购买数量已达到上限");
            }
            totalCount = shopCartItem.getQuantity() + totalCount;
        }
        int maxCount = Integer.parseInt(sysConfigService.getConfigValueByConfigKey(OrderSettingEnums.SHOPPING.getCode()));
        if(totalCount>maxCount){
            throw new ApiException(ApiErrorCode.CODE_02.getCode(),"提交订单的商品数量已达到上限");
        }
        responseBody.setResult(true);
    }

    /**
     * 提交订单具体仓库存校验
     */
    public void handleCheckWarehouseInventory(CheckInventoryResponseBody responseBody, CheckInventoryRequestBody requestBody, HttpServletRequest request) throws Exception {
        // 1. 检查用户是否登录
        ShopMemberModel memberModel = super.getLoginUser(request);
        //2. 校验数据是否正确
        this.checkCheckWarehouseInventory(requestBody, memberModel);
        //3. 处理返回数据
        this.setCheckWarehouseInventoryResponseBody(responseBody,requestBody, memberModel);
    }

    public void checkCheckWarehouseInventory(CheckInventoryRequestBody requestBody, ShopMemberModel shopMemberModel) {
        this.checkShopFranchiseeStatus(shopMemberModel);
    }

    public void checkShopFranchiseeStatus(ShopMemberModel shopMemberModel){
        ShopMember shopMember = shopMemberService.getById(shopMemberModel.getId());
        if(shopMember.getFranchiseeId() != null){
            ShopFranchisee shopFranchisee = shopFranchiseeService.getById(shopMember.getFranchiseeId());
            if(DeleteStatus.DELETED.getCode().equals(shopFranchisee.getDeleteStatus())){
                return;
            }
            if(DistributorStatus.APPROVED.getCode().equals(shopFranchisee.getAuditStatus()) &&
                    CommonStatus.DISABLE.getCode().equals(shopFranchisee.getStatus())){
                throw new ApiException(ApiErrorCode.CODE_02.getCode(),"加盟商已被禁用，无法下单");
            }
        }
    }

    public void setCheckWarehouseInventoryResponseBody(CheckInventoryResponseBody responseBody, CheckInventoryRequestBody requestBody, ShopMemberModel shopMemberModel) {
        ShopOrder order = null;
        //3.通过memberID获取缓存中的商品信息
        PlaceOrderModel placeOrderModel = systemCacheManager.getCacheObject(String.valueOf(shopMemberModel.getId()));
        if (placeOrderModel == null || placeOrderModel.getProductModelList() == null || placeOrderModel.getProductModelList().size() == 0) {
            throw new ApiException(ApiErrorCode.CODE_500.getCode(),ApiErrorCode.CODE_500.getMessage());
        }
        if (!checkMaxPayAmount(placeOrderModel)) {
            throw new ApiException(ApiErrorCode.CODE_02.getCode(),"订单支付金额超出单笔最大交易金额");
        }
        if (!checkReceiver(placeOrderModel,shopMemberModel)) {
            throw new ApiException(ApiErrorCode.CODE_02.getCode(),"保税仓订单收货人与实名验证不相等");
        }
        //检查实际仓库商品库存是否充足
        ErrorResult result = checkWarehouseInventory(placeOrderModel);
        if (result.getCode() == 500) {
            String massage = result.getMassage();
            responseBody.setResult(false);
            throw new ApiException(ApiErrorCode.CODE_02.getCode(),massage + "，配送至该地区的仓库无货");
        } else if (result.getCode() == 400) {
            String massage = result.getMassage();
            responseBody.setResult(false);
            throw new ApiException(ApiErrorCode.CODE_02.getCode(),massage);
        }
        responseBody.setResult(true);
    }

    //当订单为保税仓时，收货人与实名验证的名字不一样时返回false
    public boolean checkReceiver(PlaceOrderModel placeOrderModel,ShopMemberModel shopMemberModel) {
        if(!WarehouseTypeEnum.BONDED.getCode().equals(placeOrderModel.getProductModelList().get(0).getWarehouseType())){
            return true;
        }
        MemberAddressModel memberAddressModel = placeOrderModel.getMemberAddressModel();
        ShopMember shopMember = shopMemberService.getById(shopMemberModel.getId());
        if(!shopMember.getRealName().equals(memberAddressModel.getName())){
            return false;
        }
        return true;
    }

    public boolean checkMaxPayAmount(PlaceOrderModel placeOrderModel) {
        Integer warehouseType = placeOrderModel.getProductModelList().get(0).getWarehouseType();
        BigDecimal payPrice = placeOrderModel.getPayPrice();
        if (WarehouseTypeEnum.BONDED.getCode().equals(warehouseType)) {
            BigDecimal maxPrice = new BigDecimal(sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.BONDED_MAX_AMOUNT));
            return payPrice.compareTo(maxPrice) != 1;
        } else if (WarehouseTypeEnum.DOMESTIC.getCode().equals(warehouseType)) {
            BigDecimal maxPrice = new BigDecimal(sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.DOMESTIC_MAX_AMOUNT));
            return payPrice.compareTo(maxPrice) != 1;
        } else {
            BigDecimal maxPrice = new BigDecimal(sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.OVERSEAS_MAX_AMOUNT));
            return payPrice.compareTo(maxPrice) != 1;
        }
    }

    public boolean verifyQuantity(Integer activityType,Long activityProductId,Long skuId,Long memberId,Long quantity){
        if(!shopOrderItemService.checkLimitProduct(activityProductId,skuId,memberId,quantity,activityType)){
            return false;
        }
        return true;
    }

    /**
     * 购物车中购买
     */
    public void handlePlaceOrder(PlaceOrderResponseBody responseBody, PlaceOrderRequestBody requestBody, HttpServletRequest request) throws Exception {
        // 1. 检查用户是否登录
        ShopMemberModel memberModel = super.getLoginUser(request);
        //2. 校验数据是否正确
        this.checkPlaceOrder(requestBody);
        //3. 处理返回数据
        this.setPlaceOrderResponseBody(responseBody,requestBody, memberModel);
    }

    public void checkPlaceOrder(PlaceOrderRequestBody requestBody) {

    }

    public void setPlaceOrderResponseBody(PlaceOrderResponseBody responseBody, PlaceOrderRequestBody requestBody, ShopMemberModel shopMemberModel) {
        responseBody.setDomesticAuthOrderAmount(sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.DOMESTIC_AUTH_ORDER_AMOUNT));
        responseBody.setOverseasAuthOrderAmount(sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.OVERSEAS_AUTH_ORDER_AMOUNT));
        List<ErpTakeArea> areas = erpTakeAreaService.list();
        responseBody.setTakeAreas(areas);
        PlaceOrderModel model = systemCacheManager.getCacheObject(String.valueOf(shopMemberModel.getId()));
        if (model != null && StringUtils.isEmpty(requestBody.getCartItemIds())) {
            model.setMemberKycModel(getKYCinfoDefault(shopMemberModel.getId()));
            responseBody.setPlaceOrderModel(model);
            systemCacheManager.setCacheObject(String.valueOf(shopMemberModel.getId()), responseBody.getPlaceOrderModel());
            return;
        }
        model = new PlaceOrderModel();
        //3.获取默认地址并添加进body
        model.setMemberAddressModel(getAddressDefault(shopMemberModel.getId()));
        //4.获取实名认证信息并添加进body
        model.setMemberKycModel(getKYCinfoDefault(shopMemberModel.getId()));
        //TODO 5.获取优惠券
        model.setMemberCouponModel(new MemberCouponModel());
        model.setMemberShipCouponModel(new MemberCouponModel());
        responseBody.setPlaceOrderModel(model);
        //6.处理商品相关属性
        this.setPlaceOrderProductRelated(responseBody, requestBody, shopMemberModel.getId());
        //7.将该body以会员ID为key给存进缓存中
        systemCacheManager.setCacheObject(String.valueOf(shopMemberModel.getId()), responseBody.getPlaceOrderModel());
    }

    //获取默认实名认证信息
    public MemberKycModel getKYCinfoDefault(Long memberId) {
        ShopMember shopMember = shopMemberService.getById(memberId);
        MemberKycModel model = new MemberKycModel();
        if (shopMember != null) {
            model.setCardNumber(shopMember.getCardNumber());
            model.setRealName(shopMember.getRealName());
        }
        return model;
    }

    //获取默认地址
    public MemberAddressModel getAddressDefault(Long memberId) {
        MemberAddressModel model = new MemberAddressModel();
        ShopMemberReceiveAddress shopMemberReceiveAddress = shopMemberReceiveAddressService.getAddressDefault(memberId);
        if (shopMemberReceiveAddress != null) {
            model.setName(shopMemberReceiveAddress.getName());
            model.setMemberReceiveAddressId(shopMemberReceiveAddress.getId());
            model.setPhoneNumber(shopMemberReceiveAddress.getPhoneNumber());
            model.setDefaultStatus(shopMemberReceiveAddress.getDefaultStatus());
            model.setRegion(shopMemberReceiveAddress.getRegion());
            model.setDetailAddress(shopMemberReceiveAddress.getProvince() + shopMemberReceiveAddress.getCity() + shopMemberReceiveAddress.getRegion() + shopMemberReceiveAddress.getDetailAddress());
        }
        return model;
    }

    //获取商品相关属性
    public void setPlaceOrderProductRelated(PlaceOrderResponseBody responseBody, PlaceOrderRequestBody requestBody, Long memberId) {
        //商品相关
        List<ProductModel> productModelList = new ArrayList<>();
        ProductModel productModel;
        ShopProduct shopProduct;
        ShopSuperWarehouse shopSuperWarehouse;
        StringBuffer spdata = null;
        List<SkuSpdataModel> skuSpdataModelList = null;
        //商品支付价格
        BigDecimal payPrice;
        //商品总价
        BigDecimal totalPrice = BigDecimal.ZERO;
        //运费
        BigDecimal shipPrice = BigDecimal.ZERO;
        //是否包邮
        Integer transFee = TransFeeType.NOFREE.getCode();

        // 税费
        BigDecimal tax = BigDecimal.ZERO;
        //优惠券费
        BigDecimal couponPrice = BigDecimal.ZERO;
        //运费优惠
        BigDecimal shipCouponPrice = BigDecimal.ZERO;

        //可用优惠券列表
        List<ShopCouponHistoryModel> shopCouponHistoryModelList = shopCouponHistoryService.getUsedCouponHistory(memberId,CouponUseStatus.UNUSED.getCode());

        List<ShopCartItem> shopCartItemList = shopCartItemService.getListByIds(requestBody.getCartItemIds());
        for (ShopCartItem shopCartItem : shopCartItemList) {
            shopProduct = shopProductService.getById(shopCartItem.getProductId());
            productModel = new ProductModel();
            productModel.setCartItemId(shopCartItem.getId());
            productModel.setProductId(shopCartItem.getProductId());
            productModel.setProductName(shopProduct.getName());
            productModel.setQuantity(shopCartItem.getQuantity());
            productModel.setWarehouseType(shopCartItem.getWarehouseType());
            productModel.setPrice(shopCartItem.getPrice());
            productModel.setProductPic(shopProduct.getPic());
            //判断是否有默认地址，如果有则给商品添加当前地址库存
            if(responseBody.getPlaceOrderModel().getMemberAddressModel() != null && responseBody.getPlaceOrderModel().getMemberAddressModel().getMemberReceiveAddressId() != null
                    && !shopCartItem.getWarehouseType().equals(WarehouseTypeEnum.OVERSEAS.getCode())){
                ShopMemberReceiveAddress shopMemberReceiveAddress = shopMemberReceiveAddressService.getById(responseBody.getPlaceOrderModel().getMemberAddressModel().getMemberReceiveAddressId());
                productModel.setStock(shopCartItemService.getInventoryByArea(shopMemberReceiveAddress.getProvince(),shopCartItem));
            }else if (shopCartItem.getWarehouseType().equals(WarehouseTypeEnum.OVERSEAS.getCode())) {
                responseBody.getPlaceOrderModel().setTakeArea(erpTakeAreaService.list().get(0).getName());
                responseBody.getPlaceOrderModel().setMapPath(erpTakeAreaService.list().get(0).getMapPath());
                productModel.setStock(shopCartItemService.getInventoryByArea(responseBody.getPlaceOrderModel().getTakeArea(),shopCartItem));
            }else{
                productModel.setStock(0L);
            }
            //计算商品总价
            totalPrice = totalPrice.add(shopCartItem.getPrice().multiply(BigDecimal.valueOf(shopCartItem.getQuantity())));
            //判断是否存在规格
            if (StringUtils.isNotEmpty(shopCartItem.getProductAttr())) {
                productModel.setProductName(productModel.getProductName());
                productModel.setSpData(spDataName(shopCartItem.getProductAttr()));
            }
            productModelList.add(productModel);
            //税费取总价，运费取所有商品中的最高值，如果包邮则所欲商品皆包邮
            if (ProductType.COMBINPRODUCT.getCode().equals(shopProduct.getProductType())) {
                //计算税费
                TaxUtil.setShopRate(shopRateService.getByRateTemplateId(shopProduct.getRateTemplateId()));
                //计算运费
                if(TransFeeType.FREE.getCode().equals(transFee) || TransFeeType.FREE.getCode().equals(shopProduct.getTransFee())){
                    shipPrice = BigDecimal.ZERO;
                    transFee = TransFeeType.FREE.getCode();
                }else{
                    shipPrice = compareShipPrice(shopProduct.getTransportTemplateId(), responseBody.getPlaceOrderModel().getMemberAddressModel().getRegion(), shopCartItem.getPrice().multiply(new BigDecimal(shopCartItem.getQuantity())), shipPrice,responseBody.getPlaceOrderModel().getMemberAddressModel().getMemberReceiveAddressId());
                }
            } else {
                shopSuperWarehouse = shopProductService.getShopSuperWarehouse(shopProduct.getId(), shopCartItem.getWarehouseType());
                //计算税费
                TaxUtil.setShopRate(shopRateService.getByRateTemplateId(shopSuperWarehouse.getRateTemplateId()));
                //计算运费
                if(TransFeeType.FREE.getCode().equals(transFee) || TransFeeType.FREE.getCode().equals(shopSuperWarehouse.getTransFee())){
                    shipPrice = BigDecimal.ZERO;
                    transFee = TransFeeType.FREE.getCode();
                }else{
                    shipPrice = compareShipPrice(shopSuperWarehouse.getTransportTemplateId(), responseBody.getPlaceOrderModel().getMemberAddressModel().getRegion(), shopCartItem.getPrice().multiply(new BigDecimal(shopCartItem.getQuantity())), shipPrice,responseBody.getPlaceOrderModel().getMemberAddressModel().getMemberReceiveAddressId());
                }
            }
            tax = tax.add(TaxUtil.calcSellPrice(productModel.getPrice().multiply(new BigDecimal(productModel.getQuantity())), shopCartItem.getWarehouseType()).subtract(shopCartItem.getPrice().multiply(new BigDecimal(productModel.getQuantity()))));

            //标记优惠券（可使用与不可使用）
            couponTools.checkItBeUsed(shopCouponHistoryModelList,shopCartItem);
        }
        payPrice = totalPrice.add(shipPrice).add(tax.setScale(2,BigDecimal.ROUND_DOWN)).subtract(couponPrice.setScale(2,BigDecimal.ROUND_DOWN));
        //获取可用积分和积分可抵扣金额
        Map<String, Object> map = shopMemberService.getIntegrationAndPrice(memberId, totalPrice);
        responseBody.getPlaceOrderModel().setIntegration((Long) map.get("integration"));
        responseBody.getPlaceOrderModel().setIntegrationPrice((BigDecimal) map.get("integrationPrice"));
        responseBody.getPlaceOrderModel().setIsIntegration(0);
        responseBody.getPlaceOrderModel().setPayPrice(payPrice.setScale(2, RoundingMode.DOWN));
        responseBody.getPlaceOrderModel().setTotalPrice(totalPrice);
        responseBody.getPlaceOrderModel().setShipPrice(shipPrice);
        responseBody.getPlaceOrderModel().setTax(tax.setScale(2, RoundingMode.DOWN));
        responseBody.getPlaceOrderModel().setCouponPrice(couponPrice.setScale(2, RoundingMode.DOWN));
        responseBody.getPlaceOrderModel().setProductModelList(productModelList);
        responseBody.getPlaceOrderModel().setTransFee(transFee);
        responseBody.getPlaceOrderModel().setShipCouponPrice(shipCouponPrice);
        //会员等级回馈折扣
        ShopDistributor shopDistributor = shopDistributorService.getByMemberId(memberId);
        if(shopDistributor != null && !DistributorStatus.APPROVED.getCode().equals(shopDistributor.getAuditStatus())){
            shopDistributor = null;
        }
        if(shopDistributor == null || DistributorLevelTypeEnums.NOT_LEVEL.getCode().equals(shopDistributor.getType()) || DistributorLevelTypeEnums.ZERO_LEVEL.getCode().equals(shopDistributor.getType())){
            responseBody.getPlaceOrderModel().setMemberDiscountAmount(shopMemberLevelService.getOrderPriceByMemberId(memberId,totalPrice).setScale(10,BigDecimal.ROUND_DOWN));
        }else{
            responseBody.getPlaceOrderModel().setMemberDiscountAmount(BigDecimal.ZERO);

        }
        responseBody.getPlaceOrderModel().setSubmitType(SubmitTypeEnum.CART.getCode());
        //将优惠券list转为model的list
        this.addMemberCouponModelList(responseBody.getPlaceOrderModel(),shopCouponHistoryModelList);
    }

    public void addMemberCouponModelList(PlaceOrderModel placeOrderModel,List<ShopCouponHistoryModel> shopCouponHistoryModelList){
        //将优惠券分类
        couponTools.checkAmountCondition(shopCouponHistoryModelList);
        List<MemberCouponModel> memberCouponList = new ArrayList<>();
        List<MemberCouponModel> memberCouponDisabledList = new ArrayList<>();
        MemberCouponModel memberCouponModel;
        for(ShopCouponHistoryModel shopCouponHistoryModel:shopCouponHistoryModelList){
            memberCouponModel = new MemberCouponModel();
            memberCouponModel.setCouponId(shopCouponHistoryModel.getCouponId());
            memberCouponModel.setMemberCouponId(shopCouponHistoryModel.getId());
            memberCouponModel.setAmount(shopCouponHistoryModel.getShopCouponModel().getAmount());
            memberCouponModel.setDiscountType(shopCouponHistoryModel.getShopCouponModel().getDiscountType());
            memberCouponModel.setMinPoint(shopCouponHistoryModel.getShopCouponModel().getMinPoint());
            memberCouponModel.setName(shopCouponHistoryModel.getShopCouponModel().getName());
            memberCouponModel.setType(shopCouponHistoryModel.getShopCouponModel().getType());
            memberCouponModel.setMemberCouponId(shopCouponHistoryModel.getId());
            memberCouponModel.setLimitedName(couponTools.setLimitName(shopCouponHistoryModel.getShopCouponModel()));
            memberCouponModel.setStartTime(shopCouponHistoryModel.getShopCouponModel().getStartTime().getTime() / 1000);
            memberCouponModel.setEndTime(shopCouponHistoryModel.getShopCouponModel().getEndTime().getTime() / 1000);
            memberCouponModel.setUseType(shopCouponHistoryModel.getShopCouponModel().getUseType());
            if(shopCouponHistoryModel.isFlag()){
                memberCouponList.add(memberCouponModel);
            }else{
                memberCouponDisabledList.add(memberCouponModel);
            }
        }
        placeOrderModel.setMemberCouponList(memberCouponList);
        placeOrderModel.setMemberCouponDisabledList(memberCouponDisabledList);
    }

    /**
     * 立即购买
     */
    public void handlePlaceOrderBuyNow(PlaceOrderResponseBody responseBody, PlaceOrderBuyNowRequestBody requestBody, HttpServletRequest request) throws Exception {
        // 1. 检查用户是否登录
        ShopMemberModel memberModel = super.getLoginUser(request);
        //2. 校验数据是否正确
        this.checkPlaceOrderBuyNow(requestBody);
        //3. 处理返回数据
        this.setPlaceOrderBuyNowResponseBody(responseBody,requestBody, memberModel);
    }

    public void checkPlaceOrderBuyNow(PlaceOrderBuyNowRequestBody requestBody) {

    }

    public void setPlaceOrderBuyNowResponseBody(PlaceOrderResponseBody responseBody, PlaceOrderBuyNowRequestBody requestBody,ShopMemberModel shopMemberModel) throws Exception {
        ShopCartItem shopCartItem = shopCartItemService.getShopCartItemBuyNow(requestBody.getSkuId(),
                requestBody.getProductId(),
                requestBody.getWarehouseType(),
                shopMemberModel.getId(),
                requestBody.getQuantity(),
                requestBody.getActivityType(),
                requestBody.getActivityId(),
                shopMemberModel.getFranchiseeType());

        if (ProductType.SINGPRODUCT.getCode().equals(shopCartItem.getProductType())) {
            if (WarehouseTypeEnum.BONDED.getCode().equals(shopCartItem.getWarehouseType())) {
                ShopBondedWarehouse warehouse = shopBondedWarehouseService.getById(shopCartItem.getProductWarehouseId());
                if (ProductPublishStatus.OFF_SALE.getCode().equals(warehouse.getStatus())) {
                    throw new ApiException(ApiErrorCode.CODE_02.getCode(), "商品已下架");
                }
            } else if (WarehouseTypeEnum.DOMESTIC.getCode().equals(shopCartItem.getWarehouseType())) {
                ShopDomesticWarehouse warehouse = shopDomesticWarehouseService.getById(shopCartItem.getProductWarehouseId());
                if (ProductPublishStatus.OFF_SALE.getCode().equals(warehouse.getStatus())) {
                    throw new ApiException(ApiErrorCode.CODE_02.getCode(), "商品已下架");
                }
            } else {
                ShopOverseasWarehouse warehouse = shopOverseasWarehouseService.getById(shopCartItem.getProductWarehouseId());
                if (ProductPublishStatus.OFF_SALE.getCode().equals(warehouse.getStatus())) {
                    throw new ApiException(ApiErrorCode.CODE_02.getCode(), "商品已下架");
                }
            }
        }

        boolean re = true;
        if(ActivityType.ACTIVITY.getCode().equals(shopCartItem.getActivityType())){
            re = verifyQuantity(shopCartItem.getActivityType(),shopCartItem.getActivityProductId(),shopCartItem.getProductSkuId(),shopMemberModel.getId(),shopCartItem.getQuantity());
        }else if(ActivityType.SECKILL.getCode().equals(shopCartItem.getActivityType())){
            re = verifyQuantity(shopCartItem.getActivityType(),shopCartItem.getSeckillProductId(),shopCartItem.getProductSkuId(),shopMemberModel.getId(),shopCartItem.getQuantity());
        }
        if(!re){
            throw new ApiException(ApiErrorCode.CODE_02.getCode(),shopCartItem.getProductName()+"购买数量已达到上限");
        }
        //添加系统配置项
        responseBody.setDomesticAuthOrderAmount(sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.DOMESTIC_AUTH_ORDER_AMOUNT));
        responseBody.setOverseasAuthOrderAmount(sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.OVERSEAS_AUTH_ORDER_AMOUNT));
        List<ErpTakeArea> areas = erpTakeAreaService.list();
        responseBody.setTakeAreas(areas);
        PlaceOrderModel model = new PlaceOrderModel();
        //3.获取默认地址并添加进body
        model.setMemberAddressModel(getAddressDefault(shopMemberModel.getId()));
        //4.获取实名认证信息并添加进body
        model.setMemberKycModel(getKYCinfoDefault(shopMemberModel.getId()));
        //TODO 5.获取优惠券
        model.setMemberCouponModel(new MemberCouponModel());
        model.setMemberShipCouponModel(new MemberCouponModel());
        responseBody.setPlaceOrderModel(model);
        //6.处理商品相关属性
        this.setPlaceOrderProductRelated(responseBody, shopMemberModel.getId(),shopCartItem);
        //7.将该body以会员ID为key给存进缓存中
        systemCacheManager.setCacheObject(String.valueOf(shopMemberModel.getId()), responseBody.getPlaceOrderModel());
    }

    //获取商品相关属性（立即购买）
    public void setPlaceOrderProductRelated(PlaceOrderResponseBody responseBody, Long memberId,ShopCartItem shopCartItem) {
        //商品相关
        List<ProductModel> productModelList = new ArrayList<>();
        ProductModel productModel;
        ShopProduct shopProduct;
        ShopSuperWarehouse shopSuperWarehouse;
        StringBuffer spdata = null;
        List<SkuSpdataModel> skuSpdataModelList = null;
        //商品支付价格
        BigDecimal payPrice;
        //商品总价
        BigDecimal totalPrice = BigDecimal.ZERO;
        //运费
        BigDecimal shipPrice = BigDecimal.ZERO;
        //是否包邮
        Integer transFee = TransFeeType.NOFREE.getCode();

        // 税费
        BigDecimal tax = BigDecimal.ZERO;
        //优惠券费
        BigDecimal couponPrice = BigDecimal.ZERO;
        //运费优惠
        BigDecimal shipCouponPrice = BigDecimal.ZERO;

        //可用优惠券列表
        List<ShopCouponHistoryModel> shopCouponHistoryModelList = shopCouponHistoryService.getUsedCouponHistory(memberId,CouponUseStatus.UNUSED.getCode());
        shopProduct = shopProductService.getById(shopCartItem.getProductId());
        productModel = new ProductModel();
        productModel.setCartItemId(shopCartItem.getId());
        productModel.setProductId(shopCartItem.getProductId());
        productModel.setProductName(shopProduct.getName());
        productModel.setQuantity(shopCartItem.getQuantity());
        productModel.setWarehouseType(shopCartItem.getWarehouseType());
        productModel.setPrice(shopCartItem.getPrice());
        productModel.setProductPic(shopProduct.getPic());
        //判断是否有默认地址，如果有则给商品添加当前地址库存
        if(responseBody.getPlaceOrderModel().getMemberAddressModel() != null && responseBody.getPlaceOrderModel().getMemberAddressModel().getMemberReceiveAddressId() != null
                && !shopCartItem.getWarehouseType().equals(WarehouseTypeEnum.OVERSEAS.getCode())){
            ShopMemberReceiveAddress shopMemberReceiveAddress = shopMemberReceiveAddressService.getById(responseBody.getPlaceOrderModel().getMemberAddressModel().getMemberReceiveAddressId());
            productModel.setStock(shopCartItemService.getInventoryByArea(shopMemberReceiveAddress.getProvince(),shopCartItem));
        }else if (shopCartItem.getWarehouseType().equals(WarehouseTypeEnum.OVERSEAS.getCode())) {
            responseBody.getPlaceOrderModel().setTakeArea(erpTakeAreaService.list().get(0).getName());
            responseBody.getPlaceOrderModel().setMapPath(erpTakeAreaService.list().get(0).getMapPath());
            productModel.setStock(shopCartItemService.getInventoryByArea(responseBody.getPlaceOrderModel().getTakeArea(),shopCartItem));
        }else{
            productModel.setStock(0L);
        }
        //计算商品总价
        totalPrice = totalPrice.add(shopCartItem.getPrice().multiply(BigDecimal.valueOf(shopCartItem.getQuantity())));
        //判断是否存在规格
        if (StringUtils.isNotEmpty(shopCartItem.getProductAttr())) {
            productModel.setProductName(productModel.getProductName());
            productModel.setSpData(spDataName(shopCartItem.getProductAttr()));
        }
        productModelList.add(productModel);
        //税费取总价，运费取所有商品中的最高值，如果包邮则所欲商品皆包邮
        if (ProductType.COMBINPRODUCT.getCode().equals(shopProduct.getProductType())) {
            //计算税费
            TaxUtil.setShopRate(shopRateService.getByRateTemplateId(shopProduct.getRateTemplateId()));
            //计算运费
            if(TransFeeType.FREE.getCode().equals(transFee) || TransFeeType.FREE.getCode().equals(shopProduct.getTransFee())){
                shipPrice = BigDecimal.ZERO;
                transFee = TransFeeType.FREE.getCode();
            }else{
                shipPrice = compareShipPrice(shopProduct.getTransportTemplateId(), responseBody.getPlaceOrderModel().getMemberAddressModel().getRegion(), shopCartItem.getPrice().multiply(new BigDecimal(shopCartItem.getQuantity())), shipPrice,responseBody.getPlaceOrderModel().getMemberAddressModel().getMemberReceiveAddressId());
            }
        } else {
            //单品
            shopSuperWarehouse = shopProductService.getShopSuperWarehouse(shopProduct.getId(), shopCartItem.getWarehouseType());
            //计算税费
            TaxUtil.setShopRate(shopRateService.getByRateTemplateId(shopSuperWarehouse.getRateTemplateId()));
            //计算运费
            if(TransFeeType.FREE.getCode().equals(transFee) || TransFeeType.FREE.getCode().equals(shopSuperWarehouse.getTransFee())){
                shipPrice = BigDecimal.ZERO;
                transFee = TransFeeType.FREE.getCode();
            }else{
                shipPrice = compareShipPrice(shopSuperWarehouse.getTransportTemplateId(), responseBody.getPlaceOrderModel().getMemberAddressModel().getRegion(), shopCartItem.getPrice().multiply(new BigDecimal(shopCartItem.getQuantity())), shipPrice,responseBody.getPlaceOrderModel().getMemberAddressModel().getMemberReceiveAddressId());
            }
        }
        tax = tax.add(TaxUtil.calcSellPrice(productModel.getPrice().multiply(new BigDecimal(productModel.getQuantity())), shopCartItem.getWarehouseType()).subtract(shopCartItem.getPrice().multiply(new BigDecimal(productModel.getQuantity()))));

        //标记优惠券（可使用与不可使用）
        couponTools.checkItBeUsed(shopCouponHistoryModelList,shopCartItem);
        //支付价格
        payPrice = totalPrice.add(shipPrice).add(tax.setScale(2,BigDecimal.ROUND_DOWN)).subtract(couponPrice.setScale(2,BigDecimal.ROUND_DOWN));
        //获取可用积分和积分可抵扣金额
        Map<String, Object> map = shopMemberService.getIntegrationAndPrice(memberId, totalPrice);
        responseBody.getPlaceOrderModel().setIntegration((Long) map.get("integration"));
        responseBody.getPlaceOrderModel().setIntegrationPrice((BigDecimal) map.get("integrationPrice"));
        responseBody.getPlaceOrderModel().setIsIntegration(0);
        responseBody.getPlaceOrderModel().setPayPrice(payPrice.setScale(2, RoundingMode.DOWN));
        responseBody.getPlaceOrderModel().setTotalPrice(totalPrice);
        responseBody.getPlaceOrderModel().setShipPrice(shipPrice);
        responseBody.getPlaceOrderModel().setTax(tax.setScale(2, RoundingMode.DOWN));
        responseBody.getPlaceOrderModel().setCouponPrice(couponPrice.setScale(2, RoundingMode.DOWN));
        responseBody.getPlaceOrderModel().setProductModelList(productModelList);
        responseBody.getPlaceOrderModel().setTransFee(transFee);
        responseBody.getPlaceOrderModel().setShipCouponPrice(shipCouponPrice);
        //会员等级回馈折扣
        ShopDistributor shopDistributor = shopDistributorService.getByMemberId(memberId);
        if(shopDistributor != null && !DistributorStatus.APPROVED.getCode().equals(shopDistributor.getAuditStatus())){
            shopDistributor = null;
        }
        if(shopDistributor == null || DistributorLevelTypeEnums.NOT_LEVEL.getCode().equals(shopDistributor.getType()) || DistributorLevelTypeEnums.ZERO_LEVEL.getCode().equals(shopDistributor.getType())){
            responseBody.getPlaceOrderModel().setMemberDiscountAmount(shopMemberLevelService.getOrderPriceByMemberId(memberId,totalPrice).setScale(10,BigDecimal.ROUND_DOWN));
        }else{
            responseBody.getPlaceOrderModel().setMemberDiscountAmount(BigDecimal.ZERO);

        }
        responseBody.getPlaceOrderModel().setSubmitType(SubmitTypeEnum.BUY_NOW.getCode());
        responseBody.getPlaceOrderModel().setShopCartItem(shopCartItem);
        //将优惠券list转为model的list
        this.addMemberCouponModelList(responseBody.getPlaceOrderModel(),shopCouponHistoryModelList);
    }

    /**
     * 提交订单
     */
    public void handleSubmitOrder(SubmitOrderResponseBody responseBody, SubmitOrderRequestBody requestBody, HttpServletRequest request) throws Exception {
        // 1. 检查用户是否登录
        ShopMemberModel memberModel = super.getLoginUser(request);
        //2. 校验数据是否正确
        this.checkSubmitOrder(requestBody, memberModel);
        //3. 处理返回数据
        this.setSubmitOrderResponseBody(responseBody,requestBody, memberModel);
    }

    public void checkSubmitOrder(SubmitOrderRequestBody requestBody, ShopMemberModel shopMemberModel) {
        this.checkShopFranchiseeStatus(shopMemberModel);
    }

    public void setSubmitOrderResponseBody(SubmitOrderResponseBody responseBody, SubmitOrderRequestBody requestBody, ShopMemberModel shopMemberModel) {
        logger.info("提交订单，会员:" + shopMemberModel.getId());
        ShopOrder order;
        if (requestBody.getOrderId() == null) {
            try {
                CacheUtil.getLock(CacheKeyConstant.STOCK_LOCK);
                logger.info("====saveOrder Lock:" + CacheKeyConstant.STOCK_LOCK);

                //3.通过memberID获取缓存中的商品信息
                PlaceOrderModel placeOrderModel = systemCacheManager.getCacheObject(String.valueOf(shopMemberModel.getId()));
                if (placeOrderModel == null || placeOrderModel.getProductModelList() == null || placeOrderModel.getProductModelList().size() == 0) {
                    throw new ApiException(ApiErrorCode.CODE_500.getCode(), ApiErrorCode.CODE_500.getMessage());
                }
                //检查库存是否充足
                ErrorResult result = checkWarehouseInventory(placeOrderModel);
                if (result.getCode() == 500) {
                    String massage = result.getMassage();
                    throw new ApiException(ApiErrorCode.CODE_02.getCode(), massage + "，配送至该地区的仓库无货");
                } else if (result.getCode() == 400) {
                    String massage = result.getMassage();
                    throw new ApiException(ApiErrorCode.CODE_02.getCode(), massage);
                }
                //4.处理数据，保存进数据库
                order = shopOrderService.saveOrder(placeOrderModel, shopMemberModel);
                //将缓存中的商品信息删除
                systemCacheManager.deleteObject(String.valueOf(shopMemberModel.getId()));
            }finally {
                CacheUtil.unlock(CacheKeyConstant.STOCK_LOCK);
                logger.info("====saveOrder unLock:" + CacheKeyConstant.STOCK_LOCK);
            }

        } else {
            order = shopOrderService.getById(requestBody.getOrderId());
        }
        BigDecimal bankAmount = new BigDecimal(sysConfigService.getConfigValueByConfigKey(OrderSettingEnums.BANK.getCode()));
        responseBody.setOrderId(order.getId());
        BigDecimal payAmount = order.getTotalAmount().add(order.getTax()).add(order.getFreightAmount())
                .subtract(order.getCouponAmount())
                .subtract(order.getMemberDiscountAmount())
                .subtract(order.getIntegrationAmount())
                .subtract(order.getShippingCouponAmount());
        responseBody.setPayPrice(payAmount);
        String exchangeRateStr = sysConfigService.getConfigValueByConfigKey("uepay.exchangeRate");
        if(exchangeRateStr != null){
            BigDecimal exchangeRate = new BigDecimal(exchangeRateStr);
            responseBody.setExchangeRate(exchangeRate);
            BigDecimal mopAmount = order.getPayAmount().multiply(exchangeRate).setScale(2, RoundingMode.HALF_UP);
            responseBody.setMopPrice(mopAmount);
        }
        responseBody.setBankLimit(payAmount.compareTo(bankAmount) <= 0);
        responseBody.setTime(this.getCancelTimeOut(order));
    }

    public ErrorResult checkWarehouseInventory(PlaceOrderModel placeOrderModel) {
        ErrorResult result = new ErrorResult(200, "成功");
        Integer warehouseType = placeOrderModel.getProductModelList().get(0).getWarehouseType();
        //订单地区
        ErpWarehouse warehouse = new ErpWarehouse();
        if (warehouseType.equals(WarehouseTypeEnum.OVERSEAS.getCode())) {
            ErpTakeArea takeArea = erpTakeAreaService.getOne(new LambdaQueryWrapper<ErpTakeArea>().eq(ErpTakeArea::getName, placeOrderModel.getTakeArea()));
            ErpWarehouseAreaInterm warehouseAreaInterm = erpWarehouseAreaIntermService.getOne(new LambdaQueryWrapper<ErpWarehouseAreaInterm>()
                    .eq(ErpWarehouseAreaInterm::getTakeAreaId, takeArea.getId())
                    .eq(ErpWarehouseAreaInterm::getIsMainWarehouse, 1));
            if (warehouseAreaInterm != null) {
                warehouse = erpWarehouseService.getById(warehouseAreaInterm.getWarehouseId());
            }
        } else {
            //订单地区
            ShopMemberReceiveAddress shopMemberReceiveAddress = shopMemberReceiveAddressService.getById(placeOrderModel.getMemberAddressModel().getMemberReceiveAddressId());
            ErpArea area = erpAreaService.getOne(new LambdaQueryWrapper<ErpArea>().eq(ErpArea::getName, shopMemberReceiveAddress.getProvince()));
            warehouse = erpWarehouseService.getByTypeAndAreaId(warehouseType, area.getId());
        }
        if (warehouse != null) {
            List<ProductModel> productModelList = placeOrderModel.getProductModelList();
            ShopCartItem shopCartItem;
            for (ProductModel productModel : productModelList) {
                if(SubmitTypeEnum.BUY_NOW.getCode().equals(placeOrderModel.getSubmitType())){
                    shopCartItem = placeOrderModel.getShopCartItem();
                }else{
                    shopCartItem = shopCartItemService.getById(productModel.getCartItemId());
                }

                logger.info(" productModel " + productModel);
                logger.info(" shopCartItem " + shopCartItem);
                if (productModel.getPrice().compareTo(shopCartItem.getPrice()) !=0) {
                    throw new ApiException(ApiErrorCode.CODE_01.getCode(), shopCartItem.getProductName() + "商品价格有变动，请重新下单！");
                }
                if (productModel.getPrice().compareTo(BigDecimal.ZERO) <=0) {
                    throw new ApiException(ApiErrorCode.CODE_01.getCode(), shopCartItem.getProductName() + "商品价格为0，无法下单！");
                }

                if (shopCartItem.getActivityType().equals(ActivityType.COMMON.getCode())) {
                    ErpInventory erpInventory = null;
                    List<ErpInventory> erpInventoryList = this.erpInventoryService.getInventory(warehouse.getId(), shopCartItem.getProductId(), shopCartItem.getProductSkuId());
                    if (erpInventoryList.size() > 0) {
                        erpInventory = erpInventoryList.get(0);
                    }
                    if (erpInventory == null || erpInventory.getSalesInventory() == null || (erpInventory.getSalesInventory() < shopCartItem.getQuantity().intValue())) {
                        result.setCode(500);
                        result.setMassage(shopCartItem.getProductName());
                    }
                }
                if (shopCartItem.getActivityType().equals(ActivityType.ACTIVITY.getCode())) {
                    ShopActivitySku shopActivitySku = shopActivitySkuService.getByAcProductId(shopCartItem.getActivityProductId(), null, shopCartItem.getProductSkuId());
                    ShopActivity shopActivity = shopActivityService.getBySkuId(shopActivitySku.getId());
                    if(!ShopActivityStatusEnums.IN_PROGRESS.getCode().equals(shopActivity.getStatus())){
                        result.setCode(400);
                        result.setMassage(shopCartItem.getProductName()+"的活动已结束");
                        return result;
                    }
                    if(shopActivitySku.getSurplusStock() < productModel.getQuantity()){
                        result.setCode(400);
                        result.setMassage(shopCartItem.getProductName()+"库存不足");
                        return result;
                    }
                    ErpWarehouse erpWarehouse;
                    ShopActivitySkuWarehouse shopActivitySkuWarehouse = shopActivitySkuWarehouseService.getOne(new LambdaQueryWrapper<ShopActivitySkuWarehouse>()
                            .eq(ShopActivitySkuWarehouse::getActivitySkuId, shopActivitySku.getId()));
                    erpWarehouse = erpWarehouseService.getById(shopActivitySkuWarehouse.getWarehouseId());
                    if (!erpWarehouse.getId().equals(warehouse.getId())) {
                        result.setCode(500);
                        result.setMassage(shopCartItem.getProductName());
                    }
                }

                if (shopCartItem.getActivityType().equals(ActivityType.SECKILL.getCode())) {
                    ShopSeckillActivityTimeSku shopSeckillActivityTimeSku = shopSeckillActivityTimeSkuService.getByAcProductId(shopCartItem.getSeckillProductId(), null, shopCartItem.getProductSkuId());
                    ShopSecondkillActivity shopSecondkillActivity = shopSecondkillActivityService.getBySkuId(shopSeckillActivityTimeSku.getId());
                    if(!ShopActivityStatusEnums.IN_PROGRESS.getCode().equals(shopSecondkillActivity.getStatus())){
                        result.setCode(400);
                        result.setMassage(shopCartItem.getProductName()+"的活动已结束");
                        return result;
                    }
                    if(shopSeckillActivityTimeSku.getSurplusStock() < productModel.getQuantity()){
                        result.setCode(400);
                        result.setMassage(shopCartItem.getProductName()+"库存不足");
                        return result;
                    }
                    ErpWarehouse erpWarehouse;
                    ShopSeckillTimeSkuWarehouse shopSeckillTimeSkuWarehouse = shopSeckillTimeSkuWarehouseService.getOne(new LambdaQueryWrapper<ShopSeckillTimeSkuWarehouse>()
                            .eq(ShopSeckillTimeSkuWarehouse::getSeckillTimeSkuId, shopSeckillActivityTimeSku.getId()));
                    erpWarehouse = erpWarehouseService.getById(shopSeckillTimeSkuWarehouse.getWarehouseId());
                    if (!erpWarehouse.getId().equals(warehouse.getId())) {
                        result.setCode(500);
                        result.setMassage(shopCartItem.getProductName());
                    }
                }
            }
        } else {
            result.setCode(400);
            result.setMassage("配送地区的仓库库存不足");
        }
        return result;
    }

    /**
     * 设置订单备注
     */
    public void handleSetOrderNote(SetOrderNoteResponseBody responseBody, SetOrderNoteRequestBody requestBody, HttpServletRequest request) throws Exception {
        // 1. 检查用户是否登录
        ShopMemberModel memberModel = super.getLoginUser(request);
        //2. 校验数据是否正确
        this.checkSetOrderNote(requestBody);
        //3. 处理返回数据
        this.setOrderNoteResponseBody(responseBody,requestBody, memberModel);
    }

    public void checkSetOrderNote(SetOrderNoteRequestBody requestBody) {

    }

    public void setOrderNoteResponseBody(SetOrderNoteResponseBody responseBody, SetOrderNoteRequestBody requestBody, ShopMemberModel shopMemberModel) {
        PlaceOrderModel model = systemCacheManager.getCacheObject(String.valueOf(shopMemberModel.getId()));
        if (model == null) {
            throw new ApiException(ApiErrorCode.CODE_02.getCode(),"当前未找到提交订单");
        }
        model.setNote(requestBody.getNote());
        //7.将该body以会员ID为key给存进缓存中
        systemCacheManager.setCacheObject(String.valueOf(shopMemberModel.getId()), model);
    }

    /**
     * 是否开启积分抵扣
     */
    public void handleSetIntegral(SetIntegralResponseBody responseBody, SetIntegralRequestBody requestBody, HttpServletRequest request) throws Exception {
        // 1. 检查用户是否登录
        ShopMemberModel memberModel = super.getLoginUser(request);
        //2. 校验数据是否正确
        this.checkSetIntegral(requestBody);
        //3. 处理返回数据
        this.setSetIntegralResponseBody(responseBody,requestBody, memberModel);
    }

    public void checkSetIntegral(SetIntegralRequestBody requestBody) {

    }

    public void setSetIntegralResponseBody(SetIntegralResponseBody responseBody, SetIntegralRequestBody requestBody, ShopMemberModel shopMemberModel) {
        PlaceOrderModel placeOrderModel = systemCacheManager.getCacheObject(String.valueOf(shopMemberModel.getId()));
        if (placeOrderModel == null || placeOrderModel.getProductModelList() == null || placeOrderModel.getProductModelList().size() == 0) {
            throw new ApiException(ApiErrorCode.CODE_500.getCode(),ApiErrorCode.CODE_500.getMessage());
        }
        placeOrderModel.setIsIntegration(requestBody.getIsIntegration());
        if (requestBody.getIsIntegration() == 0) {
            placeOrderModel.setPayPrice(placeOrderModel.getPayPrice().add(placeOrderModel.getIntegrationPrice()));
        } else {
            placeOrderModel.setPayPrice(placeOrderModel.getPayPrice().subtract(placeOrderModel.getIntegrationPrice()));
        }
        systemCacheManager.setCacheObject(String.valueOf(shopMemberModel.getId()), placeOrderModel);
        responseBody.setPlaceOrderModel(placeOrderModel);
    }

}
