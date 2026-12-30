package com.ruoyi.shop.api.controller;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.constant.Constants;
import com.ruoyi.common.constant.SystemConfigConstant;
import com.ruoyi.common.core.cache.SystemCacheManager;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.core.domain.model.ShopMemberModel;
import com.ruoyi.common.core.domain.model.ShopTakeDeliveryOperatorModel;
import com.ruoyi.common.enums.MessageTypeEnum;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.erp.common.enums.ErpStockOutStatusEnum;
import com.ruoyi.erp.common.enums.InventoryOutStatusEnum;
import com.ruoyi.erp.common.enums.TakeDeliveryStatusEnums;
import com.ruoyi.model.domain.*;
import com.ruoyi.erp.service.*;
import com.ruoyi.model.api.v1.Head;
import com.ruoyi.model.api.v1.request.ApiRequest;
import com.ruoyi.model.api.v1.response.ApiResponse;
import com.ruoyi.model.domain.*;
import com.ruoyi.model.exception.ApiException;
import com.ruoyi.shop.api.utils.AESUtils;
import com.ruoyi.shop.api.utils.Util;
import com.ruoyi.shop.common.enums.*;
import com.ruoyi.shop.domain.*;
import com.ruoyi.shop.handler.TakeDeliveryHandler;
import com.ruoyi.shop.model.SkuSpdataModel;
import com.ruoyi.shop.model.api.request.body.takeDelivery.*;
import com.ruoyi.shop.model.api.response.body.takeDelivery.*;
import com.ruoyi.shop.model.order.PlaceOrderModel;
import com.ruoyi.shop.model.order.ProductModel;
import com.ruoyi.shop.service.*;
import com.ruoyi.shop.tools.NotifyMessageTools;
import com.ruoyi.shop.tools.TakeDeliveryTools;
import com.ruoyi.shop.utils.CommonUtils;
import com.ruoyi.system.service.ISysConfigService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import java.text.ParseException;
import java.util.*;

@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Api("提货相关接口")
@RestController
@RequestMapping("/takeDelivery")
public class TakeDeliveryController extends BaseController {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());
    private final IShopOrderService shopOrderService;
    private final IShopOrderItemService shopOrderItemService;
    private final IShopTakeDeliveryPosService shopTakeDeliveryPosService;
    private final IShopTakeDeliveryOperatorService shopTakeDeliveryOperatorService;
    //    private final IShopTakeDeliveryPosOperatorService shopTakeDeliveryPosOperatorService;
    private final IShopTakeDeliveryRecordService shopTakeDeliveryRecordService;
    private final IShopTakeDeliveryItemService shopTakeDeliveryItemService;
    private final IShopMemberService shopMemberService;
    private final SystemCacheManager systemCacheManager;
    private final IErpTakeAreaService erpTakeAreaService;
    private final IErpTakeAreaChildService erpTakeAreaChildService;
    private final ISysConfigService sysConfigService;
    private final IShopCartItemService shopCartItemService;
