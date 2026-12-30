package com.ruoyi.foreign.api.controller;

import com.alibaba.fastjson.JSON;
import com.github.xiaoymin.knife4j.annotations.ApiSort;
import com.ruoyi.foreign.api.tools.ShopForeignApiTools;
import com.ruoyi.model.api.v1.Head;
import com.ruoyi.model.api.v1.request.ApiAuthForeignRequest;
import com.ruoyi.model.api.v1.request.body.foreign.ForeignCodeOriginWineryRequestBody;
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
 * @description: 酒庄编码接口
 * @author: genlin.Li
 * @create: 2023-04-27 17:30
 **/
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Api("对外接口")
@ApiSort(20)
@RestController
@RequestMapping("/codeOriginWinery")
public class CodeOriginWineryController extends BaseController{

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private final ShopForeignApiTools shopForeignApiTools;


    /**
     * 新增酒庄编码
     */
    @ApiOperation(value = "酒庄编码", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/save", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public synchronized ApiResponse<ForeignResponseBody> saveOriginWinery(@RequestBody ApiAuthForeignRequest<ForeignCodeOriginWineryRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<ForeignResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------CodeOriginWineryController handleOriginWinery Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            ForeignResponseBody responseBody = new ForeignResponseBody();
            // 1. 检查参数合法性
            this.checkParams(apiRequest);
            // 2. 检验签名合法性
            shopForeignApiTools.checkSignature(apiRequest);

            // 3. 处理数据
            shopForeignApiTools.handleSaveCodeOriginWinery(apiRequest);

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
            logger.info("---------------ForeignController handleOriginWinery End---------------");
        }
        return apiResponse;
    }


    /**
     * 新增酒庄编码
     */
    @ApiOperation(value = "酒庄编码", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/edit", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public synchronized ApiResponse<ForeignResponseBody> editOriginWinery(@RequestBody ApiAuthForeignRequest<ForeignCodeOriginWineryRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<ForeignResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------CodeOriginWineryController handleOriginWinery Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            ForeignResponseBody responseBody = new ForeignResponseBody();
            // 1. 检查参数合法性
            this.checkParams(apiRequest);
            // 2. 检验签名合法性
            shopForeignApiTools.checkSignature(apiRequest);

            // 3. 处理数据
            shopForeignApiTools.handleUpdateCodeOriginWinery(apiRequest);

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
            logger.info("---------------ForeignController handleOriginWinery End---------------");
        }
        return apiResponse;
    }


}
