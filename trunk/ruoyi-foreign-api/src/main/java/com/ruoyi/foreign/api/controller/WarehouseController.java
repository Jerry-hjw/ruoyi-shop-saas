package com.ruoyi.foreign.api.controller;


import com.alibaba.fastjson.JSON;
import com.github.xiaoymin.knife4j.annotations.ApiSort;
import com.ruoyi.foreign.api.tools.ShopForeignApiTools;
import com.ruoyi.model.api.v1.Head;
import com.ruoyi.model.api.v1.request.ApiAuthForeignRequest;
import com.ruoyi.model.api.v1.request.body.foreign.ForeignGetErpWarehouseRequestBody;
import com.ruoyi.model.api.v1.request.body.foreign.ForeignGetWarehouseListRequestBody;
import com.ruoyi.model.api.v1.response.ApiResponse;
import com.ruoyi.model.api.v1.response.body.foreign.ForeignGetWarehouseDetailResponseBody;
import com.ruoyi.model.api.v1.response.body.foreign.ForeignGetWarehouseListResponseBody;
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
@Api("对外接口")
@ApiSort(20)
@RestController
@RequestMapping("/warehouse")
public class WarehouseController extends BaseController {
    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private final ShopForeignApiTools shopForeignApiTools;

    /**
     * 读取仓库列表
     */
    @ApiOperation(value = "读取仓库列表", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/getWarehouseList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public synchronized ApiResponse<ForeignGetWarehouseListResponseBody> getWarehouseList(@RequestBody ApiAuthForeignRequest<ForeignGetWarehouseListRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<ForeignGetWarehouseListResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------WarehouseController getWarehouseList Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            ForeignGetWarehouseListResponseBody responseBody = new ForeignGetWarehouseListResponseBody();
            // 1. 检查参数合法性
            this.checkParams(apiRequest);
            // 2. 检验签名合法性
            shopForeignApiTools.checkSignature(apiRequest);

            // 3. 处理数据
            shopForeignApiTools.handleGetWarehouseList(responseBody, apiRequest);

            // 5. 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new ForeignGetWarehouseListResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new ForeignGetWarehouseListResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------WarehouseController getWarehouseList End---------------");
        }
        return apiResponse;
    }

    /**
     * 通过code获取仓库，新增和修改仓库时用到，判断code是否重复
     */
    @ApiOperation(value = "通过code获取仓库，新增和修改仓库时用到，判断code是否重复", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/getErpWarehouse", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public synchronized ApiResponse<ForeignGetWarehouseDetailResponseBody> getErpWarehouse(@RequestBody ApiAuthForeignRequest<ForeignGetErpWarehouseRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<ForeignGetWarehouseDetailResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------WarehouseController getErpWarehouse Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            ForeignGetWarehouseDetailResponseBody responseBody = new ForeignGetWarehouseDetailResponseBody();
            // 1. 检查参数合法性
            this.checkParams(apiRequest);
            // 2. 检验签名合法性
            shopForeignApiTools.checkSignature(apiRequest);

            // 3. 处理数据
            shopForeignApiTools.handleGetWarehouse(responseBody, apiRequest);

            // 5. 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new ForeignGetWarehouseDetailResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new ForeignGetWarehouseDetailResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------WarehouseController getErpWarehouse End---------------");
        }
        return apiResponse;
    }
}
