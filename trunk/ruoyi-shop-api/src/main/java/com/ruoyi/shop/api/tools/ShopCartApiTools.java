package com.ruoyi.shop.api.tools;

import com.ruoyi.common.core.domain.model.ShopMemberModel;
import com.ruoyi.common.enums.SecondkillActivityTimeStatusEnums;
import com.ruoyi.common.enums.ShopActivityStatusEnums;
import com.ruoyi.common.utils.bean.BeanUtils;
import com.ruoyi.model.exception.ApiErrorCode;
import com.ruoyi.model.exception.ApiException;
import com.ruoyi.shop.common.enums.ActivityType;
import com.ruoyi.shop.common.enums.DeleteStatus;
import com.ruoyi.shop.common.enums.ProductPublishStatus;
import com.ruoyi.shop.common.enums.WarehouseTypeEnum;
import com.ruoyi.shop.domain.*;
import com.ruoyi.shop.model.ShopCartItemModel;
import com.ruoyi.shop.model.api.request.body.AddCartItemRequestBody;
import com.ruoyi.shop.model.api.request.body.GetMemberCartItemRequestBody;
import com.ruoyi.shop.model.api.request.body.order.AddCartItemByOrderRequestBody;
import com.ruoyi.shop.model.api.request.body.order.UpdateCartRequestBody;
import com.ruoyi.shop.model.api.response.body.AddCartItemResponseBody;
import com.ruoyi.shop.model.api.response.body.GetMemberCartItemModel;
import com.ruoyi.shop.model.api.response.body.GetMemberCartItemResponseBody;
import com.ruoyi.shop.model.api.response.body.order.AddCartItemByOrderResponseBody;
import com.ruoyi.shop.model.api.response.body.order.UpdateCartResponseBody;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.List;

@Component
public class ShopCartApiTools extends ShopBaseTools {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    /**
     * 修改购物车商品的数量
     */
    public void handleGetMemberCartItem(GetMemberCartItemResponseBody responseBody, GetMemberCartItemRequestBody requestBody, HttpServletRequest request) throws Exception {
        // 1. 检查用户是否登录
        ShopMemberModel memberModel = super.getLoginUser(request);
        //2. 校验数据是否正确
        this.checkGetMemberCartItem(requestBody);
        //3. 处理返回数据
        this.setGetMemberCartItemResponseBody(responseBody,requestBody, memberModel);
    }

    public void checkGetMemberCartItem(GetMemberCartItemRequestBody requestBody) {

    }

    public void setGetMemberCartItemResponseBody(GetMemberCartItemResponseBody responseBody, GetMemberCartItemRequestBody requestBody, ShopMemberModel shopMemberModel) {
        responseBody.setGetMemberCartItemBondedModels(shopCartItemsToModels(shopCartItemService.getCartModelListByMemberId(shopMemberModel.getId(), WarehouseTypeEnum.BONDED.getCode())));
        responseBody.setGetMemberCartItemDomesticModels(shopCartItemsToModels(shopCartItemService.getCartModelListByMemberId(shopMemberModel.getId(), WarehouseTypeEnum.DOMESTIC.getCode())));
        responseBody.setGetMemberCartItemOverseasModels(shopCartItemsToModels(shopCartItemService.getCartModelListByMemberId(shopMemberModel.getId(), WarehouseTypeEnum.OVERSEAS.getCode())));
    }