//    private final IShopProductService shopProductService;
//    private final IErpInventoryService erpInventoryService;
//    private final IShopTakeDeliveryAreaPosService shopTakeDeliveryAreaPosService;
//    private final CheckOutHandler checkOutHandler;
    private final IShopOrderReturnApplyService shopOrderReturnApplyService;
    private final IShopPortionReturnProductService shopPortionReturnProductService;
    private final TakeDeliveryTools takeDeliveryTools;
    private final TakeDeliveryHandler takeDeliveryHandler;
    //    private final IErpStockOutService erpStockOutService;
    private final IShopIntegrationChangeHistoryService shopIntegrationChangeHistoryService;
    private final NotifyMessageTools messageTools;
    @Qualifier("ErpTakeSelfStockOutImpl")
    private final IErpStockOutService erpStockOutService;

    /**
     * 更改提货地址
     */
    @ApiOperation(value = "更改提货地址", notes = "更改提货地址", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/checkTakeArea", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<CheckTakeAreaResponseBody> checkTakeArea(@RequestBody ApiRequest<CheckTakeAreaRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<CheckTakeAreaResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------TakeDeliveryController checkTakeArea Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));
            CheckTakeAreaResponseBody responseBody = new CheckTakeAreaResponseBody();
            // 1. 检查参数合法性
            this.checkParams(apiRequest);

            // 2. 根據 type language 獲取內容
            LoginUser loginUser = this.tokenService.getLoginUser(request);
            if (loginUser == null || loginUser.getShopMemberModel() == null) {
                apiResponse.setHead(Head.buildTokenFailResponseHead(apiRequest.getHead().getRequestId()));
                apiResponse.setBody(responseBody);
                return apiResponse;
            }
            ShopMemberModel shopMemberModel = loginUser.getShopMemberModel();

            //4.将提货地区存进缓存
            PlaceOrderModel placeOrderModel = systemCacheManager.getCacheObject(String.valueOf(shopMemberModel.getId()));
            if (placeOrderModel == null) {
                placeOrderModel = new PlaceOrderModel();
            }
            ErpTakeArea takeArea = erpTakeAreaService.getOne(new LambdaQueryWrapper<ErpTakeArea>().eq(ErpTakeArea::getName, apiRequest.getBody().getArea()));
            placeOrderModel.setTakeArea(apiRequest.getBody().getArea());
            placeOrderModel.setMapPath(takeArea.getMapPath());
            updatePlaceOrderModel(placeOrderModel);
            systemCacheManager.setCacheObject(String.valueOf(shopMemberModel.getId()), placeOrderModel);
            responseBody.setPlaceOrderModel(placeOrderModel);
            //4.设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);

        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new CheckTakeAreaResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new CheckTakeAreaResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------TakeDeliveryController checkTakeArea End---------------");
        }
        return apiResponse;
    }

    /**
     * 获取订单提货记录
     */
    @ApiOperation(value = "获取订单提货记录", notes = "根据订单id获取提货单记录", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/getTakeRecord", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<GetTakeRecordListResponseBody> getTakeRecord(@RequestBody ApiRequest<GetTakeRecordListRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<GetTakeRecordListResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------TakeDeliveryController getTakeRecord Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));
            GetTakeRecordListResponseBody responseBody = new GetTakeRecordListResponseBody();
            // 1. 检查参数合法性
            this.checkParams(apiRequest);

            // 2. 根據 type language 獲取內容
            LoginUser loginUser = this.tokenService.getLoginUser(request);
            if (loginUser == null) {
                apiResponse.setHead(Head.buildTokenFailResponseHead(apiRequest.getHead().getRequestId()));
                apiResponse.setBody(responseBody);
                return apiResponse;
            }
//            ShopMemberModel shopMemberModel = loginUser.getShopMemberModel();
            ShopOrder order = shopOrderService.getById(apiRequest.getBody().getOrderId());
            List<ErpTakeDeliveryRecord> erpTakeDeliveryRecordList = shopTakeDeliveryRecordService.list(new LambdaQueryWrapper<ErpTakeDeliveryRecord>()
                    .eq(ErpTakeDeliveryRecord::getOrderId, apiRequest.getBody().getOrderId())
                    .orderByDesc(ErpTakeDeliveryRecord::getCreateTime));
//            List<ShopOrderReturnApply> returnApplyList = shopOrderReturnApplyService.list(new LambdaQueryWrapper<ShopOrderReturnApply>()
//                    .eq(ShopOrderReturnApply::getOrderId, order.getId())
//                    .ne(ShopOrderReturnApply::getStatus, RefundStatusEnum.REVIEW_REJECT.getCode()));
//            Integer buyCount = shopOrderItemService.getBuyCount(apiRequest.getBody().getOrderId());
//            Integer takeCount = shopTakeDeliveryItemService.getTakeCount(apiRequest.getBody().getOrderId());
//            Integer refundCount = 0;
//            if (returnApplyList != null && returnApplyList.size() > 0) {
//                for (ShopOrderReturnApply returnApply : returnApplyList) {
//                    refundCount += shopPortionReturnProductService.getRefundCount(returnApply.getId());
//                }
//            }
            if (takeDeliveryHandler.isTakeAll(order)) {
                responseBody.setTakeAll(true);
            }
           /* if (buyCount.equals((takeCount == null ? 0 : takeCount) + refundCount)) {
                responseBody.setTakeAll(true);
            }*/

            if (order.getRefundType() != null && order.getRefundType().equals(RefundTypeEnum.RETURN_ALL.getCode())) {
                responseBody.setRefund(true);
            }
            buildResponse(erpTakeDeliveryRecordList, responseBody);
            //4.设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);

        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new GetTakeRecordListResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new GetTakeRecordListResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------TakeDeliveryController getTakeRecord End---------------");
        }
        return apiResponse;
    }

    /**
     * 提货申请
     */
    @ApiOperation(value = "提货申请", notes = "提货申请", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/takeDeliveryApply", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<TakeDeliveryApplyResponseBody> takeDeliveryApply(@RequestBody ApiRequest<TakeDeliveryApplyRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<TakeDeliveryApplyResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------TakeDeliveryController takeDeliveryApply Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            TakeDeliveryApplyResponseBody body = new TakeDeliveryApplyResponseBody();

            //1.校验数据合法性
            this.checkParams(apiRequest);

            // 2. 根據 type language 獲取內容
            LoginUser loginUser = this.tokenService.getLoginUser(request);
            if (loginUser == null || loginUser.getShopMemberModel() == null) {
                apiResponse.setHead(Head.buildTokenFailResponseHead(apiRequest.getHead().getRequestId()));
                apiResponse.setBody(body);
                return apiResponse;
            }

            ShopMemberModel memberModel = loginUser.getShopMemberModel();
            Long orderId = apiRequest.getBody().getOrderId();
            ShopOrder shopOrder = shopOrderService.getById(orderId);
            List<ShopOrderItem> shopOrderItems = shopOrderItemService.getOrderItemListByOrderId(orderId);
//            ShopOrderReturnApply shopOrderReturnApply = shopOrderReturnApplyService.getOne(new LambdaQueryWrapper<ShopOrderReturnApply>()
//                    .eq(ShopOrderReturnApply::getOrderId, shopOrder.getId())
//                    .eq(ShopOrderReturnApply::getStatus, RefundStatusEnum.REVIEW.getCode()));
//
//            if (shopOrderReturnApply != null) {
//                List<ShopPortionReturnProduct> returnProductList = shopPortionReturnProductService.list(new LambdaQueryWrapper<ShopPortionReturnProduct>()
//                        .eq(ShopPortionReturnProduct::getReturnApplyId, shopOrderReturnApply.getId()));
//                getNoRefundGoods(shopOrderItems, returnProductList);
//            }
            filterRefundItem(orderId, shopOrderItems);
//            List<ErpTakeDeliveryItem> deliveryItems = shopTakeDeliveryItemService.getList(orderId);
//            List<ErpTakeDeliveryItem> deliveryItemList = shopTakeDeliveryItemService.getStockOutList(orderId);
//            if (deliveryItemList.size() > 0) {
//                shopOrderItems = getOrderItemList(shopOrderItems, deliveryItemList);
//            }
//            List<OrderGoodsModel> goodsModelList;
//            if (deliveryItems.size() > 0) {
//                List<ShopOrderItem> newOrderItems = getOrderItemList(shopOrderItems, deliveryItems);
//                goodsModelList = getGoodsModelList(newOrderItems);
//            } else {
//                goodsModelList = getGoodsModelList(shopOrderItems);
//            }
            List<OrderGoodsModel> goodsModelList;
            goodsModelList = getGoodsModelList(shopOrderItems);

            ErpTakeArea takeArea = erpTakeAreaService.getOne(new LambdaQueryWrapper<ErpTakeArea>().eq(ErpTakeArea::getName, shopOrder.getTakeArea()));
            List<ErpTakeAreaChild> takeAreaChildList = erpTakeAreaChildService.list(new LambdaQueryWrapper<ErpTakeAreaChild>().eq(ErpTakeAreaChild::getFatherId, takeArea.getId()));
            buildRecordBody(shopOrder, body);
            ShopMember shopMember = shopMemberService.getById(memberModel.getId());
            body.setPickUpPhone(shopMember.getPhone());
            body.setPickUpAreaCode(shopMember.getAreaCode());
            body.setMap(takeArea.getMapPath());
            body.setGoodsModelList(goodsModelList);
            body.setTypeEnums(CertificateTypeEnum.getCertificateTypeEnumList());
            body.setAreaChildList(takeAreaChildList);
            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(body);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new TakeDeliveryApplyResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new TakeDeliveryApplyResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------TakeDeliveryController takeDeliveryApply End---------------");
        }
        return apiResponse;
    }

    private void filterRefundItem(long orderID, List<ShopOrderItem> shopOrderItems) {
        ShopOrderReturnApply shopOrderReturnApply = shopOrderReturnApplyService.getOne(new LambdaQueryWrapper<ShopOrderReturnApply>()
                .eq(ShopOrderReturnApply::getOrderId, orderID)
                .eq(ShopOrderReturnApply::getStatus, RefundStatusEnum.REVIEW.getCode()));

        if (shopOrderReturnApply != null) {
            List<ShopPortionReturnProduct> returnProductList = shopPortionReturnProductService.list(new LambdaQueryWrapper<ShopPortionReturnProduct>()
                    .eq(ShopPortionReturnProduct::getReturnApplyId, shopOrderReturnApply.getId()));
            getNoRefundGoods(shopOrderItems, returnProductList);
        }
    }

    /**
     * 修改提货申请
     */
    @ApiOperation(value = "修改提货申请", notes = "修改提货申请", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/updateDeliveryApply", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<UpdateDeliveryApplyResponseBody> updateDeliveryApply(@RequestBody ApiRequest<UpdateDeliveryApplyRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<UpdateDeliveryApplyResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------TakeDeliveryController updateDeliveryApply Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            UpdateDeliveryApplyResponseBody body = new UpdateDeliveryApplyResponseBody();

            //1.校验数据合法性
            this.checkParams(apiRequest);

            // 2. 根據 type language 獲取內容
            LoginUser loginUser = this.tokenService.getLoginUser(request);
            if (loginUser == null) {
                apiResponse.setHead(Head.buildTokenFailResponseHead(apiRequest.getHead().getRequestId()));
                apiResponse.setBody(body);
                return apiResponse;
            }

            ShopMemberModel memberModel = loginUser.getShopMemberModel();
            long pickUpId = apiRequest.getBody().getPickUpId();
            ErpTakeDeliveryRecord erpTakeDeliveryRecord = shopTakeDeliveryRecordService.getById(pickUpId);
            long orderId = erpTakeDeliveryRecord.getOrderId();
            ShopOrder shopOrder = shopOrderService.getById(orderId);
            if (!shopOrder.getMemberId().equals(memberModel.getId())) {
                apiResponse.setHead(Head.buildVerifyFailResponseHead(apiRequest.getHead().getRequestId(), "该会员与提货单不匹配"));
                apiResponse.setBody(body);
                return apiResponse;
            }
            List<ShopOrderItem> shopOrderItems = shopOrderItemService.getOrderItemListByOrderId(orderId);
            List<ErpTakeDeliveryItem> deliveryItems = shopTakeDeliveryItemService.getListByPickUpId(pickUpId);
//            List<ErpTakeDeliveryItem> deliveryItemList = shopTakeDeliveryItemService.list(new LambdaQueryWrapper<ErpTakeDeliveryItem>().eq(ErpTakeDeliveryItem::getPickUpId, apiRequest.getBody().getPickUpId()));
//            ShopOrderReturnApply shopOrderReturnApply = shopOrderReturnApplyService.getOne(new LambdaQueryWrapper<ShopOrderReturnApply>()
//                    .eq(ShopOrderReturnApply::getOrderId, shopOrder.getId())
//                    .ne(ShopOrderReturnApply::getStatus, RefundStatusEnum.REVIEW_REJECT.getCode()));
//
//            if (shopOrderReturnApply != null) {
////                List<ShopPortionReturnProduct> returnProductList = shopPortionReturnProductService.list(new LambdaQueryWrapper<ShopPortionReturnProduct>()
////                        .eq(ShopPortionReturnProduct::getReturnApplyId, shopOrderReturnApply.getId()));
//                List<ShopPortionReturnProduct> returnProductList = shopPortionReturnProductService.getPortionReturnProductListByApplyId(shopOrderReturnApply.getId());
//                getNoRefundGoods(shopOrderItems, returnProductList);
//            }
            filterRefundItem(orderId, shopOrderItems);

//            List<ShopOrderItem> oldOrderItems = getOrderItemList(shopOrderItems, deliveryItems);
//            List<ShopOrderItem> newOrderItems = getNewOrderItemList(oldOrderItems, deliveryItemList);

            List<OrderGoodsModel> goodsModelList = getUpdateGoodsModelList(shopOrderItems, deliveryItems);
            ErpTakeArea takeArea = erpTakeAreaService.getOne(new LambdaQueryWrapper<ErpTakeArea>().eq(ErpTakeArea::getName, shopOrder.getTakeArea()));
            List<ErpTakeAreaChild> takeAreaChildList = erpTakeAreaChildService.list(new LambdaQueryWrapper<ErpTakeAreaChild>().eq(ErpTakeAreaChild::getFatherId, takeArea.getId()));
            buildBody(shopOrder, erpTakeDeliveryRecord, body);
            ShopMember shopMember = shopMemberService.getById(memberModel.getId());
            body.setMemberPhone(shopMember.getPhone());
            body.setMemberAreaCode(shopMember.getAreaCode());
            body.setGoodsModelList(goodsModelList);
            body.setAreaChildList(takeAreaChildList);
            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(body);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new UpdateDeliveryApplyResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new UpdateDeliveryApplyResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------TakeDeliveryController updateDeliveryApply End---------------");
        }
        return apiResponse;
    }

    /**
     * 保存提货记录
     */
    @ApiOperation(value = "保存提货记录", notes = "保存提货记录", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/saveRecord", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public synchronized ApiResponse<SaveTakeRecordResponseBody> saveRecord(@RequestBody ApiRequest<SaveTakeRecordRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<SaveTakeRecordResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------TakeDeliveryController saveRecord Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            SaveTakeRecordResponseBody body = new SaveTakeRecordResponseBody();

            //1.校验数据合法性
            this.checkParams(apiRequest);

            // 2. 根據 type language 獲取內容
            LoginUser loginUser = this.tokenService.getLoginUser(request);
            if (loginUser == null) {
                apiResponse.setHead(Head.buildTokenFailResponseHead(apiRequest.getHead().getRequestId()));
                apiResponse.setBody(body);
                return apiResponse;
            }
            ShopMemberModel shopMemberModel = loginUser.getShopMemberModel();
            long orderId = apiRequest.getBody().getOrderId();
            ShopOrder shopOrder = shopOrderService.getById(orderId);
            if (!shopOrder.getMemberId().equals(shopMemberModel.getId())) {
                apiResponse.setHead(Head.buildVerifyFailResponseHead(apiRequest.getHead().getRequestId(), "该会员与提货单不匹配"));
                apiResponse.setBody(body);
                return apiResponse;
            }
            //判断商品是否已存在待提货的提货单中
            SaveTakeRecordRequestBody requestBody = apiRequest.getBody();
//            List<ErpTakeDeliveryItem> deliveryItemList = shopTakeDeliveryItemService.getWaitList(requestBody.getOrderId());
//            for(ErpTakeDeliveryItem erpTakeDeliveryItem :deliveryItemList){
//                for(GoodsModel goodsModel : requestBody.getNewGoodsList()){
//                    if(goodsModel.getOrderItemId().equals(erpTakeDeliveryItem.getOrderItemId())){
//                        ShopOrderItem shopOrderItem = shopOrderItemService.getById(erpTakeDeliveryItem.getOrderItemId());
//                        if(goodsModel.getCount()>shopOrderItem.getProductQuantity() - erpTakeDeliveryItem.getTotalCount()){
//                            apiResponse.setHead(Head.buildVerifyFailResponseHead(apiRequest.getHead().getRequestId(),goodsModel.getName() + "商品已在提货中请勿重复提货"));
//                            apiResponse.setBody(body);
//                            return apiResponse;
//                        }
//                    }
//                }
//            }


            List<ShopOrderItem> shopOrderItems = shopOrderItemService.list(new LambdaQueryWrapper<ShopOrderItem>().eq(ShopOrderItem::getOrderId, orderId));
            List<GoodsModel> goodsModelList = requestBody.getNewGoodsList();
//            filterRefundItem(orderId, shopOrderItems);
            long takeableQty;
            for (GoodsModel goodsModel : goodsModelList) {
                ShopOrderItem shopOrderItem = TakeDeliveryTools.getShopOrderItem(shopOrderItems, goodsModel.getOrderItemId());
                if (shopOrderItem != null) {
                    takeableQty=  shopOrderItem.getProductQuantity() - shopOrderItem.getProductReturnQty() - shopOrderItem.getProductDeliveryQty();
                    if (goodsModel.getCount() >takeableQty) {
                        String strError=goodsModel.getName() + "本次提货数量:"+goodsModel.getCount()+" 超出可提货数量:"+takeableQty;
                        apiResponse.setHead(Head.buildVerifyFailResponseHead(apiRequest.getHead().getRequestId(), strError));
                        apiResponse.setBody(body);
                        return apiResponse;
                    }
                }
            }

            saveTakeRecord(requestBody, shopMemberModel, shopOrderItems);
            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(body);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new SaveTakeRecordResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new SaveTakeRecordResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------TakeDeliveryController saveRecord End---------------");
        }
        return apiResponse;
    }

    /**
     * 更新提货记录
     */
    @ApiOperation(value = "更新提货记录", notes = "更新提货记录", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/saveUpdateRecord", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<SaveTakeRecordResponseBody> saveUpdateRecord(@RequestBody ApiRequest<SaveTakeRecordRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<SaveTakeRecordResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------TakeDeliveryController saveUpdateRecord Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            SaveTakeRecordResponseBody body = new SaveTakeRecordResponseBody();

            //1.校验数据合法性
            this.checkParams(apiRequest);

            // 2. 根據 type language 獲取內容
            LoginUser loginUser = this.tokenService.getLoginUser(request);
            if (loginUser == null) {
                apiResponse.setHead(Head.buildTokenFailResponseHead(apiRequest.getHead().getRequestId()));
                apiResponse.setBody(body);
                return apiResponse;
            }
//            ShopMemberModel shopMemberModel = loginUser.getShopMemberModel();
//            long orderId = apiRequest.getBody().getOrderId();
//            long pickUpId = apiRequest.getBody().getId();
//            List<ShopOrderItem> shopOrderItems = shopOrderItemService.list(new LambdaQueryWrapper<ShopOrderItem>().eq(ShopOrderItem::getOrderId, orderId));
//            List<GoodsModel> goodsModelList = apiRequest.getBody().getNewGoodsList();
            ErpTakeDeliveryRecord deliveryRecord = shopTakeDeliveryRecordService.getById(apiRequest.getBody().getId());
//            List<ErpTakeDeliveryItem> deliveryItems = shopTakeDeliveryItemService.getPickList(orderId, pickUpId);
//            ErpTakeDeliveryItem erpTakeDeliveryItem;
//            long oldTakeQty;
//            long takeableQty;
//            for (GoodsModel goodsModel : goodsModelList) {
//                oldTakeQty=0;
//                if (goodsModel.getId()!=null){
//                    erpTakeDeliveryItem=getTakeDeliveryItem(deliveryItems,goodsModel.getId());
//                    if (erpTakeDeliveryItem!=null){
//                        oldTakeQty=erpTakeDeliveryItem.getTakeCount();
//                    }
//                }
//                if (goodsModel.getCount() ==oldTakeQty) {
//                    continue;
//                }
//                ShopOrderItem shopOrderItem = TakeDeliveryTools.getShopOrderItem(shopOrderItems, goodsModel.getOrderItemId());
//                if (shopOrderItem != null) {
//                    takeableQty=  shopOrderItem.getProductQuantity() - shopOrderItem.getProductReturnQty() - shopOrderItem.getProductDeliveryQty()+oldTakeQty;
//                    if (goodsModel.getCount() >takeableQty) {
//                        String strError=goodsModel.getName() + "本次提货数量:"+goodsModel.getCount()+" 超出可提货数量:"+takeableQty;
//                        apiResponse.setHead(Head.buildVerifyFailResponseHead(apiRequest.getHead().getRequestId(), strError));
//                        apiResponse.setBody(body);
//                        return apiResponse;
//                    }
//                }
//            }

            updateTakeRecord(apiRequest.getBody(), deliveryRecord);
            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(body);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new SaveTakeRecordResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new SaveTakeRecordResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------TakeDeliveryController saveUpdateRecord End---------------");
        }
        return apiResponse;
    }
