package com.ruoyi.foreign.api.controller;


import com.alibaba.fastjson.JSON;
import com.github.xiaoymin.knife4j.annotations.ApiSort;
import com.ruoyi.foreign.api.tools.ShopForeignApiTools;
import com.ruoyi.model.api.v1.Head;
import com.ruoyi.model.api.v1.request.ApiAuthForeignRequest;
import com.ruoyi.model.api.v1.request.body.foreign.*;
import com.ruoyi.model.api.v1.response.ApiResponse;
import com.ruoyi.model.api.v1.response.body.foreign.ForeignGetB2bStockOutRfidResponseBody;
import com.ruoyi.model.api.v1.response.body.foreign.ForeignGetB2bStockOutStatusResponseBody;
import com.ruoyi.model.api.v1.response.body.foreign.ForeignResponseBody;
import com.ruoyi.model.exception.ApiException;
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
 * 对外接口
 *
 * @author haojun.wu
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Api("内部销售单相关接口")
@ApiSort(3)
@RestController
@RequestMapping("/innerSale")
public class InnerSaleOrderController extends BaseController {
    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private final ShopForeignApiTools shopForeignApiTools;

    /**
     * 更新内部销售单进仓状态
     */
    @ApiOperation(value = "更新内部销售单进仓状态", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/updateStockInStatus", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public synchronized ApiResponse<ForeignResponseBody> updateStockInStatus(@RequestBody ApiAuthForeignRequest<ForeignUpdateStockInStatusRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<ForeignResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------InnerSaleOrderController updateStockInStatus Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            ForeignResponseBody responseBody = new ForeignResponseBody();
            // 1. 检查参数合法性
            this.checkParams(apiRequest);
            // 2. 检验签名合法性
            shopForeignApiTools.checkSignature(apiRequest);

            // 3. 处理数据
            shopForeignApiTools.handleUpdateB2bStockInStatus(apiRequest.getBody());

            // 5. 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new ForeignResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new ForeignResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------InnerSaleOrderController updateStockInStatus End---------------");
        }
        return apiResponse;
    }

    /**
     * 更新内部销售单订单状态
     */
    @ApiOperation(value = "更新内部销售单订单状态", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/updateStatus", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public synchronized ApiResponse<ForeignResponseBody> updateStatus(@RequestBody ApiAuthForeignRequest<ForeignUpdateB2bStatusRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<ForeignResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------InnerSaleOrderController updateStatus Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            ForeignResponseBody responseBody = new ForeignResponseBody();
            // 1. 检查参数合法性
            this.checkParams(apiRequest);
            // 2. 检验签名合法性
            shopForeignApiTools.checkSignature(apiRequest);

            // 3. 处理数据
            shopForeignApiTools.handleUpdateB2bOrderStatus(apiRequest.getBody());

            // 5. 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new ForeignResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new ForeignResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------InnerSaleOrderController updateStatus End---------------");
        }
        return apiResponse;
    }

    /**
     * 审批内部销售单时新增内部销售采购单
     */
    @ApiOperation(value = "审批内部销售单时新增内部销售采购单", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/addPurchase", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public synchronized ApiResponse<ForeignResponseBody> addPurchase(@RequestBody ApiAuthForeignRequest<ForeignSavePurchaseRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<ForeignResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------InnerSaleOrderController addPurchase Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            ForeignResponseBody responseBody = new ForeignResponseBody();
            // 1. 检查参数合法性
            this.checkParams(apiRequest);
            // 2. 检验签名合法性
            shopForeignApiTools.checkSignature(apiRequest);

            // 3. 处理数据
            shopForeignApiTools.handleSavePurchase(apiRequest);

            // 5. 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new ForeignResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new ForeignResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------InnerSaleOrderController addPurchase End---------------");
        }
        return apiResponse;
    }

    /**
     * 审批内部采购单时判断该内部销售单是否已出仓
     */
    @ApiOperation(value = "审批内部采购单时判断该内部销售单是否已出仓", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/checkStockOutStatus", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public synchronized ApiResponse<ForeignGetB2bStockOutStatusResponseBody> checkStockOutStatus(@RequestBody ApiAuthForeignRequest<ForeignGetB2bStockOutStatusRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<ForeignGetB2bStockOutStatusResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------InnerSaleOrderController checkStockOutStatus Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            ForeignGetB2bStockOutStatusResponseBody responseBody = new ForeignGetB2bStockOutStatusResponseBody();
            // 1. 检查参数合法性
            this.checkParams(apiRequest);
            // 2. 检验签名合法性
            shopForeignApiTools.checkSignature(apiRequest);

            // 3. 处理数据
            shopForeignApiTools.handleB2bCheckStatus(apiRequest, responseBody);

            // 5. 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new ForeignGetB2bStockOutStatusResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new ForeignGetB2bStockOutStatusResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------InnerSaleOrderController checkStockOutStatus End---------------");
        }
        return apiResponse;
    }

    /**
     * 内部采购进仓时拿回内部销售出仓的RFID列表
     */
    @ApiOperation(value = "内部采购进仓时拿回内部销售出仓的RFID列表", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/getStockOutRfids", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public synchronized ApiResponse<ForeignGetB2bStockOutRfidResponseBody> getStockOutRfids(@RequestBody ApiAuthForeignRequest<ForeignGetB2bStockOutRfidRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<ForeignGetB2bStockOutRfidResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------InnerSaleOrderController getStockOutRfids Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            ForeignGetB2bStockOutRfidResponseBody responseBody = new ForeignGetB2bStockOutRfidResponseBody();
            // 1. 检查参数合法性
            this.checkParams(apiRequest);
            // 2. 检验签名合法性
            shopForeignApiTools.checkSignature(apiRequest);

            // 3. 处理数据
            shopForeignApiTools.handleGetStockOutRfids(apiRequest, responseBody);

            // 5. 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new ForeignGetB2bStockOutRfidResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new ForeignGetB2bStockOutRfidResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------InnerSaleOrderController getStockOutRfids End---------------");
        }
        return apiResponse;
    }
}
