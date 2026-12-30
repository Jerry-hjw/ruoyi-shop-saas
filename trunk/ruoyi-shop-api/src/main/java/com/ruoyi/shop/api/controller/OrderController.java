package com.ruoyi.shop.api.controller;


import com.alibaba.fastjson.JSON;
import com.github.xiaoymin.knife4j.annotations.ApiSort;
import com.ruoyi.model.api.v1.Head;
import com.ruoyi.model.api.v1.request.ApiRequest;
import com.ruoyi.model.api.v1.response.ApiResponse;
import com.ruoyi.model.exception.ApiException;
import com.ruoyi.pay.sdk.easylink.enums.EasylinkMallPaymentStatus;
import com.ruoyi.pay.sdk.easylink.model.frontend.ElPayFrontendRequest;
import com.ruoyi.pay.sdk.easylinkmall.model.frontend.ElmallPayFrontendRequest;
import com.ruoyi.shop.api.tools.ShopCartApiTools;
import com.ruoyi.shop.api.tools.ShopOrderApiTools;
import com.ruoyi.shop.api.tools.ShopPayTools;
import com.ruoyi.shop.api.tools.ShopPlaceOrderApiTools;
import com.ruoyi.shop.common.enums.IsPayAtTheStoreEnum;
import com.ruoyi.shop.common.enums.OrderStatusEnum;
import com.ruoyi.shop.common.enums.PayTypeEnum;
import com.ruoyi.shop.domain.ShopOrder;
import com.ruoyi.shop.handler.PayBackendHandler;
import com.ruoyi.shop.model.api.request.body.AddCartItemRequestBody;
import com.ruoyi.shop.model.api.request.body.GetMemberCartItemRequestBody;
import com.ruoyi.shop.model.api.request.body.order.*;
import com.ruoyi.shop.model.api.response.body.AddCartItemResponseBody;
import com.ruoyi.shop.model.api.response.body.GetMemberCartItemResponseBody;
import com.ruoyi.shop.model.api.response.body.order.*;
import com.ruoyi.shop.service.IShopOrderService;
import com.ruoyi.shop.utils.CommonUtils;
import com.ruoyi.system.service.ISysConfigService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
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
import javax.servlet.http.HttpServletResponse;

