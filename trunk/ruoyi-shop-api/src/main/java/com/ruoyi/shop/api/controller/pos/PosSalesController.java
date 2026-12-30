package com.ruoyi.shop.api.controller.pos;

import com.alibaba.fastjson.JSON;
import com.github.xiaoymin.knife4j.annotations.ApiSort;
import com.ruoyi.common.core.redis.CacheUtil;
import com.ruoyi.erp.common.constant.CacheKeyConstant;
import com.ruoyi.model.api.v1.Head;
import com.ruoyi.model.api.v1.request.ApiRequest;
import com.ruoyi.model.api.v1.response.ApiResponse;
import com.ruoyi.model.exception.ApiException;
import com.ruoyi.pos.model.request.*;
import com.ruoyi.pos.model.response.*;
import com.ruoyi.pos.tools.PosSalesCashTools;
import com.ruoyi.pos.tools.PosSalesTools;
import com.ruoyi.shop.api.controller.BaseController;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;

/**
 * POS机仓库接口
 *
 * @author haojun.wu
 */
@Api("POS机仓库接口")
@ApiSort(1)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/pos/sale")
public class PosSalesController extends BaseController {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());
//
//    private final IErpWarehouseService erpWarehouseService;
//
//    private final IErpWarehouseProductsService erpWarehouseProductsService;
//
//    private final IShopProductService shopProductService;
//
//    private final IShopSkuStockService shopSkuStockService;
//
//    private final IShopOrderService shopOrderService;

    private final PosSalesTools posSalesTools;

    private final PosSalesCashTools posSalesCashTools;

    /**
     * 获取商品详情
     */
    @ApiOperation(value = "获取商品详情", notes = "获取商品详情，返回：Logo、名称、规格、价格、币种", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/getProductDetailByPos", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<GetProductDetailByPosResponseBody> getProductDetailByPos(@RequestBody ApiRequest<GetProductDetailByPosRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<GetProductDetailByPosResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------PosSalesController getProductDetailByPos Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            GetProductDetailByPosResponseBody responseBody = new GetProductDetailByPosResponseBody();

            posSalesTools.handleProductDetailByPos(responseBody,apiRequest.getBody(),request);

            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new GetProductDetailByPosResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new GetProductDetailByPosResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------PosSalesController getProductDetailByPos End---------------");
        }
        return apiResponse;
    }

    /**
     * 获取仓库列表
     */
    @ApiOperation(value = "同步商品表最新数据", notes = "同步商品表最新数据，返回：总条数、列表（订单编号、销售时间（年-月-日 时:分:秒）、商品数量、订单金额、币种）、是否已日结", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/getNewProductListByPos", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<GetNewProductListByPosResponseBody> getNewProductList(@RequestBody ApiRequest<GetNewProductListByPosRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<GetNewProductListByPosResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------PosSalesController getNewProductList Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            GetNewProductListByPosResponseBody responseBody = new GetNewProductListByPosResponseBody();

            //处理返回数据
            posSalesTools.handleNewProductList(responseBody,apiRequest.getBody(),request);

            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new GetNewProductListByPosResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new GetNewProductListByPosResponseBody());
            return apiResponse;
        } finally {
//            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------PosSalesController getNewProductList End---------------");
        }
        return apiResponse;
    }

    /**
     * 获取仓库列表
     */
    @ApiOperation(value = "同步套装RFID最新数据", notes = "同步套装RFID最新数据，返回：套装商品列表（商品ID、仓库商品列表(仓库商品ID、组装或拆装类型（组装/拆装）、组装或拆装或删除时更新时间、单品商品列表（单品商品ID、规格ID、 RFID列表（RFID）））", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/getCombinProductListByPos", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<GetCombinProductListByPosResponseBody> getCombinProductListByPos(@RequestBody ApiRequest<GetCombinProductListByPosRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<GetCombinProductListByPosResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------PosSalesController getCombinProductListByPos Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            GetCombinProductListByPosResponseBody responseBody = new GetCombinProductListByPosResponseBody();

            //处理返回数据
            posSalesTools.handleCombinProductList(responseBody,apiRequest.getBody(),request);

            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new GetCombinProductListByPosResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new GetCombinProductListByPosResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------PosSalesController getCombinProductListByPos End---------------");
        }
        return apiResponse;
    }

    /**
     * 获取优惠券
     */
    @ApiOperation(value = "获取优惠券", notes = "返回：优惠券列表", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/getCouponList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public synchronized ApiResponse<GetCouponListByPosResponseBody> getCouponList(@RequestBody ApiRequest<GetCouponListByPosRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<GetCouponListByPosResponseBody> apiResponse = new ApiResponse<>();

        GetCouponListByPosResponseBody responseBody = new GetCouponListByPosResponseBody();
        try {
            logger.info("---------------PosSalesController getCouponList Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            // 1. 检查参数合法性
            super.checkParams(apiRequest);
            //2. 调用tools
            posSalesTools.handleGetCouponListByPos(responseBody,apiRequest.getBody(),request);

            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(responseBody);
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new GetCouponListByPosResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------PosSalesController getCouponList End---------------");
        }
        return apiResponse;
    }

    /**
     * 线下销售
     */
    @ApiOperation(value = "销售（下单）", notes = "返回：订单号", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/placeOrderByPos", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<PlaceOrderByPosResponseBody> placeOrderByPos(@RequestBody ApiRequest<PlaceOrderByPosRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<PlaceOrderByPosResponseBody> apiResponse = new ApiResponse<>();

        PlaceOrderByPosResponseBody responseBody = new PlaceOrderByPosResponseBody();
        try {
            logger.info("---------------PosSalesController placeOrderByPos Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            // 1. 检查参数合法性
            super.checkParams(apiRequest);
            //2. 调用tools
            try {
                CacheUtil.getLock(CacheKeyConstant.STOCK_LOCK);
                logger.info("====handlePlaceOrderByPos Lock:" + CacheKeyConstant.STOCK_LOCK);
                try {
                    CacheUtil.getLock(CacheKeyConstant.WAREHOUSE_PRODUCT_UPDATE);
                    logger.info("====handlePlaceOrderByPos Lock:" + CacheKeyConstant.WAREHOUSE_PRODUCT_UPDATE);
                    posSalesTools.handlePlaceOrderByPos(responseBody,apiRequest.getBody(),request);

                }finally {
                    CacheUtil.unlock(CacheKeyConstant.WAREHOUSE_PRODUCT_UPDATE);
                    logger.info("====handlePlaceOrderByPos Unlock:" + CacheKeyConstant.WAREHOUSE_PRODUCT_UPDATE);
                }
            }finally {
                CacheUtil.unlock(CacheKeyConstant.STOCK_LOCK);
                logger.info("====handlePlaceOrderByPos Unlock:" + CacheKeyConstant.STOCK_LOCK);
            }

            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(responseBody);
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new PlaceOrderByPosResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------PosSalesController placeOrderByPos End---------------");
        }
        return apiResponse;
    }

    /**
     * 获取销售记录
     */
    @ApiOperation(value = "获取销售记录", notes = "获取商品详情，返回：总条数、列表（订单编号、销售时间（年-月-日 时:分:秒）、商品数量、订单金额、币种）、是否已日结", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/getOrderListByPos", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<GetOrderListByPosResponseBody> getOrderListByPos(@RequestBody ApiRequest<GetOrderListByPosRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<GetOrderListByPosResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------PosSalesController getOrderListByPos Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            GetOrderListByPosResponseBody responseBody = new GetOrderListByPosResponseBody();

            posSalesTools.handleOrderListByPos(responseBody,apiRequest.getBody(),request);

            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new GetOrderListByPosResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new GetOrderListByPosResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------PosSalesController getOrderListByPos End---------------");
        }
        return apiResponse;
    }

    /**
     * 获取销售详情
     */
    @ApiOperation(value = "获取销售详情", notes = "获取销售详情，返回：订单编号、销售时间（年-月-日 时:分:秒）、支付方式、商品数量、订单金额、币种、商品列表（名称、规格、价格、币种、Logo、RFID列表（RFID编码、入仓时间））、终端编号、操作员", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/getOrderDetailByPos", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<GetOrderDetailByPosResponseBody> getOrderDetailByPos(@RequestBody ApiRequest<GetOrderDetailByPosRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<GetOrderDetailByPosResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------PosSalesController getOrderDetailByPos Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            GetOrderDetailByPosResponseBody responseBody = new GetOrderDetailByPosResponseBody();

            posSalesTools.handleOrderDetailByPos(responseBody,apiRequest.getBody(),request);

            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new GetOrderDetailByPosResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new GetOrderDetailByPosResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------PosSalesController getOrderDetailByPos End---------------");
        }
        return apiResponse;
    }

    /**
     * 销售日结
     */
    @ApiOperation(value = "销售日结", notes = "销售日结，返回：", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/dailySettlement", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<DailySettlementResponseBody> dailySettlement(@RequestBody ApiRequest<DailySettlementRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<DailySettlementResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------PosSalesController dailySettlement Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            DailySettlementResponseBody responseBody = new DailySettlementResponseBody();

            posSalesTools.handleDailySettlement(apiRequest.getBody(),request);

            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new DailySettlementResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new DailySettlementResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------PosSalesController dailySettlement End---------------");
        }
        return apiResponse;
    }

    /**
     * 获取销售日结详细
     */
    @ApiOperation(value = "获取销售日结详细", notes = "获取销售日结详细，返回：结算状态、订单总金额、币种、现金支付笔数、现金支付总金额、银行卡支付笔数、银行卡支付总金额、商品列表（ID、Logo、名称、规格、价格、币种、RFID列表（RFID编码、入仓时间））、终端编号、操作员", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/getDailySettlementDetail", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<GetDailySettlementDetailResponseBody> getDailySettlementDetail(@RequestBody ApiRequest<GetDailySettlementDetailRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<GetDailySettlementDetailResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------PosSalesController getDailySettlementDetail Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            GetDailySettlementDetailResponseBody responseBody = new GetDailySettlementDetailResponseBody();

            posSalesTools.handleDailySettlementDetail(responseBody,apiRequest.getBody(),request);

            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new GetDailySettlementDetailResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new GetDailySettlementDetailResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------PosSalesController getDailySettlementDetail End---------------");
        }
        return apiResponse;
    }

    /**
     * 获取销售日结详细
     */
    @ApiOperation(value = "线下支付（现金）", notes = "线下支付（现金）", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/payByPos", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<PayByPosResponseBody> payByPos(@RequestBody ApiRequest<PayByPosRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<PayByPosResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------PosSalesController payByPos Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            PayByPosResponseBody responseBody = new PayByPosResponseBody();

            posSalesCashTools.handlePayByPos(apiRequest.getBody(),request);

            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new PayByPosResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new PayByPosResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------PosSalesController payByPos End---------------");
        }
        return apiResponse;
    }

    /**
     * 获取到店支付销售记录
     */
    @ApiOperation(value = "获取到店支付销售记录", notes = "获取到店支付销售记录", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/getOrderCashListByPos", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<GetOrderCashListByPosResponseBody> getOrderCashListByPos(@RequestBody ApiRequest<GetOrderCashListByPosRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<GetOrderCashListByPosResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------PosSalesController getOrderCashListByPos Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            GetOrderCashListByPosResponseBody responseBody = new GetOrderCashListByPosResponseBody();

            posSalesCashTools.handleOrderCashListByPos(responseBody,apiRequest.getBody(),request);

            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new GetOrderCashListByPosResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new GetOrderCashListByPosResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------PosSalesController getOrderCashListByPos End---------------");
        }
        return apiResponse;
    }

    /**
     * 获取到店支付销售详情
     */
    @ApiOperation(value = "获取到店支付销售详情", notes = "获取到店支付销售详情，返回：订单编号、销售时间（年-月-日 时:分:秒）、支付方式、商品数量、订单金额、币种、商品列表（名称、规格、价格、币种、Logo、RFID列表（RFID编码、入仓时间））、终端编号、操作员", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/getOrderCashDetailByPos", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<GetOrderCashDetailByPosResponseBody> getOrderCashDetailByPos(@RequestBody ApiRequest<GetOrderCashDetailByPosRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<GetOrderCashDetailByPosResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------PosSalesController getOrderCashDetailByPos Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            GetOrderCashDetailByPosResponseBody responseBody = new GetOrderCashDetailByPosResponseBody();

            posSalesCashTools.handleOrderCashDetailByPos(responseBody,apiRequest.getBody(),request);

            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new GetOrderCashDetailByPosResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new GetOrderCashDetailByPosResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------PosSalesController getOrderCashDetailByPos End---------------");
        }
        return apiResponse;
    }

}
