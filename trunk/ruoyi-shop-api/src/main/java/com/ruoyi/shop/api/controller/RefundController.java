package com.ruoyi.shop.api.controller;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.github.xiaoymin.knife4j.annotations.ApiSort;
import com.ruoyi.common.config.RuoYiConfig;
import com.ruoyi.common.constant.Constants;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.core.domain.model.ShopMemberModel;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.CommonStatus;
import com.ruoyi.common.enums.IsReturnFreightEnum;
import com.ruoyi.common.enums.OrderSettingEnums;
import com.ruoyi.common.utils.file.FileUploadUtils;
import com.ruoyi.erp.common.enums.DeliveryEnums;
import com.ruoyi.erp.common.enums.TakeDeliveryStatusEnums;
import com.ruoyi.model.domain.ErpTakeDeliveryRecord;
import com.ruoyi.model.domain.ErpWarehouse;
import com.ruoyi.erp.service.IErpWarehouseService;
import com.ruoyi.erp.service.IShopTakeDeliveryRecordService;
import com.ruoyi.kuaidi100.model.KuaidiResponse;
import com.ruoyi.model.api.v1.Head;
import com.ruoyi.model.api.v1.request.ApiRequest;
import com.ruoyi.model.api.v1.response.ApiResponse;
import com.ruoyi.model.exception.ApiException;
import com.ruoyi.shop.common.enums.*;
import com.ruoyi.shop.domain.*;
import com.ruoyi.shop.handler.KuaidiHandler;
import com.ruoyi.shop.model.SkuSpdataModel;
import com.ruoyi.shop.model.api.request.body.refund.*;
import com.ruoyi.shop.model.api.response.body.SavePicResponseBody;
import com.ruoyi.shop.model.api.response.body.order.GetOrderRefundListProductModel;
import com.ruoyi.shop.model.api.response.body.refund.*;
import com.ruoyi.shop.service.*;
import com.ruoyi.shop.tools.ELPayTools;
import com.ruoyi.shop.tools.SendEmailTools;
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
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Api("退款相关接口")
@ApiSort(6)
@RestController
@RequestMapping("/refund")
public class RefundController extends BaseController {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private final IShopOrderService shopOrderService;
    private final IShopOrderItemService shopOrderItemService;
//    private final IShopProductService shopProductService;
//    private final IShopRateService shopRateService;
    private final IShopOrderReturnApplyService shopOrderReturnApplyService;
    private final IShopPortionReturnProductService shopPortionReturnProductService;
    private final IShopOrderDeliveryService shopOrderDeliveryService;
    private final IShopPortionReturnProductService portionReturnProductService;
    @Qualifier("shopOrderRefundApplyService")
    private final IShopOrderReturnApplyService shopOrderRefundApplyService;
    private final IShopOrderDeliveryItemService shopOrderDeliveryItemService;
    private final IShopOrderReturnReasonService shopOrderReturnReasonService;
    private final ISysConfigService sysConfigService;
//    private final IErpAccountChangeHistoryService erpAccountChangeHistoryService;
//    private final IErpAreaService erpAreaService;
    private final IErpWarehouseService erpWarehouseService;
//    private final RefundInventoryHandler inventoryHandler;
//    private final IErpTakeAreaService erpTakeAreaService;
//    private final IErpWarehouseAreaIntermService erpWarehouseAreaIntermService;
//    private final RefundHandler refundHandler;
//    private final ISysUserService sysUserService;
    private final IShopTakeDeliveryRecordService shopTakeDeliveryRecordService;
    private final IShopExpressCompanyService shopExpressCompanyService;
    private final KuaidiHandler kuaidiHandler;
//    private final IShopTakeDeliveryItemService shopTakeDeliveryItemService;
    private final ELPayTools elPayTools;
    private final SendEmailTools sendEmailTools;