//    private  ErpTakeDeliveryItem getTakeDeliveryItem(List<ErpTakeDeliveryItem> deliveryItems,long id){
//        ErpTakeDeliveryItem result=null;
//        for (ErpTakeDeliveryItem deliveryItem : deliveryItems) {
//            if (deliveryItem.getId()==id){
//                result=deliveryItem;
//                break;
//            }
//        }
//        return result;
//    }
    /**
     * 刷新二维码生成时间
     */
    @ApiOperation(value = "刷新二维码生成时间", notes = "刷新二维码生成时间", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/checkTimeOut", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<CheckTimeOutResponseBody> checkTimeOut(@RequestBody ApiRequest<CheckTimeOutRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<CheckTimeOutResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------TakeDeliveryController saveUpdateRecord Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            CheckTimeOutResponseBody body = new CheckTimeOutResponseBody();

            //1.校验数据合法性
            this.checkParams(apiRequest);

            // 2. 根據 type language 獲取內容
            LoginUser loginUser = this.tokenService.getLoginUser(request);
            if (loginUser == null) {
                apiResponse.setHead(Head.buildTokenFailResponseHead(apiRequest.getHead().getRequestId()));
                apiResponse.setBody(body);
                return apiResponse;
            }
            ErpTakeDeliveryRecord deliveryRecord = shopTakeDeliveryRecordService.getById(apiRequest.getBody().getId());
            int hour = Integer.parseInt(sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.SELF_QRCODE_MAX_TIME));
            if (deliveryRecord.getQrcodeTime().compareTo(DateUtils.addHours(new Date(), -hour)) < 0) {
                deliveryRecord.setQrcodeTime(new Date());
                shopTakeDeliveryRecordService.updateById(deliveryRecord);
                Date timeOut = DateUtils.addHours(deliveryRecord.getQrcodeTime(), hour);
                body.setTimeOut(DateFormatUtils.format(timeOut, "yyyy-MM-dd HH:mm:ss"));
            }
            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(body);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new CheckTimeOutResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new CheckTimeOutResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------TakeDeliveryController saveUpdateRecord End---------------");
        }
        return apiResponse;
    }

    /**
     * 刷新二维码
     */
    @ApiOperation(value = "刷新二维码", notes = "刷新二维码", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/changeQrcode", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<ChangeQrcodeResponseBody> changeQrcode(@RequestBody ApiRequest<ChangeQrcodeRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<ChangeQrcodeResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------TakeDeliveryController saveUpdateRecord Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            ChangeQrcodeResponseBody body = new ChangeQrcodeResponseBody();

            //1.校验数据合法性
            this.checkParams(apiRequest);

            // 2. 根據 type language 獲取內容
            LoginUser loginUser = this.tokenService.getLoginUser(request);
            if (loginUser == null) {
                apiResponse.setHead(Head.buildTokenFailResponseHead(apiRequest.getHead().getRequestId()));
                apiResponse.setBody(body);
                return apiResponse;
            }
            ErpTakeDeliveryRecord deliveryRecord = shopTakeDeliveryRecordService.getById(apiRequest.getBody().getId());
            deliveryRecord.setPickUpSn(UUID.randomUUID().toString().replaceAll("-", ""));
            deliveryRecord.setQrcodeTime(new Date());
            shopTakeDeliveryRecordService.updateById(deliveryRecord);
            int hour = Integer.parseInt(sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.SELF_QRCODE_MAX_TIME));
            Date timeOut = DateUtils.addHours(deliveryRecord.getQrcodeTime(), hour);
            body.setQrCode(deliveryRecord.getPickUpSn());
            body.setTimeOut(DateFormatUtils.format(timeOut, "yyyy-MM-dd HH:mm:ss"));
            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(body);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new ChangeQrcodeResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new ChangeQrcodeResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------TakeDeliveryController saveUpdateRecord End---------------");
        }
        return apiResponse;
    }

    /**
     * 取消多张提货单
     */
    @ApiOperation(value = "取消多张提货单", notes = "取消多张提货单", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/changeStatus", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<ChangeStatusResponseBody> changeStatus(@RequestBody ApiRequest<ChangeStatusRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<ChangeStatusResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------TakeDeliveryController changeStatus Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            ChangeStatusResponseBody body = new ChangeStatusResponseBody();

            //1.校验数据合法性
            this.checkParams(apiRequest);

            // 2. 根據 type language 獲取內容
            LoginUser loginUser = this.tokenService.getLoginUser(request);
            if (loginUser == null) {
                apiResponse.setHead(Head.buildTokenFailResponseHead(apiRequest.getHead().getRequestId()));
                apiResponse.setBody(body);
                return apiResponse;
            }

            Long orderId = apiRequest.getBody().getOrderId();
            if (orderId != null) {
                this.takeDeliveryTools.updateTakeDeliveryRecordCancelStatus(orderId);
            }

            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(body);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new ChangeStatusResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new ChangeStatusResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------TakeDeliveryController changeStatus End---------------");
        }
        return apiResponse;
    }

    /**
     * 取消提货单
     */
    @ApiOperation(value = "取消提货单", notes = "取消提货单", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/changeStatusById", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<ChangeStatusResponseBody> changeStatusById(@RequestBody ApiRequest<ChangeStatusRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<ChangeStatusResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------TakeDeliveryController changeStatusById Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            ChangeStatusResponseBody body = new ChangeStatusResponseBody();

            //1.校验数据合法性
            this.checkParams(apiRequest);

            // 2. 根據 type language 獲取內容
            LoginUser loginUser = this.tokenService.getLoginUser(request);
            if (loginUser == null) {
                apiResponse.setHead(Head.buildTokenFailResponseHead(apiRequest.getHead().getRequestId()));
                apiResponse.setBody(body);
                return apiResponse;
            }

            ErpTakeDeliveryRecord takeDeliveryRecord = shopTakeDeliveryRecordService.getById(apiRequest.getBody().getId());
            takeDeliveryTools.cancelTakeDelivery(takeDeliveryRecord);
            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(body);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new ChangeStatusResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new ChangeStatusResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------TakeDeliveryController changeStatusById End---------------");
        }
        return apiResponse;
    }

    /**
     * 修改提货区域
     */
    @ApiOperation(value = "修改提货区域", notes = "修改提货区域", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/changeDetailArea", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<ChangeDetailAreaResponseBody> changeDetailArea(@RequestBody ApiRequest<ChangeDetailAreaRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<ChangeDetailAreaResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------TakeDeliveryController changeDetailArea Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            ChangeDetailAreaResponseBody body = new ChangeDetailAreaResponseBody();

            //1.校验数据合法性
            this.checkParams(apiRequest);

            // 2. 根據 type language 獲取內容
            LoginUser loginUser = this.tokenService.getLoginUser(request);
            if (loginUser == null) {
                apiResponse.setHead(Head.buildTokenFailResponseHead(apiRequest.getHead().getRequestId()));
                apiResponse.setBody(body);
                return apiResponse;
            }
            ErpTakeAreaChild areaChild = erpTakeAreaChildService.getById(apiRequest.getBody().getId());
            body.setDetailArea(areaChild.getDetailArea());
            body.setMapPath(areaChild.getMapPath());
            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(body);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new ChangeDetailAreaResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new ChangeDetailAreaResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------TakeDeliveryController changeDetailArea End---------------");
        }
        return apiResponse;
    }

    /**
     * 提货
     */
    @ApiOperation(value = "提货", notes = "提货", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/pickUp", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public synchronized ApiResponse<PickupGoodsResponseBody> pickUp(@RequestBody ApiRequest<PickUpGoodsRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<PickupGoodsResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------TakeDeliveryController pickUp Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));
            PickupGoodsResponseBody responseBody = new PickupGoodsResponseBody();
            // 1. 检查参数合法性
            this.checkParams(apiRequest);

            // 2. 根據 type language 獲取內容
            LoginUser loginUser = this.tokenService.getLoginUser(request);
            if (loginUser == null) {
                apiResponse.setHead(Head.buildTokenFailResponseHead(apiRequest.getHead().getRequestId()));
                apiResponse.setBody(responseBody);
                return apiResponse;
            }
            ShopTakeDeliveryOperatorModel operatorModel = loginUser.getOperatorModel();

            ErpTakeDeliveryRecord takeDeliveryRecord = shopTakeDeliveryRecordService.getOne(new LambdaQueryWrapper<ErpTakeDeliveryRecord>()
                    .eq(ErpTakeDeliveryRecord::getPickUpSn, apiRequest.getBody().getPickUpSn()));

            if (takeDeliveryRecord == null) {
                apiResponse.setHead(Head.buildVerifyFailResponseHead(apiRequest.getHead().getRequestId(), "二维码已失效或不存在对应提货单，请刷新二维码重试"));
                apiResponse.setBody(responseBody);
                return apiResponse;
            }
            int hour = Integer.parseInt(sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.SELF_QRCODE_MAX_TIME));
            if (takeDeliveryRecord.getQrcodeTime().compareTo(DateUtils.addHours(new Date(), -hour)) < 0) {
                apiResponse.setHead(Head.buildVerifyFailResponseHead(apiRequest.getHead().getRequestId(), "该二维码已失效"));
                apiResponse.setBody(responseBody);
                return apiResponse;
            }
            if (takeDeliveryRecord.getStockOutStatus() == null) {
                apiResponse.setHead(Head.buildVerifyFailResponseHead(apiRequest.getHead().getRequestId(), "提货单状态不正确，请与系统管理员联系！"));
                apiResponse.setBody(responseBody);
                return apiResponse;
            }

            if (takeDeliveryRecord.getStockOutStatus().equals(InventoryOutStatusEnum.NOT_OUT_OF_STOCK.getCode())) {
                apiResponse.setHead(Head.buildVerifyFailResponseHead(apiRequest.getHead().getRequestId(), "该提货单未出仓,不能提货"));
                apiResponse.setBody(responseBody);
                return apiResponse;
            }
            if (takeDeliveryRecord.getStockOutStatus().equals(InventoryOutStatusEnum.OUTING_OF_STOCK.getCode())) {
                apiResponse.setHead(Head.buildVerifyFailResponseHead(apiRequest.getHead().getRequestId(), "该提货单正在出仓中,不能提货"));
                apiResponse.setBody(responseBody);
                return apiResponse;
            }

            if (takeDeliveryRecord.getStatus().equals(TakeDeliveryStatusEnums.WRITTEN_OFF.getCode())) {
                apiResponse.setHead(Head.buildVerifyFailResponseHead(apiRequest.getHead().getRequestId(), "该提货单已提货"));
                apiResponse.setBody(responseBody);
                return apiResponse;
            }

            if (takeDeliveryRecord.getStatus().equals(TakeDeliveryStatusEnums.CANCELLED.getCode())) {
                apiResponse.setHead(Head.buildVerifyFailResponseHead(apiRequest.getHead().getRequestId(), "该提货单已取消"));
                apiResponse.setBody(responseBody);
                return apiResponse;
            }

            //记录提货操作信息和修改提货单状态
            updateTakeDeliveryRecord(operatorModel, takeDeliveryRecord);

            //6.设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);

        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new PickupGoodsResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new PickupGoodsResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------TakeDeliveryController pickUp End---------------");
        }
        return apiResponse;
    }

    /**
     * 获取提货记录
     */
    @ApiOperation(value = "获取提货记录", notes = "获取提货记录", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/getPickUpRecord", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<GetPickUpRecordListResponseBody> getPickUpRecord(@RequestBody ApiRequest<GetPickUpRecordListRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<GetPickUpRecordListResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------TakeDeliveryController getPickUpRecord Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));
            GetPickUpRecordListResponseBody responseBody = new GetPickUpRecordListResponseBody();
            // 1. 检查参数合法性
            this.checkParams(apiRequest);

            // 2. 根據 type language 獲取內容
            LoginUser loginUser = this.tokenService.getLoginUser(request);
            if (loginUser == null) {
                apiResponse.setHead(Head.buildTokenFailResponseHead(apiRequest.getHead().getRequestId()));
                apiResponse.setBody(responseBody);
                return apiResponse;
            }

            Integer pageSize = apiRequest.getBody().getPageSize();
            Integer currentPage = apiRequest.getBody().getCurrentPage();
            String starTime = apiRequest.getBody().getStarTime();
            String endTime = apiRequest.getBody().getEndTime();
            List<ErpTakeDeliveryRecord> takeDeliveryRecordList = shopTakeDeliveryRecordService.getList(
                    pageSize, currentPage, starTime, endTime, loginUser.getOperatorModel().getSalespointId());
            List<PickUpRecordModel> pickUpRecordModelList = getRecordModels(takeDeliveryRecordList);
            int totalCount = shopTakeDeliveryRecordService.getTotalCount(starTime, endTime, loginUser.getOperatorModel().getSalespointId());
            responseBody.setPickUpRecordModelList(pickUpRecordModelList);
            responseBody.setTotalCount(totalCount);

            //6.设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);

        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new GetPickUpRecordListResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new GetPickUpRecordListResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------TakeDeliveryController getPickUpRecord End---------------");
        }
        return apiResponse;
    }


    /**
     * 获取提货详情
     */
    @ApiOperation(value = "获取提货详情", notes = "根据提货编号获取提货详情", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/getPickUpRecordDetail", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<GetPickUpRecordDetailResponseBody> getPickUpRecordDetail(@RequestBody ApiRequest<GetPickUpRecordDetailRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<GetPickUpRecordDetailResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------TakeDeliveryController getPickUpRecordDetail Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));
            GetPickUpRecordDetailResponseBody responseBody = new GetPickUpRecordDetailResponseBody();
            // 1. 检查参数合法性
            this.checkParams(apiRequest);

            // 2. 根據 type language 獲取內容
            LoginUser loginUser = this.tokenService.getLoginUser(request);
            if (loginUser == null) {

                apiResponse.setHead(Head.buildTokenFailResponseHead(apiRequest.getHead().getRequestId()));
                apiResponse.setBody(responseBody);
                return apiResponse;
            }
            ShopTakeDeliveryOperatorModel operatorModel = loginUser.getOperatorModel();

            ErpTakeDeliveryRecord takeDeliveryRecord = shopTakeDeliveryRecordService.getOne(new LambdaQueryWrapper<ErpTakeDeliveryRecord>()
                    .eq(ErpTakeDeliveryRecord::getPickUpSn, apiRequest.getBody().getPickUpSn()));

            if (takeDeliveryRecord == null) {
                apiResponse.setHead(Head.buildVerifyFailResponseHead(apiRequest.getHead().getRequestId(), "该提货单不存在"));
                apiResponse.setBody(responseBody);
                return apiResponse;
            }
            ErpTakeAreaChild areaChild = erpTakeAreaChildService.getOne(new LambdaQueryWrapper<ErpTakeAreaChild>()
                    .eq(ErpTakeAreaChild::getName, takeDeliveryRecord.getPickUpPoint()));
            ShopTakeDeliveryPos takeDeliveryPos = shopTakeDeliveryPosService.getById(operatorModel.getPosId());
            if (takeDeliveryPos != null && areaChild != null) {
                if (takeDeliveryPos.getTakePointId() != null) {
                    if (!areaChild.getId().equals(takeDeliveryPos.getTakePointId())) {
                        apiResponse.setHead(Head.buildVerifyFailResponseHead(apiRequest.getHead().getRequestId(), "该POS机不属于该网点"));
                        apiResponse.setBody(responseBody);
                        return apiResponse;
                    }
                }
            }
            /*ShopTakeDeliveryAreaPos takeDeliveryAreaPos = shopTakeDeliveryAreaPosService.getOne(new LambdaQueryWrapper<ShopTakeDeliveryAreaPos>()
                    .eq(ShopTakeDeliveryAreaPos::getTakePointId, areaChild.getId())
                    .eq(ShopTakeDeliveryAreaPos::getPosId, operatorModel.getPosId()));
            if (takeDeliveryAreaPos == null) {
                apiResponse.setHead(Head.buildVerifyFailResponseHead(apiRequest.getHead().getRequestId(), "该POS机不属于该网点"));
                apiResponse.setBody(responseBody);
                return apiResponse;
            }*/

            int hour = Integer.parseInt(sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.SELF_QRCODE_MAX_TIME));
            if (takeDeliveryRecord.getQrcodeTime().compareTo(DateUtils.addHours(new Date(), -hour)) < 0) {
                apiResponse.setHead(Head.buildVerifyFailResponseHead(apiRequest.getHead().getRequestId(), "该二维码已失效"));
                apiResponse.setBody(responseBody);
                return apiResponse;
            }

            if (takeDeliveryRecord.getStockOutStatus() != null && takeDeliveryRecord.getStockOutStatus().equals(InventoryOutStatusEnum.NOT_OUT_OF_STOCK.getCode())) {
                apiResponse.setHead(Head.buildVerifyFailResponseHead(apiRequest.getHead().getRequestId(), "该商品未出仓,不能提货"));
                apiResponse.setBody(responseBody);
                return apiResponse;
            }

            if (takeDeliveryRecord.getStatus().equals(TakeDeliveryStatusEnums.WRITTEN_OFF.getCode())) {
                apiResponse.setHead(Head.buildVerifyFailResponseHead(apiRequest.getHead().getRequestId(), "该提货单已提货"));
                apiResponse.setBody(responseBody);
                return apiResponse;
            }

            if (takeDeliveryRecord.getStatus().equals(TakeDeliveryStatusEnums.CANCELLED.getCode())) {
                apiResponse.setHead(Head.buildVerifyFailResponseHead(apiRequest.getHead().getRequestId(), "该提货单已取消"));
                apiResponse.setBody(responseBody);
                return apiResponse;
            }

            List<ErpStockOut> listStockOut = erpStockOutService.getListByDeliveryOutBillNumber(String.valueOf(takeDeliveryRecord.getId()), ErpStockOutStatusEnum.APPROVED.getCode());
            if (listStockOut != null && !listStockOut.isEmpty()) {
                apiResponse.setHead(Head.buildVerifyFailResponseHead(apiRequest.getHead().getRequestId(), "该提货单商品未出完仓，不能提货"));
                apiResponse.setBody(responseBody);
                return apiResponse;
            }


            if (!InventoryOutStatusEnum.OUT_OF_STOCK.getCode().equals(takeDeliveryRecord.getStockOutStatus())) {
                apiResponse.setHead(Head.buildVerifyFailResponseHead(apiRequest.getHead().getRequestId(), "该提货单商品未出完仓，不能提货"));
                apiResponse.setBody(responseBody);
                return apiResponse;
            }


            List<ErpTakeDeliveryItem> takeDeliveryItems = shopTakeDeliveryItemService.list(new LambdaQueryWrapper<ErpTakeDeliveryItem>()
                    .eq(ErpTakeDeliveryItem::getPickUpId, takeDeliveryRecord.getId()));