    //将ShopCartItemModel对象转为GetMemberCartItemModel对象
    public List<GetMemberCartItemModel> shopCartItemsToModels(List<ShopCartItemModel> shopCartItemModels) {
        //正常商品
        List<GetMemberCartItemModel> getMemberCartItemModels = new ArrayList<>();
        //过期商品
        List<GetMemberCartItemModel> getMemberCartItemOffModels = new ArrayList<>();
        GetMemberCartItemModel model;
        for (ShopCartItemModel shopCartItemModel : shopCartItemModels) {
            model = new GetMemberCartItemModel();
            BeanUtils.copyNotNullProperties(shopCartItemModel, model);
            //给商品名称添加规格
            if (StringUtils.isNotEmpty(shopCartItemModel.getProductAttr())) {
                model.setProductName(model.getProductName());
                model.setProductAttr(spDataName(shopCartItemModel.getProductAttr()));
            }
            //判断为正常商品还是过期商品
            if (DeleteStatus.Y.getCode().equals(shopCartItemModel.getProductDeleteStatus()) ||
                    ProductPublishStatus.OFF_SALE.getCode().equals(shopCartItemModel.getProductStatus()) ||
                    ProductPublishStatus.OFF_SALE.getCode().equals(shopCartItemModel.getProductWarehouseStatus())) {
                model.setStatus(ProductPublishStatus.OFF_SALE.getCode());
                getMemberCartItemOffModels.add(model);
            } else {
                //判断是否为活动商品
                if (!ActivityType.COMMON.getCode().equals(shopCartItemModel.getActivityType())) {
                    Long acId = shopCartItemModel.getActivityProductId();
                    if (ActivityType.SECKILL.getCode().equals(shopCartItemModel.getActivityType())) {
                        acId = shopCartItemModel.getSeckillProductId();
                        model.setStockQuantity(shopSeckillActivityTimeSkuService.getByAcProductId(shopCartItemModel.getSeckillProductId(),null,shopCartItemModel.getProductSkuId()).getSurplusStock().longValue());
                    }else{
                        model.setStockQuantity(shopActivitySkuService.getByAcProductId(shopCartItemModel.getActivityProductId(),null,shopCartItemModel.getProductSkuId()).getSurplusStock().longValue());
                    }
                    String acStatus = shopCartItemService.getActivityStatus(acId, shopCartItemModel.getActivityType());
                    //判断活动状态是否是已开始
                    if (!ShopActivityStatusEnums.IN_PROGRESS.getCode().equals(acStatus)) {
                        model.setStatus(ProductPublishStatus.OFF_SALE.getCode());
                    } else {
                        model.setStatus(ProductPublishStatus.ON_SALE.getCode());
                    }
                } else {
                    model.setStatus(ProductPublishStatus.ON_SALE.getCode());
                }
                model.setIsCollection(shopCartItemModel.getIsCollection() == null ? 1 : shopCartItemModel.getIsCollection());
                getMemberCartItemModels.add(model);
            }
        }
        //将过期商品加到正常商品后面
        getMemberCartItemModels.addAll(getMemberCartItemOffModels);
        return getMemberCartItemModels;
    }

    /**
     * 修改购物车商品的数量
     */
    public void handleUpdateCart(UpdateCartResponseBody responseBody, UpdateCartRequestBody requestBody, HttpServletRequest request) throws Exception {
        // 1. 检查用户是否登录
        super.getLoginUser(request);
        //2. 校验数据是否正确
        this.checkUpdateCart(requestBody);
        //3. 处理返回数据
        this.setUpdateCartResponseBody(responseBody,requestBody);
    }

    public void checkUpdateCart(UpdateCartRequestBody requestBody) {

    }

    public void setUpdateCartResponseBody(UpdateCartResponseBody responseBody, UpdateCartRequestBody requestBody) {
        boolean re = shopCartItemService.updateQuantityById(requestBody.getId(), requestBody.getQuantity());
        if (!re) {
            throw new ApiException(ApiErrorCode.CODE_02.getCode(),"删除购物车失败");
        }
    }

    /**
     * 删除购物车
     */
    public void handleDeleteCart(UpdateCartResponseBody responseBody, UpdateCartRequestBody requestBody, HttpServletRequest request) throws Exception {
        // 1. 检查用户是否登录
        super.getLoginUser(request);
        //2. 校验数据是否正确
        this.checkDeleteCart(requestBody);
        //3. 处理返回数据
        this.setDeleteCartResponseBody(responseBody,requestBody);
    }

    public void checkDeleteCart(UpdateCartRequestBody requestBody) {

    }