    /**
     * 获取退款信息总数
     *
     * @param apiRequest
     * @param request
     * @return
     */
    @ApiOperation(value = "获取退款信息总数", notes = "获取退款信息总数", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/getOrderRefundTotal", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<GetOrderRefundTotalResponseBody> getOrderRefundTotal(@RequestBody ApiRequest<GetOrderRefundTotalRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<GetOrderRefundTotalResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------RefundController getOrderRefundTotal Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            GetOrderRefundTotalResponseBody responseBody = new GetOrderRefundTotalResponseBody();

            // 1. 检查参数合法性
//            this.checkParams(apiRequest);

            // 2. 根據 type language 獲取內容
            Long memberId = this.getUserId(request);
            Integer total = this.shopOrderRefundApplyService.countOrderReturnApplyByMemberId(memberId);

            responseBody.setTotal(total);

            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new GetOrderRefundTotalResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new GetOrderRefundTotalResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------RefundController getOrderRefundTotal End---------------");
        }
        return apiResponse;
    }

    /**
     * 获取退款信息列表
     *
     * @param apiRequest
     * @param request
     * @return
     */
    @ApiOperation(value = "获取退款信息列表", notes = "获取退款信息列表", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/getOrderRefundList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<GetOrderRefundListResponseBody> getOrderRefundList(@RequestBody ApiRequest<GetOrderRefundListRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<GetOrderRefundListResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------RefundController getOrderRefundList Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            GetOrderRefundListResponseBody responseBody = new GetOrderRefundListResponseBody();

            // 1. 检查参数合法性
            this.checkParams(apiRequest);

            // 2. 根據 type language 獲取內容
            Long memberId = this.getUserId(request);
            Integer currentPage = apiRequest.getBody().getCurrentPage();
            Integer pageSize = apiRequest.getBody().getPageSize();
            Integer showRefundStatus = apiRequest.getBody().getShowRefundStatus();
            TableDataInfo tableDataInfo = this.shopOrderRefundApplyService.getOrderReturnApplyTableDataInfo(showRefundStatus, memberId, pageSize, currentPage);

            List<OrderRefundModel> responseModelList = new ArrayList<>();
            OrderRefundModel responseModel;
            for (ShopOrderReturnApply model : (List<ShopOrderReturnApply>) tableDataInfo.getRows()) {
                responseModel = new OrderRefundModel();
                responseModel.setId(model.getId());
                responseModel.setOrderId(model.getOrderId());
                responseModel.setStatus(model.getStatus());
                responseModel.setRefundDate(DateFormatUtils.format(model.getCreateTime(), "yyyy-MM-dd HH:mm:ss"));

                List<GetOrderRefundListProductModel> productResponseModelList = new ArrayList<>();
                GetOrderRefundListProductModel productResponseModel;
//                List<ShopOrderItem> productModelList = this.shopOrderItemService.getOrderItemListByOrderId(model.getOrderId());
                List<ShopPortionReturnProduct> returnProductList = this.portionReturnProductService.getPortionReturnProductListByApplyId(model.getId());
                for (ShopPortionReturnProduct returnProduct : returnProductList) {
                    productResponseModel = new GetOrderRefundListProductModel();
                    productResponseModel.setPic(returnProduct.getProductPic());
                    productResponseModel.setName(returnProduct.getProductName());
                    productResponseModel.setCount(returnProduct.getProductCount().toString());
                    productResponseModel.setPrice(returnProduct.getProductPrice());
                    if (StringUtils.isNotBlank(returnProduct.getProductAttr())) {
                        productResponseModel.setSpData(CommonUtils.getSpecName(returnProduct.getProductAttr()));
                    }
                    productResponseModel.setProductId(returnProduct.getProductId());
                    ShopOrderItem shopOrderItem = shopOrderItemService.getById(returnProduct.getShopItemId());
                    if (shopOrderItem != null) {
                        productResponseModel.setActivityType(shopOrderItem.getActivityType());
                        if (shopOrderItem.getActivityProductId() != null) {
                            productResponseModel.setActivityProductId(shopOrderItem.getActivityProductId());
                        }
                        if (shopOrderItem.getSeckillProductId() != null) {
                            productResponseModel.setSeckillProductId(shopOrderItem.getSeckillProductId());
                        }
                    }
                    productResponseModelList.add(productResponseModel);
                }

                BigDecimal returnAmount = model.getReturnAmount() == null ? BigDecimal.ZERO : model.getReturnAmount();
                ShopOrder order = this.shopOrderService.getByOrderSn(model.getOrderSn());
                if (order != null && order.getIsReturnFreight() != null && order.getIsReturnFreight() == IsReturnFreightEnum.TRUE.getCode().intValue()) {
                    if (order.getFreightAmount().signum() > 0) {
                        returnAmount = returnAmount.add(order.getFreightAmount());
                    }
                }
                responseModel.setReturnAmount(returnAmount.setScale(2, RoundingMode.HALF_UP));

                responseModel.setOrderProductList(productResponseModelList);
                if (order != null) {
                    responseModel.setWarehouseType(order.getWarehouseType());
                }
                responseModelList.add(responseModel);
            }

            responseBody.setTotal(tableDataInfo.getTotal());
            responseBody.setOrderRefundModelList(responseModelList);

            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new GetOrderRefundListResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new GetOrderRefundListResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------RefundController getOrderRefundList End---------------");
        }
        return apiResponse;
    }

    @ApiOperation(value = "获取商品列表信息的api", notes = "通過orderId获取对应商品列表的内容", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/getProductList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<GetOrderItemListResponseBody> getProductList(@RequestBody ApiRequest<GetOrderItemListRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<GetOrderItemListResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------RefundController getProductList Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            GetOrderItemListResponseBody responseBody = new GetOrderItemListResponseBody();

            // 1. 检查参数合法性
            this.checkParams(apiRequest);

            // 2. 根據 type language 獲取內容
            LoginUser loginUser = this.tokenService.getLoginUser(request);
            if (loginUser == null) {
                apiResponse.setHead(Head.buildTokenFailResponseHead(apiRequest.getHead().getRequestId()));
                apiResponse.setBody(responseBody);
                return apiResponse;
            }

            ShopOrder shopOrder = shopOrderService.getById(apiRequest.getBody().getOrderId());
            List<ShopOrderItem> shopOrderItems = shopOrderItemService.list(new LambdaQueryWrapper<ShopOrderItem>().eq(ShopOrderItem::getOrderId, shopOrder.getId()));
            if (shopOrder.getSourceType().equals(SourceTypeEnum.OFFLINE.getCode())|| Constants.SHOP_TYPE_OVERSEA.equals(shopType)) {
                shopOrderItems= getNewOrderItems(shopOrderItems);
            }
            if (!shopOrderItems.isEmpty()){
                Map<String, BigDecimal> map = getAmount(shopOrder.getId(), getReturnItemArr(shopOrder.getSourceType(),shopOrderItems));
                responseBody.setRefundPriceSum(map.get("refundPriceSum"));
                responseBody.setRefundAmount(map.get("refundAmount"));
                responseBody.setIntegration(map.get("integration"));
                responseBody.setIntegrationAmount(map.get("integrationAmount"));
                responseBody.setCouponDiscountAmount(map.get("refundDiscountAmount"));
                responseBody.setMemberDiscountAmount(map.get("refundMemberDiscountAmount"));
                responseBody.setChargeAmount(map.get("refundChargeAmount"));
            }else { // 无提货
                responseBody.setRefundPriceSum(shopOrder.getTotalAmount());
                responseBody.setRefundAmount(CommonUtils.calculateRefundAmount(shopOrder));
                responseBody.setIntegration(shopOrder.getIntegrationAmount());
                responseBody.setCouponDiscountAmount(shopOrder.getCouponAmount());
                responseBody.setMemberDiscountAmount(CommonUtils.amountNotNullHandle(shopOrder.getMemberDiscountAmount()));
                responseBody.setChargeAmount(CommonUtils.amountNotNullHandle(shopOrder.getChargeAmount()));
            }

            responseBody.setShopOrderReturnReasons(shopOrderReturnReasonService.list(new LambdaQueryWrapper<ShopOrderReturnReason>().eq(ShopOrderReturnReason::getStatus, CommonStatus.OK.getCode())));
            responseBody.setWarehouseType(shopOrder.getWarehouseType());
            responseBody.setProductDetailModelList(getProduct(shopOrder.getSourceType(),shopOrderItems));
            responseBody.setShippingAmount(CommonUtils.amountNotNullHandle(shopOrder.getFreightAmount()));
            responseBody.setPayType(shopOrder.getPayType());
            if (PayTypeEnum.EASYLINK.getCode().equals(shopOrder.getPayType()) && elPayTools.checkTime(shopOrder.getPaymentTime())) {
                responseBody.setUpopRefundType(1);
            }

            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new GetOrderItemListResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new GetOrderItemListResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------RefundController getProductList End---------------");
        }
        return apiResponse;
    }

    /**
     * 获取订单列表信息的api
     */
    @ApiOperation(value = "获取退款列表信息的api", notes = "通過传递pageSize和pageNum获取对应退款列表的内容", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/getRefundList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<GetRefundListResponseBody> getRefundList(@RequestBody ApiRequest<GetRefundListRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<GetRefundListResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------RefundController getRefundList Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            GetRefundListResponseBody responseBody = new GetRefundListResponseBody();
            // 1. 检查参数合法性
            this.checkParams(apiRequest);

            // 2. 根據 type language 獲取內容
            LoginUser loginUser = this.tokenService.getLoginUser(request);
            if (loginUser == null) {
                apiResponse.setHead(Head.buildTokenFailResponseHead(apiRequest.getHead().getRequestId()));
                apiResponse.setBody(responseBody);
                return apiResponse;
            }
            /*//3.从数据库中取出相应的数据
            ShopMemberModel shopMemberModel = loginUser.getShopMemberModel();
            List<ShopOrderDetail> shopOrderDetailList = shopOrderService.getListByUserAndStatus(shopMemberModel.getId(),apiRequest.getBody().getStatus(),apiRequest.getBody().getPageSize(),apiRequest.getBody().getCurrentPage());
            //4.将数据转化为返回的models
            List<GetOrderListModel> getOrderListModels = getOrderListModels(shopOrderDetailList);
            responseBody.setGetOrderListModels(getOrderListModels);*/
            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new GetRefundListResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new GetRefundListResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------RefundController getRefundList End---------------");
        }
        return apiResponse;
    }

    @ApiOperation(value = "获取退货金额", notes = "通過退货数量获取对应退货金额", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/getRefundAmount", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<GetRefundAmountResponseBody> getRefundAmount(@RequestBody ApiRequest<GetRefundAmountRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<GetRefundAmountResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------RefundController getRefundAmount Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            GetRefundAmountResponseBody responseBody = new GetRefundAmountResponseBody();

            // 1. 检查参数合法性
            this.checkParams(apiRequest);

            // 2. 根據 type language 獲取內容
            LoginUser loginUser = this.tokenService.getLoginUser(request);
            if (loginUser == null) {
                apiResponse.setHead(Head.buildTokenFailResponseHead(apiRequest.getHead().getRequestId()));
                apiResponse.setBody(responseBody);
                return apiResponse;
            }

            Map<String, BigDecimal> map = getAmount(apiRequest.getBody().getOrderId(), apiRequest.getBody().getReturnItemArr());

            responseBody.setRefundPriceSum(map.get("refundPriceSum"));
            responseBody.setRefundAmount(map.get("refundAmount"));
            responseBody.setIntegration(map.get("integration"));
            responseBody.setIntegrationAmount(map.get("integrationAmount"));
            responseBody.setRefundDiscountAmount(map.get("refundDiscountAmount"));
            responseBody.setRefundPercent(map.get("refundPercent"));
            responseBody.setMemberDiscountAmount(map.get("refundMemberDiscountAmount"));
            responseBody.setRefundChargeAmount(map.get("refundChargeAmount"));

            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new GetRefundAmountResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new GetRefundAmountResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------RefundController getRefundAmount End---------------");
        }
        return apiResponse;
    }

    @ApiOperation(value = "保存退货信息", notes = "保存退货信息", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/saveRefund", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public synchronized ApiResponse<SaveRefundResponseBody> saveRefund(@RequestBody ApiRequest<SaveRefundRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<SaveRefundResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------RefundController saveRefund Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            SaveRefundResponseBody responseBody = new SaveRefundResponseBody();
            // 1. 检查参数合法性
            this.checkParams(apiRequest);

            // 2. 根據 type language 獲取內容
            LoginUser loginUser = this.tokenService.getLoginUser(request);
            if (loginUser == null) {
                apiResponse.setHead(Head.buildTokenFailResponseHead(apiRequest.getHead().getRequestId()));
                apiResponse.setBody(responseBody);
                return apiResponse;
            }

            ShopOrder shopOrder = shopOrderService.getById(apiRequest.getBody().getOrderId());
            if (shopOrder.getStatus().equals(OrderStatusEnum.RECEIVED.getCode()) || shopOrder.getStatus().equals(OrderStatusEnum.SUCCESS.getCode())) {
                int day = Integer.parseInt(sysConfigService.getConfigValueByConfigKey(OrderSettingEnums.COMPLETE.getCode()));
                Calendar time = Calendar.getInstance();
                time.setTime(shopOrder.getReceiveTime());
                time.add(Calendar.DATE, day);
                Date date = time.getTime();
                if (date.compareTo(new Date()) < 0) {
                    apiResponse.setHead(Head.buildVerifyFailResponseHead(apiRequest.getHead().getRequestId(), "该订单已超过退款时间，不能退款"));
                    apiResponse.setBody(responseBody);
                    return apiResponse;
                }
            }
            if (shopOrder.getIsAfterSaleServiceProcessing() != null && shopOrder.getIsAfterSaleServiceProcessing().equals(1)) {
                apiResponse.setHead(Head.buildVerifyFailResponseHead(apiRequest.getHead().getRequestId(), "该订单已申请退款，勿重复提交"));
                apiResponse.setBody(responseBody);
                return apiResponse;
            }
            ShopMemberModel shopMemberModel = loginUser.getShopMemberModel();
            //保存退款信息
            saveRefundInfo(apiRequest.getBody(), shopMemberModel);

            // 将流水设为 不需要解冻，避免定时任务将其解冻
//            this.erpAccountChangeHistoryService.updateNotNeedUnfreeze(shopOrder.getOrderSn());

            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new SaveRefundResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new SaveRefundResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------RefundController saveRefund End---------------");
        }
        return apiResponse;
    }

    @ApiOperation(value = "获取退货详情", notes = "通過订单id获取对应退货详情", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/getRefundInfo", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<GetRefundInfoResponseBody> getRefundInfo(@RequestBody ApiRequest<GetRefundInfoRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<GetRefundInfoResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------RefundController getRefundInfo Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            GetRefundInfoResponseBody responseBody = new GetRefundInfoResponseBody();
            // 1. 检查参数合法性
            this.checkParams(apiRequest);

            // 2. 根據 type language 獲取內容
            LoginUser loginUser = this.tokenService.getLoginUser(request);
            if (loginUser == null) {
                apiResponse.setHead(Head.buildTokenFailResponseHead(apiRequest.getHead().getRequestId()));
                apiResponse.setBody(responseBody);
                return apiResponse;
            }
            ShopOrderReturnApply shopOrderReturnApply = shopOrderReturnApplyService.getById(apiRequest.getBody().getId());
            refundDetail(shopOrderReturnApply, responseBody);

            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new GetRefundInfoResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new GetRefundInfoResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------RefundController getRefundInfo End---------------");
        }
        return apiResponse;
    }

    @ApiOperation(value = "保存退货快递信息", notes = "保存退货快递信息", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/saveExpressInfo", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public synchronized ApiResponse<SaveExpressInfoResponseBody> saveExpressInfo(@RequestBody ApiRequest<SaveExpressInfoRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<SaveExpressInfoResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------RefundController saveExpressInfo Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            SaveExpressInfoResponseBody responseBody = new SaveExpressInfoResponseBody();
            // 1. 检查参数合法性
            this.checkParams(apiRequest);

            // 2. 根據 type language 獲取內容
            LoginUser loginUser = this.tokenService.getLoginUser(request);
            if (loginUser == null) {
                apiResponse.setHead(Head.buildTokenFailResponseHead(apiRequest.getHead().getRequestId()));
                apiResponse.setBody(responseBody);
                return apiResponse;
            }
            ShopOrderReturnApply shopOrderReturnApply = shopOrderReturnApplyService.getById(apiRequest.getBody().getRefundId());
            shopOrderReturnApply.setExpressCompany(apiRequest.getBody().getCompany());
            shopOrderReturnApply.setExpressNumber(apiRequest.getBody().getNumber());
            shopOrderReturnApply.setStatus(RefundStatusEnum.PRODUCT_RETURN.getCode());
            shopOrderReturnApplyService.updateById(shopOrderReturnApply);
            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new SaveExpressInfoResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new SaveExpressInfoResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------RefundController saveExpressInfo End---------------");
        }
        return apiResponse;
    }

    @ApiOperation(value = "获取退货快递信息", notes = "获取退货快递信息", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/getExpressInfo", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<GetExpressInfoResponseBody> getExpressInfo(@RequestBody ApiRequest<GetExpressInfoRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<GetExpressInfoResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------RefundController getExpressInfo Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            GetExpressInfoResponseBody responseBody = new GetExpressInfoResponseBody();
            // 1. 检查参数合法性
            this.checkParams(apiRequest);

            // 2. 根據 type language 獲取內容
            LoginUser loginUser = this.tokenService.getLoginUser(request);
            if (loginUser == null) {
                apiResponse.setHead(Head.buildTokenFailResponseHead(apiRequest.getHead().getRequestId()));
                apiResponse.setBody(responseBody);
                return apiResponse;
            }
            ShopOrderReturnApply shopOrderReturnApply = shopOrderReturnApplyService.getById(apiRequest.getBody().getRefundId());
            if (shopOrderReturnApply.getWarehouseId() != null) {
                ErpWarehouse warehouse = erpWarehouseService.getById(shopOrderReturnApply.getWarehouseId());
                responseBody.setArea(warehouse.getAddress());
                responseBody.setWarehouseName(warehouse.getName());
            }
            responseBody.setCompany(shopOrderReturnApply.getExpressCompany());
            responseBody.setNumber(shopOrderReturnApply.getExpressNumber());
            List<ShopExpressCompany> expressCompanyList = shopExpressCompanyService.list(new LambdaQueryWrapper<ShopExpressCompany>()
                    .eq(ShopExpressCompany::getCompanyStatus, CommonStatus.OK.getCode()));
            responseBody.setExpressCompanyList(expressCompanyList);
            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new GetExpressInfoResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new GetExpressInfoResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------RefundController getExpressInfo End---------------");
        }
        return apiResponse;
    }

    @RequestMapping(value = "/savePic", method = RequestMethod.POST)
    public ApiResponse<SavePicResponseBody> savePic(@RequestParam("file") List<MultipartFile> imgFiles, String requestId, String version) {
        ApiResponse<SavePicResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------RefundController savePic Begin---------------");

            SavePicResponseBody body = new SavePicResponseBody();
            //保存图片
            StringBuilder picUrl = new StringBuilder();
            if (imgFiles.size() > 0) {
                for (MultipartFile imgFile : imgFiles) {
                    picUrl.append(FileUploadUtils.upload(RuoYiConfig.getProfile(), imgFile).replace("//", "/")).append(',');
                }
                body.setPicUrl(picUrl.toString());
                body.setSuccess(true);
                apiResponse.setBody(body);
            }
            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(requestId));
            apiResponse.setBody(body);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(requestId, e.getCode(), e.getMessage()));
            apiResponse.setBody(new SavePicResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(requestId));
            apiResponse.setBody(new SavePicResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------RefundController savePic End---------------");
        }
        return apiResponse;
    }

    @ApiOperation(value = "检查订单是否有提货申请", notes = "检查订单是否有提货申请", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/checkIsPickUp", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<CheckIsPickUpResponseBody> checkIsPickUp(@RequestBody ApiRequest<CheckIsPickUpRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<CheckIsPickUpResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------RefundController checkIsPickUp Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            CheckIsPickUpResponseBody responseBody = new CheckIsPickUpResponseBody();

            // 1. 检查参数合法性
            this.checkParams(apiRequest);

            // 2. 根據 type language 獲取內容
            LoginUser loginUser = this.tokenService.getLoginUser(request);
            if (loginUser == null) {
                apiResponse.setHead(Head.buildTokenFailResponseHead(apiRequest.getHead().getRequestId()));
                apiResponse.setBody(responseBody);
                return apiResponse;
            }
            //获取可退货数量
            responseBody.setIsCanRefund(0);
            List<ShopOrderItem> shopOrderItems = shopOrderItemService.list(new LambdaQueryWrapper<ShopOrderItem>()
                    .eq(ShopOrderItem::getOrderId, apiRequest.getBody().getId()));
            long canRetrunCount;
            for (ShopOrderItem shopOrderItem : shopOrderItems) {
                canRetrunCount = shopOrderItem.getProductQuantity() - shopOrderItem.getProductDeliveryQty() - shopOrderItem.getProductReturnQty();
                if (canRetrunCount >0) {
                    responseBody.setIsCanRefund(1);
                    break;
                }
            }
            //待取货的提货单
//            List<ErpTakeDeliveryRecord> takeDeliveryRecordList = shopTakeDeliveryRecordService.list(new LambdaQueryWrapper<ErpTakeDeliveryRecord>()
//                    .eq(ErpTakeDeliveryRecord::getOrderId, apiRequest.getBody().getId())
//                    .eq(ErpTakeDeliveryRecord::getStatus, TakeDeliveryStatusEnums.TO_WRITTEN_OFF.getCode()));
            LambdaQueryWrapper<ErpTakeDeliveryRecord> queryWrapper=new LambdaQueryWrapper<>();
            queryWrapper.eq(ErpTakeDeliveryRecord::getOrderId, apiRequest.getBody().getId())
                    .eq(ErpTakeDeliveryRecord::getStatus, TakeDeliveryStatusEnums.TO_WRITTEN_OFF.getCode());
            int recordQty=shopTakeDeliveryRecordService.count(queryWrapper);

//            if (takeDeliveryRecordList != null && takeDeliveryRecordList.size() > 0) {
            if(recordQty>0){
                apiResponse.setHead(Head.buildVerifyFailResponseHead(apiRequest.getHead().getRequestId(), "您目前有尚未完成的提货单，如需申请全额退款，请先手动关闭提货单；如申请部分退款，请点击确认继续操作"));
            }else{
                // 设置客户端响应信息
                apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            }
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new CheckIsPickUpResponseBody());
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new CheckIsPickUpResponseBody());
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------RefundController checkIsPickUp End---------------");
        }
        return apiResponse;
    }

    @ApiOperation(value = "查看商品退回物流", notes = "查看商品退回物流", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/checkLogistics", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<CheckLogisticsResponseBody> checkLogistics(@RequestBody ApiRequest<CheckLogisticsRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<CheckLogisticsResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------RefundController checkIsPickUp Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            CheckLogisticsResponseBody responseBody = new CheckLogisticsResponseBody();
            // 1. 检查参数合法性
            this.checkParams(apiRequest);

            // 2. 根據 type language 獲取內容
            LoginUser loginUser = this.tokenService.getLoginUser(request);
            if (loginUser == null) {
                apiResponse.setHead(Head.buildTokenFailResponseHead(apiRequest.getHead().getRequestId()));
                apiResponse.setBody(responseBody);
                return apiResponse;
            }
            ShopOrderReturnApply shopOrderReturnApply = shopOrderReturnApplyService.getById(apiRequest.getBody().getId());
            List<KuaidiResponse> kuaidiResponseList = kuaidiHandler.getLogisticsInfo(shopOrderReturnApply.getExpressCompany(), shopOrderReturnApply.getExpressNumber());
            responseBody.setLogistics(kuaidiResponseList);

            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new CheckLogisticsResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new CheckLogisticsResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------RefundController checkIsPickUp End---------------");
        }
        return apiResponse;
    }

    private List<ProductDetailModel> getProduct(Integer sourceType, List<ShopOrderItem> shopOrderItems) {
        List<ProductDetailModel> productDetailModels = new ArrayList<>();
        for (ShopOrderItem shopOrderItem : shopOrderItems) {
            ProductDetailModel productDetailModel = new ProductDetailModel();
            productDetailModel.setId(shopOrderItem.getId());
            if (StringUtils.isNotEmpty(shopOrderItem.getProductAttr())) {
                productDetailModel.setName(shopOrderItem.getProductName() + "\t" + spDataName(shopOrderItem.getProductAttr()));
                productDetailModel.setProductAttr(spDataName(shopOrderItem.getProductAttr()));
            } else {
                productDetailModel.setName(shopOrderItem.getProductName());
                productDetailModel.setProductAttr(shopOrderItem.getProductAttr());
            }
            productDetailModel.setPic(shopOrderItem.getProductPic());
            productDetailModel.setPrice(shopOrderItem.getProductPrice());
            //TODO 可删除 count 和 checkCount
            productDetailModel.setCount(shopOrderItem.getProductQuantity().intValue());
            productDetailModel.setCheckCount(shopOrderItem.getProductQuantity().intValue());
            if (sourceType.equals(SourceTypeEnum.OFFLINE.getCode())||Constants.SHOP_TYPE_OVERSEA.equals(shopType)) {
                productDetailModel.setCanReturnCount(shopOrderItem.getProductQuantity().intValue()-shopOrderItem.getProductDeliveryQty()-shopOrderItem.getProductReturnQty());
            }else {
                productDetailModel.setCanReturnCount(shopOrderItem.getProductQuantity().intValue()-shopOrderItem.getProductReturnQty());
            }
            productDetailModels.add(productDetailModel);
        }
        return productDetailModels;
    }

    public String spDataName(String attr) {
        StringBuilder spdata = new StringBuilder();
        List<SkuSpdataModel> skuSpdataModelList = JSONArray.parseArray(attr, SkuSpdataModel.class);
        for (SkuSpdataModel skuSpdataModel : skuSpdataModelList) {
            spdata.append(skuSpdataModel.getValue());
            spdata.append("\t");
        }
        return spdata.toString();
    }

    private Map<String, BigDecimal> getAmount(Long orderId, String[] returnItemArray) {
        ShopOrder order = this.shopOrderService.getById(orderId);

        BigDecimal refundProductPriceSum = this.refundProductPriceSum(returnItemArray);
        BigDecimal refundPercent = this.calculateRefundPercent(refundProductPriceSum, order.getTotalAmount());

        BigDecimal refundCouponAmount = this.calculateRefundCouponAmount(returnItemArray);
        BigDecimal refundMemberDiscountAmount = CommonUtils.amountNotNullHandle(order.getMemberDiscountAmount()).multiply(refundPercent);
        BigDecimal refundIntegration = new BigDecimal(order.getIntegration()).multiply(refundPercent);
        BigDecimal refundIntegrationAmount = CommonUtils.amountNotNullHandle(order.getIntegrationAmount()).multiply(refundPercent);
        BigDecimal refundTax = order.getTax().multiply(refundPercent);

        BigDecimal refundAmount = refundProductPriceSum.subtract(refundCouponAmount)
                .subtract(refundMemberDiscountAmount).subtract(refundIntegrationAmount).add(refundTax); // 不含运费

        BigDecimal refundChargeAmount = CommonUtils.amountNotNullHandle(order.getChargeAmount()).multiply(refundPercent);
        refundAmount = refundAmount.add(refundChargeAmount);

        Map<String, BigDecimal> resultMap = new HashMap<>(6);
        resultMap.put("refundPriceSum", refundProductPriceSum.setScale(2, RoundingMode.HALF_UP));
        resultMap.put("refundAmount", refundAmount.setScale(2, RoundingMode.HALF_UP));
        resultMap.put("integration", refundIntegration.setScale(0, RoundingMode.HALF_UP));
        resultMap.put("integrationAmount", refundIntegrationAmount.setScale(2, RoundingMode.HALF_UP));
        resultMap.put("refundDiscountAmount", refundCouponAmount.setScale(2, RoundingMode.HALF_UP));
        resultMap.put("refundMemberDiscountAmount", refundMemberDiscountAmount.setScale(2, RoundingMode.HALF_UP));
        resultMap.put("refundPercent", refundPercent);
        resultMap.put("refundChargeAmount",refundChargeAmount);

        return resultMap;
    }

    private BigDecimal refundProductPriceSum(String[] returnItemArray) {
        BigDecimal refundProductPriceSum = BigDecimal.ZERO;
        if (returnItemArray != null) {
            for (String returnItemString : returnItemArray) {
                String[] returnItemStringArray = returnItemString.split("_");
                Long orderItemId = Long.parseLong(returnItemStringArray[0]);
                BigDecimal returnCount = new BigDecimal(returnItemStringArray[1]);
                ShopOrderItem orderItem = this.shopOrderItemService.getById(orderItemId);
                refundProductPriceSum = refundProductPriceSum.add(orderItem.getProductPrice().multiply(returnCount));
            }
        }
        return refundProductPriceSum;
    }

    /**
     * 保存退款信息
     * 订单为待发货且是部分退款 -->生成新的发货单，原发货单状态改为已取消
     *
     * @param body
     * @param shopMemberModel
     */
    private void saveRefundInfo(SaveRefundRequestBody body, ShopMemberModel shopMemberModel) {
        Integer oldCount = shopOrderItemService.getBuyCount(body.getOrderId());
        Integer newCount = 0;
        ShopOrderReturnApply shopOrderReturnApply = new ShopOrderReturnApply();
        ShopOrder shopOrder = shopOrderService.getById(body.getOrderId());
        shopOrderReturnApply.setOrderId(shopOrder.getId());
        shopOrderReturnApply.setMemberId(shopMemberModel.getId());
        shopOrderReturnApply.setOrderSn(shopOrder.getOrderSn());
        shopOrderReturnApply.setCreateTime(new Date());
        shopOrderReturnApply.setReturnAmount(body.getRefundAmount());
        shopOrderReturnApply.setReason(body.getReason());
        shopOrderReturnApply.setReturnName(shopMemberModel.getUsername());
        shopOrderReturnApply.setReturnPhone(shopMemberModel.getPhone());
        shopOrderReturnApply.setDescription(body.getRemarks());
        shopOrderReturnApply.setProofPics(body.getImg());
        shopOrderReturnApply.setWarehouseId(shopOrder.getWarehouseId());
        shopOrderReturnApply.setRefundDiscountAmount(body.getRefundDiscountAmount());
        shopOrderReturnApply.setReturnMemberAmount(body.getRefundMemberDiscountAmount());
        shopOrderReturnApply.setReturnChargeAmount(body.getRefundChargeAmount());
        shopOrderReturnApply.setRefundPercent(body.getRefundPercent());
        shopOrderReturnApply.setReturnSaleAmount(body.getRefundPriceSum());
        if (body.getIntegration() != null) {
            shopOrderReturnApply.setIntegration(body.getIntegration().longValue());
            shopOrderReturnApply.setReturnIntegrationAmount(body.getIntegrationAmount());
        }
        shopOrderReturnApplyService.save(shopOrderReturnApply);
        BigDecimal refundUnitCost = BigDecimal.ZERO;
        ShopPortionReturnProduct shopPortionReturnProduct;
        List<ShopPortionReturnProduct> shopPortionReturnProductList=new ArrayList<>();
        ShopOrderItem shopOrderItem;
        List<ShopOrderItem> orderItemList = shopOrderItemService.list(new LambdaQueryWrapper<ShopOrderItem>().eq(ShopOrderItem::getOrderId, shopOrder.getId()));
        for (ProductDetailModel productDetailModel : body.getProductList()) {
            shopOrderItem = TakeDeliveryTools.getShopOrderItem(orderItemList,productDetailModel.getId());
            if (shopOrderItem==null){
                throw new RuntimeException("系统错误，找不到对应的订单明细！");
            }
            shopPortionReturnProduct = new ShopPortionReturnProduct();
            newCount += productDetailModel.getCanReturnCount();
            if (productDetailModel.getCanReturnCount() > 0) {
                shopPortionReturnProduct.setOrderId(shopOrder.getId());
                shopPortionReturnProduct.setReturnApplyId(shopOrderReturnApply.getId());
                shopPortionReturnProduct.setProductId(shopOrderItem.getProductId());
                shopPortionReturnProduct.setProductPic(productDetailModel.getPic());
                shopPortionReturnProduct.setProductName(shopOrderItem.getProductName());
                shopPortionReturnProduct.setProductAttr(shopOrderItem.getProductAttr());
                shopPortionReturnProduct.setProductCount(productDetailModel.getCanReturnCount().longValue());
                shopPortionReturnProduct.setProductBrand(shopOrderItem.getProductBrand());
                shopPortionReturnProduct.setProductPrice(productDetailModel.getPrice());
                shopPortionReturnProduct.setCreateTime(new Date());
                shopPortionReturnProduct.setShopItemId(shopOrderItem.getId());

                shopPortionReturnProduct.setCouponAmount(this.calculateRefundCouponAmount(shopPortionReturnProduct, shopOrderItem));
                shopPortionReturnProductList.add(shopPortionReturnProduct);
                refundUnitCost = refundUnitCost.add(shopOrderItem.getUnitCost().multiply(new BigDecimal(productDetailModel.getCanReturnCount()))).setScale(2, RoundingMode.HALF_UP);

            }
        }
        shopOrderReturnApply.setRefundUnitCost(refundUnitCost);
        shopPortionReturnProductService.saveBatch(shopPortionReturnProductList);

        //判断退款类型 部分退或者全部退 海外仓不能部分退
        if (oldCount > newCount) {
            shopOrder.setRefundType(RefundTypeEnum.RETURN_PARTIAL.getCode());
            //待发货的部分退款
            if (shopOrder.getStatus().equals(OrderStatusEnum.PAYMENTED.getCode()) && !shopOrder.getWarehouseType().equals(WarehouseTypeEnum.DOMESTIC.getCode())) {
                if(body.getRefundPriceSum() != null && body.getRefundPriceSum().signum() > 0) {
                    shopOrderReturnApply.setRefundPercent(this.calculateRefundPercent(body.getRefundPriceSum(), shopOrder.getTotalAmount()));
                }
                if (shopOrder.getWarehouseType().equals(WarehouseTypeEnum.BONDED.getCode())) {
                    ShopOrderDelivery oldDelivery = shopOrderDeliveryService.getOne(new LambdaQueryWrapper<ShopOrderDelivery>()
                            .eq(ShopOrderDelivery::getOrderId, shopOrder.getId())
                            .ne(ShopOrderDelivery::getDeliveryStatus, DeliveryEnums.CANCEL.getCode()));
                    oldDelivery.setDeliveryStatus(DeliveryEnums.CANCEL.getCode());

                    ShopOrderDelivery shopOrderDelivery = new ShopOrderDelivery();
                    shopOrderDelivery.setCreateTime(new Date());
                    shopOrderDelivery.setOrderId(shopOrder.getId());
                    shopOrderDelivery.setDeliveryStatus(DeliveryEnums.PAYMENTED.getCode());
                    shopOrderDelivery.setWarehouseId(oldDelivery.getWarehouseId());

                    shopOrderDeliveryService.save(shopOrderDelivery);
                    shopOrderDeliveryService.updateById(oldDelivery);
                    // 生成新的发货单
                    saveDeliveryItem(orderItemList, body.getProductList(), shopOrderDelivery);
                }
            }
        } else {
            shopOrder.setRefundType(RefundTypeEnum.RETURN_ALL.getCode());
        }

        shopOrder.setIsAfterSaleServiceProcessing(1);
        shopOrderService.updateById(shopOrder);
        shopOrderReturnApply.setStatus(RefundStatusEnum.REVIEW.getCode());
        shopOrderReturnApplyService.updateById(shopOrderReturnApply);

       //发送邮件
        sendEmailTools.sendEmailByRefund(shopOrderReturnApply);
    }

    /**
     * 计算返回优惠券金额（按比例）
     */
    private BigDecimal calculateRefundCouponAmount(ShopPortionReturnProduct returnProduct, ShopOrderItem product) {
        BigDecimal refundCouponAmount = BigDecimal.ZERO;
        Long returnCount = returnProduct.getProductCount();
        Long purchaseCount = product.getProductQuantity();
        BigDecimal itemCouponAmount = product.getCouponAmount();
        if (itemCouponAmount != null && itemCouponAmount.signum() > 0) {
            // 每件商品优惠券金额
            BigDecimal couponAmountPerProduct = itemCouponAmount.divide(new BigDecimal(purchaseCount), 7, RoundingMode.HALF_UP);
            refundCouponAmount = couponAmountPerProduct.multiply(new BigDecimal(returnCount)).setScale(2, RoundingMode.HALF_UP);
        }
        return refundCouponAmount;
    }

    private BigDecimal calculateRefundCouponAmount(String[] returnItemArrayStringList) {
        BigDecimal refundCouponAmount = BigDecimal.ZERO;
        if (returnItemArrayStringList != null) {
            for (String returnItemArrayString : returnItemArrayStringList) {
                String[] returnItemArray = returnItemArrayString.split("_");
                Long orderItemId = Long.parseLong(returnItemArray[0]);
                BigDecimal returnCount = new BigDecimal(returnItemArray[1]);

                ShopOrderItem orderItem = this.shopOrderItemService.getById(orderItemId);
                if (orderItem != null && (orderItem.getCouponAmount() != null && orderItem.getCouponAmount().signum() > 0)) {
                    BigDecimal couponAmountPerProduct = orderItem.getCouponAmount().divide(new BigDecimal(orderItem.getProductQuantity()), 7, RoundingMode.HALF_UP);
                    refundCouponAmount = refundCouponAmount.add(couponAmountPerProduct.multiply(returnCount));
                }
            }
        }
        return refundCouponAmount;
    }

    /**
     * 计算退款比例
     */
    private BigDecimal calculateRefundPercent(BigDecimal refundProductPriceSum, BigDecimal productPriceSum) {
        return refundProductPriceSum.divide(productPriceSum, 7, RoundingMode.HALF_UP);
    }

    private void refundDetail(ShopOrderReturnApply shopOrderReturnApply, GetRefundInfoResponseBody responseBody) {
        List<ShopPortionReturnProduct> shopPortionReturnProducts = shopPortionReturnProductService.list(new LambdaQueryWrapper<ShopPortionReturnProduct>()
                .eq(ShopPortionReturnProduct::getReturnApplyId, shopOrderReturnApply.getId()));
        List<ProductDetailModel> productDetailModels = new ArrayList<>();
        responseBody.setRefundId(shopOrderReturnApply.getId());
        responseBody.setCreateTime(shopOrderReturnApply.getCreateTime());
        responseBody.setStatus(shopOrderReturnApply.getStatus());
        responseBody.setRefundAmount(CommonUtils.amountNotNullHandle(shopOrderReturnApply.getReturnAmount()).setScale(2, RoundingMode.HALF_UP));
        responseBody.setReason(shopOrderReturnApply.getReason());
        responseBody.setCompany(shopOrderReturnApply.getExpressCompany());
        responseBody.setExpressNumber(shopOrderReturnApply.getExpressNumber());

        ShopOrder order = this.shopOrderService.getByOrderSn(shopOrderReturnApply.getOrderSn());
        if (order != null && order.getIsReturnFreight() != null && order.getIsReturnFreight() == IsReturnFreightEnum.TRUE.getCode().intValue()) {
            if (order.getFreightAmount() != null && order.getFreightAmount().signum() > 0) {
                responseBody.setShippingAmount(order.getFreightAmount().setScale(2, RoundingMode.HALF_UP));
            }
        }

        if (shopOrderReturnApply.getWarehouseId() != null) {
            ErpWarehouse warehouse = erpWarehouseService.getById(shopOrderReturnApply.getWarehouseId());
            responseBody.setRefundArea(warehouse.getAddress());
            responseBody.setName(warehouse.getContactsName());
            responseBody.setPhone(warehouse.getContactsTel());
        }
        for (ShopPortionReturnProduct shopPortionReturnProduct : shopPortionReturnProducts) {
            ProductDetailModel productDetailModel = new ProductDetailModel();
            if (StringUtils.isNotEmpty(shopPortionReturnProduct.getProductAttr())) {
                productDetailModel.setName(shopPortionReturnProduct.getProductName() + "\t" + spDataName(shopPortionReturnProduct.getProductAttr()));
                productDetailModel.setProductAttr(spDataName(shopPortionReturnProduct.getProductAttr()));
            } else {
                productDetailModel.setName(shopPortionReturnProduct.getProductName());
                productDetailModel.setProductAttr(shopPortionReturnProduct.getProductAttr());
            }
            productDetailModel.setPic(shopPortionReturnProduct.getProductPic());
            productDetailModel.setPrice(shopPortionReturnProduct.getProductPrice());
            productDetailModel.setCount(shopPortionReturnProduct.getProductCount().intValue());
            productDetailModels.add(productDetailModel);
        }
        responseBody.setProductDetailModels(productDetailModels);
    }

    private Long getUserId(HttpServletRequest request) {
        LoginUser loginUser = super.tokenService.getLoginUser(request);
        return loginUser.getShopMemberModel().getId();
    }

    //筛选已退款商品。生成新发货单商品
    private void saveDeliveryItem(List<ShopOrderItem> orderItemList, List<ProductDetailModel> productList, ShopOrderDelivery shopOrderDelivery) {
        List<ShopOrderItem> orderItems = new ArrayList<>();
        for (ShopOrderItem shopOrderItem : orderItemList) {
            for (ProductDetailModel productDetailModel : productList) {
                if (shopOrderItem.getId().equals(productDetailModel.getId())) {
//                    if (productDetailModel.getCount() > 0 && productDetailModel.getCount() != shopOrderItem.getProductQuantity().intValue()) {
                        if (productDetailModel.getCanReturnCount() > 0 && productDetailModel.getCanReturnCount() != shopOrderItem.getProductQuantity().intValue()) {

                          //  shopOrderItem.setProductQuantity(shopOrderItem.getProductQuantity() - productDetailModel.getCount().longValue());
                            shopOrderItem.setProductQuantity(shopOrderItem.getProductQuantity() - productDetailModel.getCanReturnCount().longValue());

                            orderItems.add(shopOrderItem);
                   // } else if (productDetailModel.getCount() == 0) {
                        } else if (productDetailModel.getCanReturnCount() == 0) {
                        orderItems.add(shopOrderItem);
                    }
                }
            }
        }
        for (ShopOrderItem orderItem : orderItems) {
            ShopOrderDeliveryItem shopOrderDeliveryItem = new ShopOrderDeliveryItem();
            BeanUtils.copyProperties(orderItem, shopOrderDeliveryItem);
            shopOrderDeliveryItem.setDeliveryId(shopOrderDelivery.getId());
            shopOrderDeliveryItem.setToOutQty(orderItem.getProductQuantity().intValue());
            shopOrderDeliveryItem.setOutQty(0);
            shopOrderDeliveryItemService.save(shopOrderDeliveryItem);
        }
    }

    /**
     * 剔除已提货商品
     *
     * @param shopOrderItems   订单商品
     * @return NewOrderItems
     */
    private List<ShopOrderItem> getNewOrderItems(List<ShopOrderItem> shopOrderItems) {
        List<ShopOrderItem> RefundOrderItemList = new ArrayList<>();

        for (ShopOrderItem orderItem : shopOrderItems) {
            if (orderItem.getProductQuantity()>orderItem.getProductReturnQty()+orderItem.getProductDeliveryQty()){
                RefundOrderItemList.add(orderItem);
            }
        }
        return RefundOrderItemList;
    }

    private String[] getReturnItemArr(Integer sourceType, List<ShopOrderItem> shopOrderItems) {
        List<String> arrList = new ArrayList<>();
        for (ShopOrderItem shopOrderItem : shopOrderItems) {
            Long returnCount;
            if (sourceType.equals(SourceTypeEnum.OFFLINE.getCode())||Constants.SHOP_TYPE_OVERSEA.equals(shopType)) {
                returnCount = shopOrderItem.getProductQuantity() - shopOrderItem.getProductDeliveryQty() - shopOrderItem.getProductReturnQty();
            }else {
                returnCount = shopOrderItem.getProductQuantity()  - shopOrderItem.getProductReturnQty();
            }
            String arr = shopOrderItem.getId() + "_" + returnCount;
            arrList.add(arr);
        }
        String[] returnItemArr = new String[arrList.size()];
        return arrList.toArray(returnItemArr);
    }

/*    private Boolean isTakeDelivery (List<ShopOrderItem> shopOrderItems) {
        Boolean isProductDelivery = false;
        for (ShopOrderItem shopOrderItem : shopOrderItems) {
            if (shopOrderItem.getProductDeliveryQty() > 0) {
                isProductDelivery = true;
                break;
            }
        }
        return isProductDelivery;
    }*/

}