//            for (ErpTakeDeliveryItem deliveryItem : takeDeliveryItems) {
//                if (deliveryItem.getTakeCount() > deliveryItem.getOutQty()) {
//                    apiResponse.setHead(Head.buildVerifyFailResponseHead(apiRequest.getHead().getRequestId(), "商品：" + deliveryItem.getProductName() + "还未出仓，不能提货"));
//                    apiResponse.setBody(responseBody);
//                    return apiResponse;
//                }
//            }


            //装配responseBody 数据
            String ipAdressUrl = CommonUtils.ipAdressUrl(request);
            getResponseBody(takeDeliveryRecord, takeDeliveryItems, responseBody, ipAdressUrl);
            //6.设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);

        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new GetPickUpRecordDetailResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new GetPickUpRecordDetailResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------TakeDeliveryController getPickUpRecordDetail End---------------");
        }
        return apiResponse;
    }

    /**
     * 获取提货详情
     */
    @ApiOperation(value = "获取提货详情", notes = "根据id获取提货详情", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/getPickUpRecordDetailById", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<GetPickUpRecordDetailResponseBody> getPickUpRecordDetailById(@RequestBody ApiRequest<GetPickUpRecordDetailRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<GetPickUpRecordDetailResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------TakeDeliveryController getPickUpRecordDetailById Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));
            GetPickUpRecordDetailResponseBody responseBody = new GetPickUpRecordDetailResponseBody();
            // 1. 检查参数合法性
            this.checkParams(apiRequest);

            // 2. 根據 type language 獲取內容
            LoginUser loginUser = this.tokenService.getLoginUser(request);
            if (loginUser == null) {
                apiResponse.setHead(Head.buildTokenFailResponseHead(apiRequest.getHead().getRequestId()));
                apiResponse.setBody(responseBody);
                return apiResponse;
            }
//            ShopTakeDeliveryOperatorModel operatorModel = loginUser.getOperatorModel();
            ErpTakeDeliveryRecord takeDeliveryRecord = shopTakeDeliveryRecordService.getById(apiRequest.getBody().getId());

            if (takeDeliveryRecord == null) {
                apiResponse.setHead(Head.buildVerifyFailResponseHead(apiRequest.getHead().getRequestId(), "该提货单不存在"));
                apiResponse.setBody(responseBody);
                return apiResponse;
            }

            List<ErpTakeDeliveryItem> takeDeliveryItems = shopTakeDeliveryItemService.list(new LambdaQueryWrapper<ErpTakeDeliveryItem>()
                    .eq(ErpTakeDeliveryItem::getPickUpId, takeDeliveryRecord.getId()));
            //装配responseBody 数据
            String ipAdressUrl = CommonUtils.ipAdressUrl(request);
            getResponseBody(takeDeliveryRecord, takeDeliveryItems, responseBody, ipAdressUrl);
            //6.设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);

        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new GetPickUpRecordDetailResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new GetPickUpRecordDetailResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------TakeDeliveryController getPickUpRecordDetailById End---------------");
        }
        return apiResponse;
    }

    /**
     * 修改密码
     */
    @ApiOperation(value = "修改密码", notes = "通過此接口修改密码", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/changePassword", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<ChangePasswordResponseBody> changePassword(@RequestBody ApiRequest<ChangePasswordRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<ChangePasswordResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------TakeDeliveryController changePassword Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            ChangePasswordResponseBody body = new ChangePasswordResponseBody();

            //1.校验数据合法性
            this.checkParams(apiRequest);
            //2.验证是否已经登陆
            LoginUser loginUser = this.tokenService.getLoginUser(request);
            if (loginUser == null || loginUser.getShopMemberModel() == null) {
                apiResponse.setHead(Head.buildTokenFailResponseHead(apiRequest.getHead().getRequestId()));
                apiResponse.setBody(body);
                return apiResponse;
            }
            ShopTakeDeliveryOperatorModel operatorModel = loginUser.getOperatorModel();

            ShopTakeDeliveryOperator operator = shopTakeDeliveryOperatorService.getById(operatorModel.getId());

            if (!apiRequest.getBody().getOldPassword().equals(operator.getPassword())) {
                apiResponse.setHead(Head.buildVerifyFailResponseHead(apiRequest.getHead().getRequestId(), "旧密码错误，请重新输入"));
                apiResponse.setBody(body);
                return apiResponse;
            }

            operator.setPassword(apiRequest.getBody().getNewPassword());
            shopTakeDeliveryOperatorService.updateById(operator);

            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(body);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new ChangePasswordResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new ChangePasswordResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------TakeDeliveryController changePassword End---------------");
        }
        return apiResponse;
    }

    /**
     * 版本检查
     */
    @ApiOperation(value = "版本检查", notes = "版本检查", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/checkVersion", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<CheckVersionResponseBody> checkVersion(@RequestBody ApiRequest<CheckVersionRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<CheckVersionResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------TakeDeliveryController checkVersion Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            CheckVersionResponseBody body = new CheckVersionResponseBody();

            //1.校验数据合法性
            this.checkParams(apiRequest);
//            String version = sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.APP_VERSION);
//            if (!version.equals(apiRequest.getBody().getVersion())) {
//                body.setUpdateType(UpdateTypeEnum.UPDATE_TYPE_MUST_UPDATE.getCode());
//                body.setPath(path);
//            } else {
//                body.setUpdateType(UpdateTypeEnum.UPDATE_TYPE_NOT_UPDATE.getCode());
//            }
            String maxVersion = sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.APP_MAX_VERSION);
            String minVersion = sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.APP_MIN_VERSION);
            String paramVersion = apiRequest.getBody().getVersion();
            String path = sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.APP_DOWNLOAD_PATH);


            if (Util.compareVersion(paramVersion, minVersion) == -1) {
                body.setUpdateType(UpdateTypeEnum.UPDATE_TYPE_MUST_UPDATE.getCode());
                body.setPath(path);
            }
            if (Util.compareVersion(paramVersion, maxVersion) == 1) {
                body.setUpdateType(UpdateTypeEnum.UPDATE_TYPE_NOT_UPDATE.getCode());
            }
            if (Util.compareVersion(paramVersion, minVersion) >= 0 && Util.compareVersion(paramVersion, maxVersion) == -1) {
                body.setUpdateType(UpdateTypeEnum.UPDATE_TYPE_HAS_UPDATE.getCode());
                body.setPath(path);
            }

            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(body);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new CheckVersionResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new CheckVersionResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------TakeDeliveryController checkVersion End---------------");
        }
        return apiResponse;
    }

    /**
     * 检查提货密码是否正确
     */
    @ApiOperation(value = "检查提货密码是否正确", notes = "检查提货密码是否正确", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/checkPassword", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<CheckPasswordResponseBody> checkPassword(@RequestBody ApiRequest<CheckPasswordRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<CheckPasswordResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------TakeDeliveryController checkPassword Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            CheckPasswordResponseBody responseBody = new CheckPasswordResponseBody();

            //1.校验数据合法性
            this.checkParams(apiRequest);
            //2.验证是否已经登陆
            LoginUser loginUser = this.tokenService.getLoginUser(request);
            if (loginUser == null || loginUser.getShopMemberModel() == null) {
                apiResponse.setHead(Head.buildTokenFailResponseHead(apiRequest.getHead().getRequestId()));
                apiResponse.setBody(responseBody);
                return apiResponse;
            }
            ShopMemberModel shopMemberModel = loginUser.getShopMemberModel();
            ShopMember shopMember = shopMemberService.getById(shopMemberModel.getId());
            String password = apiRequest.getBody().getPassword();
            if (StringUtils.isEmpty(password)) {
                apiResponse.setHead(Head.buildVerifyFailResponseHead(apiRequest.getHead().getRequestId(), "提货密码不能为空"));
                apiResponse.setBody(responseBody);
                return apiResponse;
            }
            if (!SecurityUtils.matchesPassword(password, shopMember.getTakeDeliveryPassword())) {
                apiResponse.setHead(Head.buildVerifyFailResponseHead(apiRequest.getHead().getRequestId(), "提货密码不正确"));
                apiResponse.setBody(responseBody);
                return apiResponse;
            }

            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new CheckPasswordResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new CheckPasswordResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------TakeDeliveryController checkPassword End---------------");
        }
        return apiResponse;
    }


    /**
     * 组装商品model
     *
     * @param shopOrderItems 订单商品
     * @return goodsModelList
     */
    private List<OrderGoodsModel> getGoodsModelList(List<ShopOrderItem> shopOrderItems) {
        List<OrderGoodsModel> goodsModelList = new ArrayList<>();
        int takeableQty;
        for (ShopOrderItem shopOrderItem : shopOrderItems) {
            takeableQty = (int) (shopOrderItem.getProductQuantity() - shopOrderItem.getProductDeliveryQty() - shopOrderItem.getProductReturnQty()-shopOrderItem.getSubCount());
            if (takeableQty > 0) {
                OrderGoodsModel goodsModel = new OrderGoodsModel();
                goodsModel.setId(shopOrderItem.getProductId());
                goodsModel.setProductSkuId(shopOrderItem.getProductSkuId());
                if (StringUtils.isNotEmpty(shopOrderItem.getProductAttr())) {
                    goodsModel.setName(shopOrderItem.getProductName() + "\t" + spDataName(shopOrderItem.getProductAttr()));
                    goodsModel.setProductAttr(spDataName(shopOrderItem.getProductAttr()));
                } else {
                    goodsModel.setName(shopOrderItem.getProductName());
                    goodsModel.setProductAttr(shopOrderItem.getProductAttr());
                }
                goodsModel.setPic(shopOrderItem.getProductPic());
                goodsModel.setPrice(shopOrderItem.getProductPrice());
                goodsModel.setCount(takeableQty);
                goodsModel.setCheckCount(takeableQty);
                goodsModel.setOrderItemId(shopOrderItem.getId());
//            goodsModel.setCheck(false);
                goodsModelList.add(goodsModel);
            }

        }
        return goodsModelList;
    }

    /**
     * 装配提货记录modelList
     *
     * @param takeDeliveryRecordList 提货记录list
     * @return pickUpRecordModelList
     */
    private List<PickUpRecordModel> getRecordModels(List<ErpTakeDeliveryRecord> takeDeliveryRecordList) {
        List<PickUpRecordModel> pickUpRecordModelList = new ArrayList<>();
        for (ErpTakeDeliveryRecord takeDeliveryRecord : takeDeliveryRecordList) {
            PickUpRecordModel recordModel = new PickUpRecordModel();
            recordModel.setId(takeDeliveryRecord.getId());
            recordModel.setOrderId(takeDeliveryRecord.getOrderId());
            recordModel.setOrderSn(takeDeliveryRecord.getOrderSn());
            recordModel.setPickUpTime(DateFormatUtils.format(takeDeliveryRecord.getUpdateTime(), "yyyy-MM-dd HH:mm:ss"));
            recordModel.setCount(takeDeliveryRecord.getTotalCount());
            recordModel.setAmount(takeDeliveryRecord.getTotalAmount());
            recordModel.setTakeType(takeDeliveryRecord.getStatus());
            recordModel.setPickUpSn(takeDeliveryRecord.getPickUpSn());
            pickUpRecordModelList.add(recordModel);
        }
        return pickUpRecordModelList;
    }

    /**
     * 装配responseBody 数据
     *
     * @param takeDeliveryRecord 提货记录
     * @param takeDeliveryItems  提货商品
     * @param responseBody       body
     */
    private void getResponseBody(ErpTakeDeliveryRecord takeDeliveryRecord, List<ErpTakeDeliveryItem> takeDeliveryItems, GetPickUpRecordDetailResponseBody responseBody, String ipAdressUrl) {
        ShopTakeDeliveryOperator operator = shopTakeDeliveryOperatorService.getById(takeDeliveryRecord.getOperatorId());
        ShopOrder order = shopOrderService.getById(takeDeliveryRecord.getOrderId());
        ShopMember member = shopMemberService.getById(takeDeliveryRecord.getMemberId());
        String key = sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.POS_ENCRYPT_KEY);
        String userName = "";
        if (StringUtils.isNotEmpty(member.getRealName())) {
            userName = AESUtils.aesEncryptStr(member.getRealName(), key);
        }
        String phone = AESUtils.aesEncryptStr(member.getPhone(), key);
        String pickUpPhone = AESUtils.aesEncryptStr("+" + takeDeliveryRecord.getPickUpAreaCode() + takeDeliveryRecord.getPickUpPhone(), key);
        ErpTakeAreaChild areaChild = erpTakeAreaChildService.getOne(new LambdaQueryWrapper<ErpTakeAreaChild>()
                .eq(ErpTakeAreaChild::getName, takeDeliveryRecord.getPickUpPoint()));
        List<GoodsModel> modelList = new ArrayList<>();
        responseBody.setId(takeDeliveryRecord.getId());
        responseBody.setOrderSn(order.getOrderSn());
        responseBody.setOrderTime(DateFormatUtils.format(order.getCreateTime(), "yyyy-MM-dd HH:mm:ss"));
        if (takeDeliveryRecord.getUpdateTime() != null) {
            responseBody.setPickUpTime(DateFormatUtils.format(takeDeliveryRecord.getUpdateTime(), "yyyy-MM-dd HH:mm:ss"));
        }
        responseBody.setApplyTime(DateFormatUtils.format(takeDeliveryRecord.getCreateTime(), "yyyy-MM-dd HH:mm:ss"));
        responseBody.setMemberId(member.getId());
        responseBody.setNickname(userName);
        responseBody.setPhone(phone);
        responseBody.setPickUpPhone(pickUpPhone);
        responseBody.setStatus(takeDeliveryRecord.getStatus());
        if (operator != null) {
            responseBody.setOperator(operator.getOperatorSn());
        }
        responseBody.setIdType(takeDeliveryRecord.getIdType());
        String idNumber = AESUtils.aesEncryptStr(takeDeliveryRecord.getIdNumber(), key);
        String idName = AESUtils.aesEncryptStr(takeDeliveryRecord.getIdName(), key);
        responseBody.setIdName(idName);
        responseBody.setIdNumber(idNumber);
        responseBody.setPickUpSn(takeDeliveryRecord.getPickUpSn());
        responseBody.setPickUpPoint(takeDeliveryRecord.getPickUpPoint());
        responseBody.setPickUpPointId(areaChild.getId());
        for (ErpTakeDeliveryItem takeDeliveryItem : takeDeliveryItems) {
            GoodsModel model = new GoodsModel();
            if (StringUtils.isNotEmpty(takeDeliveryItem.getProductAttr())) {
                model.setName(takeDeliveryItem.getProductName().substring(0, takeDeliveryItem.getProductName().length() - takeDeliveryItem.getProductAttr().length()));
            } else {
                model.setName(takeDeliveryItem.getProductName());
            }
            model.setProductAttr(takeDeliveryItem.getProductAttr());
            model.setCount(takeDeliveryItem.getTakeCount());
            model.setCheckCount(takeDeliveryItem.getCount());
            model.setPrice(takeDeliveryItem.getProductAmount());
            model.setPic(takeDeliveryItem.getProductPic().replaceAll(Constants.RESOURCE_PREFIX, ipAdressUrl + Constants.POS_RESOURCE_PREFIX));
            model.setPrice(takeDeliveryItem.getProductAmount());
            modelList.add(model);
        }
        responseBody.setGoodsModelList(modelList);
        if (member.getIsManualInput() != null) {
            responseBody.setManualInput(member.getIsManualInput() != 0);
        }
    }

    /**
     * 组装提货信息并保存
     */
    private void saveTakeRecord(SaveTakeRecordRequestBody body, ShopMemberModel memberModel, List<ShopOrderItem> shopOrderItemList) throws ParseException {
        ShopOrder order = shopOrderService.getById(body.getOrderId());
        ErpTakeDeliveryRecord record = new ErpTakeDeliveryRecord();
//        String projectName = sysConfigService.getConfigValueByConfigKey("file.server.project.name");
        record.setOrderId(order.getId());
        record.setOrderSn(order.getOrderSn());
        record.setPickUpSn(UUID.randomUUID().toString().replaceAll("-", ""));
        record.setMemberId(memberModel.getId());
        record.setIdType(body.getIdType());
        record.setIdName(body.getIdName());
        record.setIdNumber(body.getIdNumber());
        record.setCreateTime(new Date());
        record.setQrcodeTime(new Date());
        record.setStatus(TakeDeliveryStatusEnums.TO_WRITTEN_OFF.getCode());
        record.setTotalAmount(order.getTotalAmount());
        record.setTotalCount(body.getTotalNum());
        record.setPickUpPhone(body.getPickUpPhone());
        record.setPickUpAreaCode(body.getPickUpAreaCode());
        record.setPickUpPoint(body.getPickUpPoint());
        record.setTakeType(body.getTakeType());
        record.setWarehouseId(order.getWarehouseId());
        record.setExpectDeliveryTime(org.apache.commons.lang3.time.DateUtils.parseDate(body.getDate(), "yyyy-MM-dd HH:mm"));
        record.setStockOutStatus(InventoryOutStatusEnum.NOT_OUT_OF_STOCK.getCode());
        shopTakeDeliveryRecordService.save(record);
        List<ErpTakeDeliveryItem> takeDetailList = new ArrayList<>();
        List<ShopOrderItem> shopOrderItemUpdateList = new ArrayList<>();

        for (GoodsModel goodsModel : body.getNewGoodsList()) {
            ErpTakeDeliveryItem item = new ErpTakeDeliveryItem();
            item.setOrderId(order.getId());
            item.setPickUpId(record.getId());
            item.setProductId(goodsModel.getId());
            item.setProductName(goodsModel.getName());
            //商品规格id
            item.setProductSkuId(goodsModel.getProductSkuId());
            item.setProductAttr(goodsModel.getProductAttr());
            item.setProductPic(goodsModel.getPic());
            item.setProductAmount(goodsModel.getPrice());
            item.setCount(goodsModel.getCheckCount());
            item.setTakeCount(goodsModel.getCount());
            item.setOrderItemId(goodsModel.getOrderItemId());
            item.setStatus(TakeDeliveryStatusEnums.TO_WRITTEN_OFF.getCode());
            item.setStockOutStatus(InventoryOutStatusEnum.NOT_OUT_OF_STOCK.getCode());
            item.setOutQty(goodsModel.getOutQty());
            takeDetailList.add(item);

            ShopOrderItem shopOrderItem = TakeDeliveryTools.getShopOrderItem(shopOrderItemList, item.getOrderItemId());
            if (shopOrderItem != null) {
                shopOrderItem.setProductDeliveryQty(shopOrderItem.getProductDeliveryQty() + item.getTakeCount());
                shopOrderItemUpdateList.add(shopOrderItem);
            }
            //更新订单中商品的出货数量
        }
        //将订单改成已发货状态
//        order.setStatus(OrderStatusEnum.SHIPPED.getCode());
//        shopOrderService.updateById(order);
        shopTakeDeliveryItemService.saveBatch(takeDetailList);
        shopOrderItemService.updateBatchById(shopOrderItemUpdateList);
    }

    /**
     * 组装订单提货记录信息
     *
     * @param erpTakeDeliveryRecordList 提货单
     * @param responseBody              相应体
     */
    private void buildResponse(List<ErpTakeDeliveryRecord> erpTakeDeliveryRecordList, GetTakeRecordListResponseBody responseBody) {
        List<TakeRecordModel> takeRecordModelList = new ArrayList<>();
        int hour = Integer.parseInt(sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.SELF_QRCODE_MAX_TIME));
        for (ErpTakeDeliveryRecord record : erpTakeDeliveryRecordList) {
            TakeRecordModel takeRecordModel = new TakeRecordModel();
            ErpTakeAreaChild areaChild = erpTakeAreaChildService.getOne(new LambdaQueryWrapper<ErpTakeAreaChild>().eq(ErpTakeAreaChild::getName, record.getPickUpPoint()));
            takeRecordModel.setArea(record.getPickUpPoint() + (areaChild == null ? "" : areaChild.getDetailArea()));
            takeRecordModel.setId(record.getId());
            takeRecordModel.setCreateTime(DateFormatUtils.format(record.getCreateTime(), "yyyy-MM-dd HH:mm:ss"));
            takeRecordModel.setPickName(record.getIdName());
            takeRecordModel.setIdNumber(record.getIdNumber());
            takeRecordModel.setPickUpSn(record.getPickUpSn());
            takeRecordModel.setPhone(areaChild == null ? "" : areaChild.getPhone());
            if (record.getUpdateTime() != null) {
                takeRecordModel.setPickTime(DateFormatUtils.format(record.getUpdateTime(), "yyyy-MM-dd HH:mm:ss"));
            }
            takeRecordModel.setStatus(Objects.requireNonNull(TakeDeliveryStatusEnums.convert(record.getStatus())).getName());
            Date timeOut = DateUtils.addHours(record.getQrcodeTime(), hour);
            takeRecordModel.setTimeOut(DateFormatUtils.format(timeOut, "yyyy-MM-dd HH:mm:ss"));
            buildGoodsModel(record.getId(), takeRecordModel);
            takeRecordModelList.add(takeRecordModel);
        }
        responseBody.setTakeRecordModels(takeRecordModelList);
    }

    /**
     * 组装对应提货单商品
     *
     * @param id              提货单id
     * @param takeRecordModel 提货model
     */
    private void buildGoodsModel(Long id, TakeRecordModel takeRecordModel) {
        List<GoodsModel> goodsModelList = new ArrayList<>();
        List<ErpTakeDeliveryItem> deliveryItems = shopTakeDeliveryItemService.list(new LambdaQueryWrapper<ErpTakeDeliveryItem>()
                .eq(ErpTakeDeliveryItem::getPickUpId, id));
        for (ErpTakeDeliveryItem deliveryItem : deliveryItems) {
            GoodsModel goodsModel = new GoodsModel();
            goodsModel.setPic(deliveryItem.getProductPic());
            goodsModel.setName(deliveryItem.getProductName());
            goodsModel.setCount(deliveryItem.getTakeCount());
            goodsModelList.add(goodsModel);
        }
        takeRecordModel.setGoodsModelList(goodsModelList);
    }

    /**
     * 剔除已退款商品
     *
     * @param shopOrderItems
     * @param returnProductList
     */
    private void getNoRefundGoods(List<ShopOrderItem> shopOrderItems, List<ShopPortionReturnProduct> returnProductList) {
//        List<ShopOrderItem> orderItemList = new ArrayList<>();
//        Map<Long, ShopPortionReturnProduct> map = new HashMap<>();
//        if (returnProductList.size() > 0) {
//            for (ShopPortionReturnProduct returnProduct : returnProductList) {
//                map.put(returnProduct.getShopItemId(), returnProduct);
//            }
//        }
//
//        for (ShopOrderItem orderItem : shopOrderItems) {
//            ShopPortionReturnProduct returnProduct = map.get(orderItem.getId());
//            if (returnProduct == null) {
//                orderItemList.add(orderItem);
//            } else {
//                int count = orderItem.getProductQuantity().intValue() - returnProduct.getProductCount().intValue();
//                if (count > 0) {
//                    orderItem.setProductQuantity((long) count);
//                    orderItemList.add(orderItem);
//                }
//            }
//        }
//
//        return orderItemList;
        ShopOrderItem orderItem;
        long shopItemId;
        int refundQty;
        for (ShopPortionReturnProduct shopPortionReturnProduct : returnProductList) {
            shopItemId = shopPortionReturnProduct.getShopItemId();
            orderItem = TakeDeliveryTools.getShopOrderItem(shopOrderItems, shopItemId);
            if (orderItem != null) {
//                refundQty = orderItem.getProductQuantity().intValue() - shopPortionReturnProduct.getProductCount().intValue();
//                if (refundQty > 0) {
//                    orderItem.setProductQuantity((long) refundQty);
//                }else{
//                    shopOrderItems.remove(orderItem);
//                }
                refundQty = orderItem.getSubCount() + shopPortionReturnProduct.getProductCount().intValue();
                orderItem.setSubCount(refundQty);
            } else {
                throw new RuntimeException("系统错误！");
            }
        }
    }