    public void setDeleteCartResponseBody(UpdateCartResponseBody responseBody, UpdateCartRequestBody requestBody) {
        boolean re = shopCartItemService.removeById(requestBody.getId());
        if (!re) {
            throw new ApiException(ApiErrorCode.CODE_02.getCode(),"删除购物车失败");
        }
    }


    /**
     * 加入购物车
     */
    @Transactional(rollbackFor = Exception.class)
    public void handleAddCartItem(AddCartItemResponseBody responseBody, AddCartItemRequestBody requestBody, HttpServletRequest request) throws Exception {
        try {
            // 1. 检查用户是否登录
            ShopMemberModel memberModel = super.getLoginUser(request);
            //2. 校验数据是否正确
            this.checkAddCartItem(requestBody);
            //3. 处理返回数据
            this.setAddCartItemResponseBody(responseBody,requestBody, memberModel);
        }catch (ApiException e){
            throw new ApiException(e.getCode(),e.getMessage());
        }catch (Exception e){
            logger.error(ExceptionUtils.getStackTrace(e));
            throw new RuntimeException("回滚事务");
        }

    }

    public void checkAddCartItem(AddCartItemRequestBody requestBody) {

    }

    public void setAddCartItemResponseBody(AddCartItemResponseBody responseBody, AddCartItemRequestBody requestBody, ShopMemberModel shopMemberModel) throws Exception {
        //3.判断购物车中是否已存在该商品
        ShopCartItem shopCartItem = shopCartItemService.getOneByMemberId(requestBody.getProductId(),
                requestBody.getSkuId(),
                requestBody.getWarehouseType(),
                shopMemberModel.getId(),
                requestBody.getActivityType(),
                requestBody.getActivityId());
        if (shopCartItem != null) {
            shopCartItemService.updateQuantityById(shopCartItem.getId(), shopCartItem.getQuantity() + requestBody.getQuantity());
            return;
        }
        //暂时不用
//            int count = shopCartItemService.count(new LambdaQueryWrapper<ShopCartItem>().eq(ShopCartItem::getMemberId, shopMemberModel.getId()));
//            int maxCount = Integer.parseInt(sysConfigService.getConfigValueByConfigKey(OrderSettingEnums.SHOPPING.getCode()));
//            if (count + 1 > maxCount) {
//                apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId(), "购物车数量已达上限"));
//                apiResponse.setBody(responseBody);
//                return apiResponse;
//            }
        //3.保存购物车信息
        boolean re = shopCartItemService.saveCartItemBySkuId(requestBody.getSkuId(),
                requestBody.getProductId(),
                requestBody.getWarehouseType(),
                shopMemberModel.getId(),
                requestBody.getQuantity(),
                requestBody.getActivityType(),
                requestBody.getActivityId(),
                shopMemberModel.getFranchiseeType());
        if (!re) {
            throw new ApiException(ApiErrorCode.CODE_02.getCode(),"保存购物车失败");
        }
    }

    /**
     * 再来一单将商品添加进购物车
     */
    @Transactional(rollbackFor = Exception.class)
    public void handleAddCartItemByOrder(AddCartItemByOrderResponseBody responseBody, AddCartItemByOrderRequestBody requestBody, HttpServletRequest request) throws Exception {
        try {
            // 1. 检查用户是否登录
            ShopMemberModel memberModel =  super.getLoginUser(request);
            //2. 校验数据是否正确
            this.checkAddCartItemByOrder(requestBody);
            //3. 处理返回数据
            this.setAddCartItemByOrderResponseBody(responseBody,requestBody, memberModel);
        }catch (ApiException e){
            throw new ApiException(e.getCode(),e.getMessage());
        }catch (Exception e){
            logger.error(ExceptionUtils.getStackTrace(e));
            throw new RuntimeException("回滚事务");
        }

    }

    public void checkAddCartItemByOrder(AddCartItemByOrderRequestBody requestBody) {
        if(requestBody.getOrderId() == null){
            throw new ApiException(ApiErrorCode.CODE_02.getCode(),"订单ID不能为空");
        }
    }

