package com.ruoyi.foreign.api.controller;


import com.alibaba.fastjson.JSON;
import com.github.xiaoymin.knife4j.annotations.ApiSort;
import com.ruoyi.foreign.api.tools.ShopForeignApiTools;
import com.ruoyi.model.api.v1.Head;
import com.ruoyi.model.api.v1.request.ApiAuthForeignRequest;
import com.ruoyi.model.api.v1.request.body.foreign.ForeignApproveDistributorRequestBody;
import com.ruoyi.model.api.v1.request.body.foreign.ForeignEditDistributorRequestBody;
import com.ruoyi.model.api.v1.request.body.foreign.ForeignSaveDistributorRequestBody;
import com.ruoyi.model.api.v1.response.ApiResponse;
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
@Api("分销商相关接口")
@ApiSort(2)
@RestController
@RequestMapping("/distributor")
public class DistributorController extends BaseController {
    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private final ShopForeignApiTools shopForeignApiTools;

    /**
     * 新增分销商
     */
    @ApiOperation(value = "新增分销商", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/save", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public synchronized ApiResponse<ForeignResponseBody> save(@RequestBody ApiAuthForeignRequest<ForeignSaveDistributorRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<ForeignResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------DistributorController save Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            ForeignResponseBody responseBody = new ForeignResponseBody();
            // 1. 检查参数合法性
            this.checkParams(apiRequest);
            // 2. 检验签名合法性
            shopForeignApiTools.checkSignature(apiRequest);

            // 3. 处理数据
            shopForeignApiTools.handleSaveDistributor(apiRequest);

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
            logger.info("---------------DistributorController save End---------------");
        }
        return apiResponse;
    }

    @ApiOperation(value = "修改分销商", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/edit", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public synchronized ApiResponse<ForeignResponseBody> edit(@RequestBody ApiAuthForeignRequest<ForeignEditDistributorRequestBody> apiRequest, HttpServletRequest request) {

        ApiResponse<ForeignResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------DistributorController edit Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            ForeignResponseBody responseBody = new ForeignResponseBody();
            // 1. 检查参数合法性
            this.checkParams(apiRequest);
            // 2. 检验签名合法性
            shopForeignApiTools.checkSignature(apiRequest);

            // 3. 处理数据
            shopForeignApiTools.handleEditDistributor(apiRequest);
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
            logger.info("---------------DistributorController edit End---------------");
        }
        return apiResponse;
    }

    @ApiOperation(value = "审批分销商", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/approve", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public synchronized ApiResponse<ForeignResponseBody> approve(@RequestBody ApiAuthForeignRequest<ForeignApproveDistributorRequestBody> apiRequest, HttpServletRequest request) {

        ApiResponse<ForeignResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------DistributorController approve Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            ForeignResponseBody responseBody = new ForeignResponseBody();
            // 1. 检查参数合法性
            this.checkParams(apiRequest);
            // 2. 检验签名合法性
            shopForeignApiTools.checkSignature(apiRequest);

            // 3. 处理数据
            shopForeignApiTools.handleApproveDistributor(apiRequest);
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
            logger.info("---------------DistributorController approve End---------------");
        }
        return apiResponse;
    }

    @ApiOperation(value = "改变分销商状态", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/changeStatus", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public synchronized ApiResponse<ForeignResponseBody> changeDistributorStatus(@RequestBody ApiAuthForeignRequest<ForeignEditDistributorRequestBody> apiRequest, HttpServletRequest request) {

        ApiResponse<ForeignResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------DistributorController changeDistributorStatus Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            ForeignResponseBody responseBody = new ForeignResponseBody();
            // 1. 检查参数合法性
            this.checkParams(apiRequest);
            // 2. 检验签名合法性
            shopForeignApiTools.checkSignature(apiRequest);

            // 3. 处理数据
            shopForeignApiTools.changeDistributorStatus(apiRequest);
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
            logger.info("---------------DistributorController changeDistributorStatus End---------------");
        }
        return apiResponse;
    }


}