//    /**
//     * 筛选提货商品
//     *
//     * @param shopOrderItems 订单商品列表
//     * @param deliveryItems  提货单商品列表
//     * @return List<ShopOrderItem> 订单明细
//     */
//    private List<ShopOrderItem> getOrderItemList(List<ShopOrderItem> shopOrderItems, List<ErpTakeDeliveryItem> deliveryItems) {
//        List<ShopOrderItem> orderItemList = new ArrayList<>();
//        Map<Long, ErpTakeDeliveryItem> map = new HashMap<>();
//        if (deliveryItems.size() > 0) {
//            for (ErpTakeDeliveryItem deliveryItem : deliveryItems) {
//                map.put(deliveryItem.getOrderItemId(), deliveryItem);
//            }
//        }
//        for (ShopOrderItem orderItem : shopOrderItems) {
//            ErpTakeDeliveryItem deliveryItem = map.get(orderItem.getId());
//            if (deliveryItem == null) {
//                orderItemList.add(orderItem);
//            } else {
//                int count = orderItem.getProductQuantity().intValue() - deliveryItem.getTotalCount();
//                if (count > 0) {
//                    orderItem.setProductQuantity((long) count);
//                    orderItemList.add(orderItem);
//                }
//            }
//        }
//
//        return orderItemList;
//    }