    public void setAddCartItemByOrderResponseBody(AddCartItemByOrderResponseBody responseBody, AddCartItemByOrderRequestBody requestBody, ShopMemberModel shopMemberModel) throws Exception {
        ShopOrder shopOrder = this.shopOrderService.getById(requestBody.getOrderId());
        if(shopOrder == null){
            throw new ApiException(ApiErrorCode.CODE_02.getCode(),"找不到相应的订单");
        }
        List<ShopOrderItem> shopOrderItemList = shopOrderItemService.getOrderItemListByOrderId(shopOrder.getId());
        ShopCartItem shopCartItem;
        ShopProductDetail shopProductDetail;
        Long activityProductId = null;
        Long activityProductSkuId;
        List<Long> cartItemIds = new ArrayList<>();
        for(ShopOrderItem shopOrderItem:shopOrderItemList){
            boolean status = true;
            activityProductSkuId = shopOrderItem.getProductSkuId();
            if(ActivityType.ACTIVITY.getCode().equals(shopOrderItem.getActivityType())){
                ShopActivity shopActivity = shopActivityService.getByAcProductId(shopOrderItem.getActivityProductId());
                status = ShopActivityStatusEnums.IN_PROGRESS.getCode().equals(shopActivity.getStatus());
                activityProductId = shopOrderItem.getActivityProductId();
                activityProductSkuId = shopActivitySkuService.getByAcProductId(activityProductId,null,shopOrderItem.getProductSkuId()).getId();

            }else if(ActivityType.SECKILL.getCode().equals(shopOrderItem.getActivityType())){
                ShopSecondkillActivityTime shopSecondkillActivityTime = shopSecondkillActivityTimeService.getByAcProductId(shopOrderItem.getSeckillProductId());
                status = SecondkillActivityTimeStatusEnums.IN_PROGRESS.getCode().equals(shopSecondkillActivityTime.getStatus());
                activityProductId = shopOrderItem.getSeckillProductId();
                activityProductSkuId = shopSeckillActivityTimeSkuService.getByAcProductId(activityProductId,null,shopOrderItem.getProductSkuId()).getId();
            }
            if(!status){
                throw new ApiException(ApiErrorCode.CODE_02.getCode(),shopOrderItem.getProductName() + "商品已下架");
            }
            shopProductDetail = shopProductDetailService.getByProductId(shopOrderItem.getProductId(),shopOrderItem.getWarehouseType());
            if(!ProductPublishStatus.ON_SALE.getCode().equals(shopProductDetail.getStatus())){
                throw new ApiException(ApiErrorCode.CODE_02.getCode(),shopOrderItem.getProductName() + "商品已下架");
            }
            if(!DeleteStatus.N.getCode().equals(shopProductDetail.getDeleteStatus())){
                throw new ApiException(ApiErrorCode.CODE_02.getCode(),shopOrderItem.getProductName() + "商品已下架");
            }
            shopCartItem = shopCartItemService.getOneByMemberId(shopOrderItem.getProductId(),
                    activityProductSkuId,
                    shopOrderItem.getWarehouseType(),
                    shopMemberModel.getId(),
                    shopOrderItem.getActivityType(),
                    activityProductId);
            if (shopCartItem != null) {
                shopCartItem.setQuantity(shopOrderItem.getProductQuantity());
                cartItemIds.add(shopCartItem.getId());
                continue;
            }
            shopCartItem = shopCartItemService.getShopCartItemBuyNow(activityProductSkuId,
                    shopOrderItem.getProductId(),
                    shopOrderItem.getWarehouseType(),
                    shopMemberModel.getId(),
                    shopOrderItem.getProductQuantity(),
                    shopOrderItem.getActivityType(),
                    activityProductId,
                    shopMemberModel.getFranchiseeType());
            shopCartItemService.save(shopCartItem);
            cartItemIds.add(shopCartItem.getId());
        }
        responseBody.setCartItemIds(cartItemIds);
    }

}