/**
 * 订单相关接口
 *
 * @author haojun.wu
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Api("订单相关接口")
@ApiSort(6)
@RestController
@RequestMapping("/order")
public class OrderController extends BaseController {
    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private final IShopOrderService shopOrderService;

    private final PayBackendHandler payBackendHandler;

    private final ISysConfigService sysConfigService;

    private final ShopCartApiTools shopCartApiTools;

    private final ShopOrderApiTools shopOrderApiTools;

    private final ShopPlaceOrderApiTools shopPlaceOrderApiTools;

    private final ShopPayTools shopPayTools;

    /**
     * 获取订单列表信息的api
     */
    @ApiOperation(value = "获取订单列表信息的api", notes = "通過传递pageSize和pageNum获取对应订单列表的内容", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/getOrderList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<GetOrderListResponseBody> getOrderList(@RequestBody ApiRequest<GetOrderListRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<GetOrderListResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------OrderController getOrderList Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            GetOrderListResponseBody responseBody = new GetOrderListResponseBody();
            shopOrderApiTools.handleGetOrderList(responseBody,apiRequest.getBody(),request);
            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new GetOrderListResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new GetOrderListResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------OrderController getOrderList End---------------");
        }
        return apiResponse;
    }

    /**
     * 获取订单详细信息的api
     */
    @ApiOperation(value = "获取订单详细信息的api", notes = "通過该接口获取对应的订单详情内容", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/getOrderDetail", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<GetOrderDetailResponseBody> getOrderDetail(@RequestBody ApiRequest<GetOrderDetailRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<GetOrderDetailResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------OrderController getOrderDetail Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            GetOrderDetailResponseBody responseBody = new GetOrderDetailResponseBody();
            shopOrderApiTools.handleGetOrderDetail(responseBody,apiRequest.getBody(),request);
            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new GetOrderDetailResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new GetOrderDetailResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------OrderController getOrderDetail End---------------");
        }
        return apiResponse;
    }

    /**
     * 获取购物车商品列表
     */
    @ApiOperation(value = "获取购物车商品列表", notes = "通過该接口获取购物车商品列表", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/getMemberCartItem", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<GetMemberCartItemResponseBody> getMemberCartItem(@RequestBody ApiRequest<GetMemberCartItemRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<GetMemberCartItemResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------OrderController getMemberCartItem Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            GetMemberCartItemResponseBody responseBody = new GetMemberCartItemResponseBody();
            shopCartApiTools.handleGetMemberCartItem(responseBody,apiRequest.getBody(),request);
            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new GetMemberCartItemResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new GetMemberCartItemResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------OrderController getMemberCartItem End---------------");
        }
        return apiResponse;
    }

    /**
     * 修改购物车商品的数量
     */
    @ApiOperation(value = "修改购物车商品的数量", notes = "通過该接口修改购物车商品的数量", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/updateCart", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<UpdateCartResponseBody> updateCart(@RequestBody ApiRequest<UpdateCartRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<UpdateCartResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------OrderController updateCart Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            UpdateCartResponseBody responseBody = new UpdateCartResponseBody();
            shopCartApiTools.handleUpdateCart(responseBody,apiRequest.getBody(),request);
            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new UpdateCartResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new UpdateCartResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------OrderController updateCart End---------------");
        }
        return apiResponse;
    }

    /**
     * 删除购物车商品
     */
    @ApiOperation(value = "删除购物车商品", notes = "通過该接口删除购物车商品", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/deleteCart", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<UpdateCartResponseBody> deleteCart(@RequestBody ApiRequest<UpdateCartRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<UpdateCartResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------OrderController deleteCart Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            UpdateCartResponseBody responseBody = new UpdateCartResponseBody();
            shopCartApiTools.handleDeleteCart(responseBody,apiRequest.getBody(),request);
            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new UpdateCartResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new UpdateCartResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------OrderController deleteCart End---------------");
        }
        return apiResponse;
    }

    /**
     * 加入购物车
     */
    @ApiOperation(value = "加入购物车", notes = "通過该接口加入购物车", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/addCartItem", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public synchronized ApiResponse<AddCartItemResponseBody> addCartItem(@RequestBody ApiRequest<AddCartItemRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<AddCartItemResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------OrderController addCartItem Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            AddCartItemResponseBody responseBody = new AddCartItemResponseBody();
            shopCartApiTools.handleAddCartItem(responseBody,apiRequest.getBody(),request);
            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId(), "加入购物车成功"));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new AddCartItemResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new AddCartItemResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------OrderController addCartItem End---------------");
        }
        return apiResponse;
    }


    /**
     * 再下一单
     */
    @ApiOperation(value = "再下一单", notes = "再下一单", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/addCartItemByOrder", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public synchronized ApiResponse<AddCartItemByOrderResponseBody> addCartItemByOrder(@RequestBody ApiRequest<AddCartItemByOrderRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<AddCartItemByOrderResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------OrderController addCartItemByOrder Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            AddCartItemByOrderResponseBody responseBody = new AddCartItemByOrderResponseBody();

            shopCartApiTools.handleAddCartItemByOrder(responseBody,apiRequest.getBody(),request);

            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId(), "加入购物车成功"));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new AddCartItemByOrderResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new AddCartItemByOrderResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------OrderController addCartItemByOrder End---------------");
        }
        return apiResponse;
    }

    /**
     * 检查库存
     */
    @ApiOperation(value = "检查库存", notes = "检查库存", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/checkInventory", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public synchronized ApiResponse<CheckInventoryResponseBody> checkInventory(@RequestBody ApiRequest<CheckInventoryRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<CheckInventoryResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------OrderController checkInventory Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            CheckInventoryResponseBody responseBody = new CheckInventoryResponseBody();
            shopPlaceOrderApiTools.handleCheckInventory(responseBody,apiRequest.getBody(),request);
            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new CheckInventoryResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new CheckInventoryResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------OrderController checkInventory End---------------");
        }
        return apiResponse;
    }

    /**
     * 购物车中购买
     */
    @ApiOperation(value = "购物车中购买", notes = "购物车中购买", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/placeOrder", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public synchronized ApiResponse<PlaceOrderResponseBody> placeOrder(@RequestBody ApiRequest<PlaceOrderRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<PlaceOrderResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------OrderController placeOrder Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            PlaceOrderResponseBody responseBody = new PlaceOrderResponseBody();
            shopPlaceOrderApiTools.handlePlaceOrder(responseBody,apiRequest.getBody(),request);

            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new PlaceOrderResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new PlaceOrderResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------OrderController placeOrder End---------------");
        }
        return apiResponse;
    }

    /**
     * 设置订单备注
     */
    @ApiOperation(value = "设置订单备注", notes = "设置订单备注", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/setOrderNote", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<SetOrderNoteResponseBody> setOrderNote(@RequestBody ApiRequest<SetOrderNoteRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<SetOrderNoteResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------OrderController setOrderNote Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            SetOrderNoteResponseBody responseBody = new SetOrderNoteResponseBody();
            shopPlaceOrderApiTools.handleSetOrderNote(responseBody,apiRequest.getBody(),request);

            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new SetOrderNoteResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new SetOrderNoteResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------OrderController setOrderNote End---------------");
        }
        return apiResponse;
    }

    /**
     * 商品详情页中立即购买
     */
    @ApiOperation(value = "商品详情页中立即购买", notes = "商品详情页中立即购买", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/placeOrderBuyNow", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public  ApiResponse<PlaceOrderResponseBody> placeOrderBuyNow(@RequestBody ApiRequest<PlaceOrderBuyNowRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<PlaceOrderResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------OrderController placeOrder Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            PlaceOrderResponseBody responseBody = new PlaceOrderResponseBody();
            shopPlaceOrderApiTools.handlePlaceOrderBuyNow(responseBody,apiRequest.getBody(),request);

            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new PlaceOrderResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new PlaceOrderResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------OrderController placeOrder End---------------");
        }
        return apiResponse;
    }

    /**
     * 提交订单
     */
    @ApiOperation(value = "提交订单", notes = "提交订单", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/submitOrder", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<SubmitOrderResponseBody> submitOrder(@RequestBody ApiRequest<SubmitOrderRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<SubmitOrderResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------OrderController submitOrder Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            SubmitOrderResponseBody responseBody = new SubmitOrderResponseBody();
            shopPlaceOrderApiTools.handleSubmitOrder(responseBody,apiRequest.getBody(),request);
            //7.将该body以会员ID为key给存进缓存中
            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new SubmitOrderResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new SubmitOrderResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------OrderController submitOrder End---------------");
        }
        return apiResponse;
    }

    /**
     * 获取支付方式
     */
    @ApiOperation(value = "获取支付方式", notes = "获取支付方式", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/getPayType", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<GetPayTypeResponseBody> getPayType(@RequestBody ApiRequest<GetPayTypeRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<GetPayTypeResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------OrderController getPayType Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            GetPayTypeResponseBody responseBody = new GetPayTypeResponseBody();
            shopPayTools.handleGetPayType(responseBody,apiRequest.getBody(),request);
            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new GetPayTypeResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new GetPayTypeResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------OrderController getPayType End---------------");
        }
        return apiResponse;
    }

    /**
     * 支付
     */
    @ApiOperation(value = "支付", notes = "支付", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/payOrder", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<PayOrderResponseBody> payOrder(@RequestBody ApiRequest<PayOrderRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<PayOrderResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------OrderController payOrder Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            PayOrderResponseBody responseBody = new PayOrderResponseBody();
            shopPayTools.handlePayOrder(responseBody,apiRequest.getBody(),request);
            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new PayOrderResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new PayOrderResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------OrderController payOrder End---------------");
        }
        return apiResponse;
    }

    /**
     * 支付状态查询
     */
    @ApiOperation(value = "支付状态查询", notes = "支付状态查询", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/queryOrder", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<QueryOrderResponseBody> queryOrder(@RequestBody ApiRequest<QueryOrderRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<QueryOrderResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------OrderController queryOrder Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            QueryOrderResponseBody responseBody = new QueryOrderResponseBody();
            shopPayTools.handleQueryOrder(responseBody,apiRequest.getBody(),request);
            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new QueryOrderResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new QueryOrderResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------OrderController queryOrder End---------------");
        }
        return apiResponse;
    }

    /**
     * 支付
     */
    @ApiOperation(value = "获取订单状态", notes = "获取订单状态", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/getOrderStatus", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<GetOrderStatusResponseBody> getOrderStatus(@RequestBody ApiRequest<GetOrderStatusRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<GetOrderStatusResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------OrderController getOrderStatus Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            GetOrderStatusResponseBody responseBody = new GetOrderStatusResponseBody();
            shopOrderApiTools.handleGetOrderStatus(responseBody,apiRequest.getBody(),request);
            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new GetOrderStatusResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new GetOrderStatusResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------OrderController getOrderStatus End---------------");
        }
        return apiResponse;
    }

    /**
     * 取消订单
     */
    @ApiOperation(value = "取消订单", notes = "取消订单", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/cancelOrder", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public synchronized ApiResponse<CancelOrderResponseBody> cancelOrder(@RequestBody ApiRequest<CancelOrderRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<CancelOrderResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------OrderController cancelOrder Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            CancelOrderResponseBody responseBody = new CancelOrderResponseBody();
            shopOrderApiTools.handleCancelOrder(responseBody,apiRequest.getBody(),request);
            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new CancelOrderResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new CancelOrderResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------OrderController cancelOrder End---------------");
        }
        return apiResponse;
    }

    /**
     * 确认订单
     */
    @ApiOperation(value = "确认订单", notes = "确认订单", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/confirmOrder", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<ConfirmOrderResponseBody> confirmOrder(@RequestBody ApiRequest<ConfirmOrderRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<ConfirmOrderResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------OrderController confirmOrder Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            ConfirmOrderResponseBody responseBody = new ConfirmOrderResponseBody();
            shopOrderApiTools.handleConfirmOrder(responseBody,apiRequest.getBody(),request);
            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new ConfirmOrderResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new ConfirmOrderResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------OrderController confirmOrder End---------------");
        }
        return apiResponse;
    }

    /**
     * 获取各状态订单数量
     */
    @ApiOperation(value = "获取各状态订单数量", notes = "获取各状态订单数量", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/getOrderStatusNumByMember", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<GetOrderStatusNumByMemberResponseBody> getOrderStatusNumByMember(@RequestBody ApiRequest<GetOrderStatusNumByMemberRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<GetOrderStatusNumByMemberResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------OrderController getOrderStatusNumByMember Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            GetOrderStatusNumByMemberResponseBody responseBody = new GetOrderStatusNumByMemberResponseBody();

            shopOrderApiTools.handleGetOrderStatusNumByMember(responseBody,apiRequest.getBody(),request);
            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new GetOrderStatusNumByMemberResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new GetOrderStatusNumByMemberResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------OrderController getOrderStatusNumByMember End---------------");
        }
        return apiResponse;
    }

    /**
     * elPayCallBack
     */
    @ApiOperation(value = "elPayCallBack", notes = "elPayCallBack", httpMethod = "POST", consumes = MediaType.ALL_VALUE, produces = MediaType.ALL_VALUE)
    @RequestMapping(value = "/elPayCallBack", method = RequestMethod.POST, consumes = MediaType.ALL_VALUE, produces = MediaType.ALL_VALUE)
    public synchronized void elPayCallBack(ElPayCallBackRequestBody requestBody, HttpServletRequest request) {
        ApiResponse<ElPayCallBackResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------OrderController elPayCallBack Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(requestBody));
            if ("00".equals(requestBody.getRespCode())) {
                ShopOrder shopOrder = shopOrderService.getOneByChannelOrderNo(requestBody.getPaymentId());
                shopOrder.setIsPayAtTheStore(IsPayAtTheStoreEnum.N.getCode());
                shopOrder.setPayType(PayTypeEnum.EASYLINK.getCode());
                this.payBackendHandler.handle(shopOrder);
            }
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------OrderController elPayCallBack End---------------");
        }
    }


    /**
     * elPayCallBack
     */
    @ApiOperation(value = "elPayFrontend", notes = "elPayFrontend", httpMethod = "POST", consumes = MediaType.ALL_VALUE, produces = MediaType.ALL_VALUE)
    @RequestMapping(value = "/elPayFrontend", method = RequestMethod.POST, consumes = MediaType.ALL_VALUE, produces = MediaType.ALL_VALUE)
    public void elPayFrontend(ElPayFrontendRequest elPayFrontendRequest, HttpServletRequest request, HttpServletResponse response) {
        ApiResponse<ElPayCallBackResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------OrderController elPayFrontend Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(elPayFrontendRequest));
            String url = sysConfigService.getConfigValueByConfigKey("easyLink.pay.finish.h5.url");
            if ("00".equals(elPayFrontendRequest.getRespCode())) {
                ShopOrder order = shopOrderService.getOneByChannelOrderNo(elPayFrontendRequest.getPaymentId());
                if("1".equals(elPayFrontendRequest.getStatus())){
                    if(order.getStatus().equals(OrderStatusEnum.CANCEL.getCode())){
                        //订单超时
                        url += "/#/payFail?type=2&orderSn="+order.getOrderSn();
                    }else {
                        url += "/#/paySuccess";
                    }
                }else if ("0".equals(elPayFrontendRequest.getStatus()) || "3".equals(elPayFrontendRequest.getStatus())){
                    //支付处理中
                    url += "/#/payFail?type=1";
                }else {
                    url += "/#/payFail?type=0";
                }
            }else {
                url += "/#/payFail?type=0";
            }
            logger.info("------url------"+url);
            response.setContentType("text/html;charset=utf-8");
            response.sendRedirect(url);
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------OrderController elPayFrontend End---------------");
        }
    }


    /**
     * 好易联网关前台 callback
     * elmallPayCallBack
     */
    @ApiOperation(value = "elmallPayCallBack", notes = "elmallPayCallBack", httpMethod = "POST", consumes = MediaType.ALL_VALUE, produces = MediaType.ALL_VALUE)
    @RequestMapping(value = "/elmallPayCallBack", method = RequestMethod.POST, consumes = MediaType.ALL_VALUE, produces = MediaType.ALL_VALUE)
    public synchronized void elmallPayCallBack(ElmallPayCallBackRequestBody requestBody, HttpServletRequest request) {
        ApiResponse<ElPayCallBackResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------OrderController elmallPayCallBack Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(requestBody));
            if ("00".equals(requestBody.getRespCode())
                    && EasylinkMallPaymentStatus.SUCCESS.getCode().equals(requestBody.getPaymentResult())) {
                ShopOrder shopOrder = shopOrderService.getShopOrderByOutOrderId(requestBody.getOrderNumber());
                shopOrder.setIsPayAtTheStore(IsPayAtTheStoreEnum.N.getCode());
                shopOrder.setPayType(PayTypeEnum.EASYLINK.getCode());
                this.payBackendHandler.handle(shopOrder);
            }
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------OrderController elmallPayCallBack End---------------");
        }
    }


    /**
     * 好易联网关前台 frontend back
     * elmallPayFrontend
     */
    @ApiOperation(value = "elmallPayFrontend", notes = "elPayFrontend", httpMethod = "POST", consumes = MediaType.ALL_VALUE, produces = MediaType.ALL_VALUE)
    @RequestMapping(value = "/elmallPayFrontend", method = RequestMethod.POST, consumes = MediaType.ALL_VALUE, produces = MediaType.ALL_VALUE)
    public void elmallPayFrontend(ElmallPayFrontendRequest elmallPayFrontendRequest, HttpServletRequest request, HttpServletResponse response) {
        ApiResponse<ElPayCallBackResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------OrderController elmallPayFrontend Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(elmallPayFrontendRequest));
            String url = sysConfigService.getConfigValueByConfigKey("easylinkmall.pay.finish.h5.url");
            if ("00".equals(elmallPayFrontendRequest.getRespCode()) && EasylinkMallPaymentStatus.SUCCESS.getCode().equals(elmallPayFrontendRequest.getPaymentResult())) {
                ShopOrder order = shopOrderService.getShopOrderByOutOrderId(elmallPayFrontendRequest.getOrderNumber());
                if(order.getStatus().equals(OrderStatusEnum.CANCEL.getCode())){
                    url += "/#/payFail?type=2&orderSn="+order.getOrderSn();
                }else {
                    url += "/#/paySuccess";
                }
            }else {
                url += "/#/payFail?type=0";
            }
            logger.info("------url------"+url);
            response.setContentType("text/html;charset=utf-8");
            response.sendRedirect(url);
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------OrderController elmallPayFrontend End---------------");
        }
    }


    /**
     * 好易联网关前台 退款 callback
     * elmallPayFrontend
     */
    @ApiOperation(value = "elmallRefundCallback", notes = "elPayFrontend", httpMethod = "POST", consumes = MediaType.ALL_VALUE, produces = MediaType.ALL_VALUE)
    @RequestMapping(value = "/elmallRefundCallback", method = RequestMethod.POST, consumes = MediaType.ALL_VALUE, produces = MediaType.ALL_VALUE)
    public void elmallRefundCallback(HttpServletRequest request, HttpServletResponse response) {

        try {
            logger.info("---------------OrderController elmallRefundCallback Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(request.getParameterMap()));

        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
        } finally {

            logger.info("---------------OrderController elmallRefundCallback End---------------");
        }
    }

    /**
     * 修改订单信息
     */
    @ApiOperation(value = "修改订单信息", notes = "修改订单信息", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/updateOrder", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<UpdateOrderResponseBody> updateOrder(@RequestBody ApiRequest<UpdateOrderRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<UpdateOrderResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------ReceiveAddressController updateOrder Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));
            UpdateOrderResponseBody responseBody = new UpdateOrderResponseBody();
            shopOrderApiTools.handleUpdateOrder(responseBody,apiRequest.getBody(),request);

            //6.设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);

        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new UpdateOrderResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new UpdateOrderResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------ReceiveAddressController updateOrder End---------------");
        }
        return apiResponse;
    }

    /**
     * 是否开启积分抵扣
     */
    @ApiOperation(value = "是否开启积分抵扣", notes = "是否开启积分抵扣", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/setIntegral", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<SetIntegralResponseBody> setIntegral(@RequestBody ApiRequest<SetIntegralRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<SetIntegralResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------OrderController setIntegral Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            SetIntegralResponseBody responseBody = new SetIntegralResponseBody();
            shopPlaceOrderApiTools.handleSetIntegral(responseBody,apiRequest.getBody(),request);
            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new SetIntegralResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new SetIntegralResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------OrderController setIntegral End---------------");
        }
        return apiResponse;
    }

    /**
     * 提交订单校验具体仓库库存
     */
    @ApiOperation(value = "提交订单具体仓库存校验", notes = "提交订单具体仓库存校验", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/checkWarehouseInventory", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<CheckInventoryResponseBody> checkWarehouseInventory(@RequestBody ApiRequest<CheckInventoryRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<CheckInventoryResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------OrderController checkWarehouseInventory Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            CheckInventoryResponseBody responseBody = new CheckInventoryResponseBody();
            shopPlaceOrderApiTools.handleCheckWarehouseInventory(responseBody,apiRequest.getBody(),request);
            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new CheckInventoryResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new CheckInventoryResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------OrderController checkWarehouseInventory End---------------");
        }
        return apiResponse;
    }

    /**
     * 物流信息
     */
    @ApiOperation(value = "物流信息", notes = "物流信息", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/orderFollow", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<OrderFollowResponseBody> orderFollow(@RequestBody ApiRequest<OrderFollowRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<OrderFollowResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------OrderController orderFollow Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            OrderFollowResponseBody responseBody = new OrderFollowResponseBody();
            shopOrderApiTools.handleOrderFollow(responseBody,apiRequest.getBody(),request);
            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new OrderFollowResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new OrderFollowResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------OrderController orderFollow End---------------");
        }
        return apiResponse;
    }

    /**
     * 上传凭证
     */
    @ApiOperation(value = "上传凭证", notes = "上传凭证", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/uploadCertificate", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<UploadCertificateResponseBody> uploadCertificate(@RequestBody ApiRequest<UploadCertificateRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<UploadCertificateResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------OrderController uploadCertificate Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            UploadCertificateResponseBody responseBody = new UploadCertificateResponseBody();
            shopOrderApiTools.handleUploadCertificate(responseBody,apiRequest.getBody(),request);
            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new UploadCertificateResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new UploadCertificateResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------OrderController uploadCertificate End---------------");
        }
        return apiResponse;
    }

    /**
     * 上传凭证
     */
    @ApiOperation(value = "获取上传凭证信息", notes = "获取上传凭证信息", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/getCertificate", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<GetCertificateResponseBody> getCertificate(@RequestBody ApiRequest<GetCertificateRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<GetCertificateResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------OrderController getCertificate Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            GetCertificateResponseBody responseBody = new GetCertificateResponseBody();
            shopOrderApiTools.handleGetCertificate(responseBody,apiRequest.getBody(),request);
            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new GetCertificateResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new GetCertificateResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------OrderController getCertificate End---------------");
        }
        return apiResponse;
    }

    /**
     * 获取打包图片信息
     */
    @ApiOperation(value = "获取打包图片信息", notes = "获取打包图片信息", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/getWayBillInfo", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<GetWayBillResponseBody> getWayBillInfo(@RequestBody ApiRequest<OrderFollowRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<GetWayBillResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------OrderController getCertificate Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            GetWayBillResponseBody responseBody = new GetWayBillResponseBody();
            shopOrderApiTools.handleGetWayBillInfo(responseBody,apiRequest.getBody(),request);
            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new GetWayBillResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new GetWayBillResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------OrderController getCertificate End---------------");
        }
        return apiResponse;
    }

    /**
     * 修改订单手续费
     */
    @ApiOperation(value = "修改订单手续费", notes = "修改订单手续费", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/updateOrderChargeAmount", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<UpdateOrderResponseBody> updateOrderChargeAmount(@RequestBody ApiRequest<UpdateOrderRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<UpdateOrderResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------OrderController updateOrderChargeAmount Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));
            UpdateOrderResponseBody responseBody = new UpdateOrderResponseBody();
            shopOrderApiTools.handleUpdateOrderChargeAmount(responseBody,apiRequest.getBody(),request);

            //6.设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);

        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new UpdateOrderResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new UpdateOrderResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------OrderController updateOrderChargeAmount End---------------");
        }
        return apiResponse;
    }

}