//    /**
//     * 获取修改的提货单商品
//     *
//     * @param oldOrderItems    未提货商品
//     * @param deliveryItemList 需要修改的提货商品
//     * @return ShopOrderItems
//     */
//    private List<ShopOrderItem> getNewOrderItemList(List<ShopOrderItem> oldOrderItems, List<ErpTakeDeliveryItem> deliveryItemList) {
//        List<ShopOrderItem> orderItems = new ArrayList<>();
//        Map<Long, ErpTakeDeliveryItem> map = new HashMap<>();
//        if (deliveryItemList.size() > 0) {
//            for (ErpTakeDeliveryItem deliveryItem : deliveryItemList) {
//                map.put(deliveryItem.getOrderItemId(), deliveryItem);
//            }
//        }
//        for (ShopOrderItem orderItem : oldOrderItems) {
//            ErpTakeDeliveryItem deliveryItem = map.get(orderItem.getId());
//            if (deliveryItem == null) {
//                orderItems.add(orderItem);
//            } else {
//                orderItem.setSelect(true);
//                orderItem.setSubCount(deliveryItem.getTakeCount());
//                orderItems.add(orderItem);
//            }
//        }
//        return oldOrderItems;
//    }

    /**
     * 构建响应体
     *
     * @param shopOrder             订单
     * @param erpTakeDeliveryRecord 提货单
     * @param body                  响应体
     */
    private void buildBody(ShopOrder shopOrder, ErpTakeDeliveryRecord erpTakeDeliveryRecord, UpdateDeliveryApplyResponseBody body) {
        ErpTakeAreaChild areaChild = erpTakeAreaChildService.getOne(new LambdaQueryWrapper<ErpTakeAreaChild>().eq(ErpTakeAreaChild::getName, erpTakeDeliveryRecord.getPickUpPoint()));
        body.setArea(shopOrder.getTakeArea());
        body.setName(erpTakeDeliveryRecord.getIdName());
        body.setPhone(erpTakeDeliveryRecord.getPickUpPhone());
        body.setAreaCode(erpTakeDeliveryRecord.getPickUpAreaCode());
        body.setType(erpTakeDeliveryRecord.getIdType());
        body.setNumber(erpTakeDeliveryRecord.getIdNumber());
        body.setPoint(erpTakeDeliveryRecord.getPickUpPoint());
        body.setPointId(areaChild.getId());
        body.setMap(areaChild.getMapPath());
        body.setDetailArea(areaChild.getDetailArea());
        body.setTypeName(CertificateTypeEnum.convert(erpTakeDeliveryRecord.getIdType()).getName());
        body.setTypeEnums(CertificateTypeEnum.getCertificateTypeEnumList());
        body.setTakeTypeText(TakeTypeEnum.convert(erpTakeDeliveryRecord.getTakeType()).getName());
        body.setTakeType(erpTakeDeliveryRecord.getTakeType());
        body.setDate(DateFormatUtils.format(erpTakeDeliveryRecord.getExpectDeliveryTime(), "yyyy-MM-dd HH:mm:ss"));
        ShopMember shopMember = shopMemberService.getById(shopOrder.getMemberId());
        if (StringUtils.isNotEmpty(shopMember.getCardNumber())) {
            body.setCertificateType(shopMember.getCardType());
            body.setTypeText(CertificateTypeEnum.convert(shopMember.getCardType()).getName());
            body.setCertificateName(shopMember.getRealName());
            body.setCertificateNumber(shopMember.getCardNumber());
        }
        if (erpTakeDeliveryRecord.getStockOutStatus().equals(InventoryOutStatusEnum.OUT_OF_STOCK.getCode())) {
            body.setStockOut(true);
        }
    }

    /**
     * 保存提货单更新
     *
     * @param body           请求体
     * @param deliveryRecord 提货单
     */
    private void updateTakeRecord(SaveTakeRecordRequestBody body, ErpTakeDeliveryRecord deliveryRecord) throws ParseException {
        deliveryRecord.setTotalCount(body.getTotalNum());
        deliveryRecord.setIdName(body.getIdName());
        deliveryRecord.setPickUpPhone(body.getPickUpPhone());
        deliveryRecord.setPickUpAreaCode(body.getPickUpAreaCode());
        deliveryRecord.setIdType(body.getIdType());
        deliveryRecord.setIdNumber(body.getIdNumber());
        deliveryRecord.setTakeType(body.getTakeType());
        deliveryRecord.setPickUpPoint(body.getPickUpPoint());
        deliveryRecord.setExpectDeliveryTime(org.apache.commons.lang3.time.DateUtils.parseDate(body.getDate(), "yyyy-MM-dd HH:mm"));
        shopTakeDeliveryRecordService.updateById(deliveryRecord);
//        shopTakeDeliveryItemService.remove(new LambdaQueryWrapper<ErpTakeDeliveryItem>().eq(ErpTakeDeliveryItem::getPickUpId, deliveryRecord.getId()));
//        for (GoodsModel goodsModel : body.getNewGoodsList()) {
//            ErpTakeDeliveryItem item = new ErpTakeDeliveryItem();
//            item.setOrderId(deliveryRecord.getOrderId());
//            item.setPickUpId(deliveryRecord.getId());
//            item.setProductId(goodsModel.getId());
//            item.setProductName(goodsModel.getName());
//            item.setProductSkuId(goodsModel.getProductSkuId());
//            item.setProductAttr(goodsModel.getProductAttr());
//            item.setProductPic(goodsModel.getPic());
//            item.setProductAmount(goodsModel.getPrice());
//            item.setCount(goodsModel.getCheckCount());
//            item.setTakeCount(goodsModel.getCount());
//            item.setOrderItemId(goodsModel.getOrderItemId());
//            item.setStatus(TakeDeliveryStatusEnums.TO_WRITTEN_OFF.getCode());
//            item.setOutQty(goodsModel.getOutQty());
//            shopTakeDeliveryItemService.save(item);
//        }
    }

    private List<OrderGoodsModel> getUpdateGoodsModelList(List<ShopOrderItem> newOrderItems, List<ErpTakeDeliveryItem> deliveryItems) {
        List<OrderGoodsModel> goodsModelList = new ArrayList<>();
        ErpTakeDeliveryItem erpTakeDeliveryItem;
        long currentTakeQty;
        long takeableQty;
        for (ShopOrderItem shopOrderItem : newOrderItems) {
            erpTakeDeliveryItem = getTakeDeliveryItemByShopItemId(deliveryItems, shopOrderItem.getId());
            if (erpTakeDeliveryItem == null) {
                currentTakeQty = 0;
            } else {
                currentTakeQty = erpTakeDeliveryItem.getTakeCount();
            }
            takeableQty = shopOrderItem.getProductQuantity() - shopOrderItem.getProductDeliveryQty() - shopOrderItem.getProductReturnQty()-shopOrderItem.getSubCount();
            if (currentTakeQty>0) {
                OrderGoodsModel goodsModel = new OrderGoodsModel();
                goodsModel.setId(shopOrderItem.getProductId());
                goodsModel.setProductSkuId(shopOrderItem.getProductSkuId());
                if (StringUtils.isNotEmpty(shopOrderItem.getProductAttr())) {
                    goodsModel.setName(shopOrderItem.getProductName() + "\t" + spDataName(shopOrderItem.getProductAttr()));
                    goodsModel.setProductAttr(spDataName(shopOrderItem.getProductAttr()));
                } else {
                    goodsModel.setName(shopOrderItem.getProductName());
                    goodsModel.setProductAttr("");
                }
                goodsModel.setPic(shopOrderItem.getProductPic());
                goodsModel.setPrice(shopOrderItem.getProductPrice());
                goodsModel.setCheckCount((int) (takeableQty + currentTakeQty));
                goodsModel.setCount((int) currentTakeQty);
//                if (currentTakeQty > 0) {
//                    goodsModel.setCount((int) currentTakeQty);
//                } else {
//                    goodsModel.setCount((int) takeableQty);
//                }
                goodsModel.setCheck(shopOrderItem.isSelect());
                goodsModel.setOrderItemId(shopOrderItem.getId());
                goodsModel.setTakeDeliveryItemId(erpTakeDeliveryItem.getId());
                goodsModel.setCheck(true);
                goodsModelList.add(goodsModel);

            }
        }
        return goodsModelList;
    }

    private ErpTakeDeliveryItem getTakeDeliveryItemByShopItemId(List<ErpTakeDeliveryItem> deliveryItems, long OrderItemId) {
        ErpTakeDeliveryItem result = null;
        for (ErpTakeDeliveryItem deliveryItem : deliveryItems) {
            if (deliveryItem.getOrderItemId() == OrderItemId) {
                result = deliveryItem;
                break;
            }
        }
        return result;
    }

    private void updatePlaceOrderModel(PlaceOrderModel placeOrderModel) {
        List<ProductModel> productModelList = placeOrderModel.getProductModelList();
        ShopCartItem shopCartItem;
        for (ProductModel productModel : productModelList) {
            if (SubmitTypeEnum.BUY_NOW.getCode().equals(placeOrderModel.getSubmitType())) {
                shopCartItem = placeOrderModel.getShopCartItem();
            } else {
                shopCartItem = shopCartItemService.getById(placeOrderModel.getShopCartItem());
            }
            productModel.setStock(shopCartItemService.getInventoryByArea(placeOrderModel.getTakeArea(), shopCartItem));
        }
    }

    //提货成功后更新提货单
    private void updateTakeDeliveryRecord(ShopTakeDeliveryOperatorModel operatorModel, ErpTakeDeliveryRecord takeDeliveryRecord) {
        takeDeliveryRecord.setPickUpSalesPointId(operatorModel.getSalespointId());
        takeDeliveryRecord.setOperatorId(operatorModel.getId());
        takeDeliveryRecord.setUpdateTime(new Date());
        takeDeliveryRecord.setPosId(operatorModel.getPosId());
        takeDeliveryRecord.setStatus(TakeDeliveryStatusEnums.WRITTEN_OFF.getCode());
        shopTakeDeliveryRecordService.updateById(takeDeliveryRecord);

        ShopOrder order = shopOrderService.getById(takeDeliveryRecord.getOrderId());

        List<ErpTakeDeliveryItem> takeDeliveryItemList = shopTakeDeliveryItemService.list(new LambdaQueryWrapper<ErpTakeDeliveryItem>()
                .eq(ErpTakeDeliveryItem::getPickUpId, takeDeliveryRecord.getId()));

        // 佣金解冻相关操作
        logger.info("佣金解冻相关操作~~~~~~~~~~~~~~开始");
        this.takeDeliveryHandler.unfreezeDistributorProfit(order);
        logger.info("佣金解冻相关操作~~~~~~~~~~~~~~结束");

        for (ErpTakeDeliveryItem takeDeliveryItem : takeDeliveryItemList) {
            logger.info("pick up takeDeliveryItem " + takeDeliveryItem);
            if(takeDeliveryItem.getTakeCount() - takeDeliveryItem.getOutQty() <=0){
                takeDeliveryItem.setStatus(TakeDeliveryStatusEnums.WRITTEN_OFF.getCode());
                shopTakeDeliveryItemService.updateById(takeDeliveryItem);
            }
        }

        boolean isFinish = takeDeliveryHandler.isTakeAll(order);
        if (isFinish) {
            order.setStatus(OrderStatusEnum.SUCCESS.getCode());
            order.setSignStatus(OrderSignStatusEnum.FINISH.getCode());
            Date now = new Date();
            order.setReceiveTime(now);
            order.setCompleteTime(now);
            order.setModifyTime(now);
            shopOrderService.updateById(order);
            // 添加积分
            shopIntegrationChangeHistoryService.shopRebate(order);

            //发送通知
            messageTools.sendOrderMessage(order, MessageTypeEnum.ORDER_PAYMENT.getCode());
        }
    }

    private void buildRecordBody(ShopOrder shopOrder, TakeDeliveryApplyResponseBody body) {
        body.setArea(shopOrder.getTakeArea());
        body.setTotalAmount(shopOrder.getTotalAmount());
        ShopMember shopMember = shopMemberService.getById(shopOrder.getMemberId());
        CertificateTypeEnum certificateTypeEnum = CertificateTypeEnum.convert(shopMember.getCardType());
        if (certificateTypeEnum != null) {
            body.setTypeText(certificateTypeEnum.getName());
        }
        body.setCertificateType(shopMember.getCardType());
        body.setCertificateName(shopMember.getRealName());
        body.setCertificateNumber(shopMember.getCardNumber());
        int hour = Integer.parseInt(sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.SELF_ORDER_TAKE));
        Date starTime = DateUtils.addHours(new Date(), hour);
        body.setStarTime(DateFormatUtils.format(starTime, "yyyy-MM-dd HH:mm"));
    }

    //格式化规格json
    public String spDataName(String attr) {
        StringBuilder spdata = new StringBuilder();
        List<SkuSpdataModel> skuSpdataModelList = JSONArray.parseArray(attr, SkuSpdataModel.class);
        for (SkuSpdataModel skuSpdataModel : skuSpdataModelList) {
            spdata.append(skuSpdataModel.getValue());
            spdata.append("\t");
        }
        return spdata.toString();
    }

}
