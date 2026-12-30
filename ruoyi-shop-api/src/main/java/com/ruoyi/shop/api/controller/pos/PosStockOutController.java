package com.ruoyi.shop.api.controller.pos;

import com.alibaba.fastjson.JSON;
import com.github.xiaoymin.knife4j.annotations.ApiSort;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.core.redis.CacheUtil;
import com.ruoyi.erp.common.constant.CacheKeyConstant;
import com.ruoyi.model.api.v1.Head;
import com.ruoyi.model.api.v1.request.ApiRequest;
import com.ruoyi.model.api.v1.response.ApiResponse;
import com.ruoyi.model.exception.ApiException;
import com.ruoyi.model.exception.PosApiErrorCode;
import com.ruoyi.pos.model.StockOutPosModel;
import com.ruoyi.pos.model.request.StockOutDoStockOutRequestBody;
import com.ruoyi.pos.model.request.StockOutGetDetailRequestBody;
import com.ruoyi.pos.model.request.StockOutGetListRequestBody;
import com.ruoyi.pos.model.response.StockOutDoStockOutResponseBody;
import com.ruoyi.pos.model.response.StockOutGetDetailResponseBody;
import com.ruoyi.pos.model.response.StockOutGetListResponseBody;
import com.ruoyi.pos.tools.PosStockOutTools;
import com.ruoyi.shop.api.controller.BaseController;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 出仓单相关 接口
 *
 * @author zhengyu
 */
@Api("StockOut POS接口")
@ApiSort(1)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/pos/stockOut")
public class PosStockOutController extends BaseController {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private final PosStockOutTools posStockOutTools;


    /**
     * 获取出仓单列表
     */
    @ApiOperation(value = "获取出仓单列表", notes = "获取出仓单列表", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/getList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<StockOutGetListResponseBody> getList(@RequestBody ApiRequest<StockOutGetListRequestBody> apiRequest) {
        ApiResponse<StockOutGetListResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------PosStockOutController getList Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            StockOutGetListResponseBody responseBody = new StockOutGetListResponseBody();

            // 1. 检查参数合法性
            this.checkParams(apiRequest);

            TableDataInfo result =  posStockOutTools.query(apiRequest.getBody());
            responseBody.setTotal(result.getTotal());
            responseBody.setStockOutList((List<StockOutPosModel>)result.getRows());
            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new StockOutGetListResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new StockOutGetListResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------PosStockOutController getList End---------------");
        }
        return apiResponse;
    }



    /**
     * 获取出仓单详情
     */
    @ApiOperation(value = "获取出仓单详情", notes = "获取出仓单详情", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/getDetail", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<StockOutGetDetailResponseBody> getDetail(@RequestBody ApiRequest<StockOutGetDetailRequestBody> apiRequest) {
        ApiResponse<StockOutGetDetailResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------PosStockOutController getDetail Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            StockOutGetDetailResponseBody responseBody;

            // 1. 检查参数合法性
            this.checkParams(apiRequest);
            responseBody = posStockOutTools.getDetail(apiRequest.getBody().getStockOutId());

            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new StockOutGetDetailResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new StockOutGetDetailResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------PosStockOutController getDetail End---------------");
        }
        return apiResponse;
    }

    /**
     * 出仓
     */
    @ApiOperation(value = "出仓", notes = "出仓", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/doStockOut", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<StockOutDoStockOutResponseBody> doStockOut(@RequestBody ApiRequest<StockOutDoStockOutRequestBody> apiRequest) {
        ApiResponse<StockOutDoStockOutResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------PosStockOutController doStockOut Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            StockOutDoStockOutResponseBody responseBody;

            // 1. 检查参数合法性
            this.checkParams(apiRequest);

            String key = CacheKeyConstant.WAREHOUSE_PRODUCT_UPDATE;
            try {
                CacheUtil.getLock(key);
                logger.info("====doStockOut Lock:" + key);

                String key1 = CacheKeyConstant.STOCK_LOCK;
                try {
                    CacheUtil.getLock(key1);
                    logger.info("====doStockOut2 Lock:" + key1);

                    responseBody = posStockOutTools.doStockOut(apiRequest.getBody(), null);

                } finally {
                    CacheUtil.unlock(key1);
                    logger.info("====doStockOut2 Unlock:" + key1);
                }

            } finally {
                CacheUtil.unlock(key);
                logger.info("====doStockOut Unlock:" + key);
            }

            // 如果有不匹配的RFID记录则返回5002响应码，表示上送的RFID列表中有不匹配的RFID
            if (!CollectionUtils.isEmpty(responseBody.getInvalidRfidModelList())) {
            	apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), PosApiErrorCode.CODE_0010.getCode(), PosApiErrorCode.CODE_0010.getMessage()));
                apiResponse.setBody(responseBody);
                return apiResponse;
            }

            // 成功 设置客户端响应信息
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), PosApiErrorCode.CODE_0000.getCode(), PosApiErrorCode.CODE_0000.getMessage()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new StockOutDoStockOutResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new StockOutDoStockOutResponseBody());
            return apiResponse;
        }  finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------PosStockOutController doStockOut End---------------");
        }
        return apiResponse;
    }
}
