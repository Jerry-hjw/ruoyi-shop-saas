package com.ruoyi.foreign.api.controller;


import com.alibaba.fastjson.JSON;
import com.github.xiaoymin.knife4j.annotations.ApiSort;
import com.ruoyi.foreign.api.tools.ShopForeignApiTools;
import com.ruoyi.model.api.v1.Head;
import com.ruoyi.model.api.v1.request.ApiAuthForeignRequest;
import com.ruoyi.model.api.v1.request.body.foreign.ForeignSelectDictDataRequestBody;
import com.ruoyi.model.api.v1.response.ApiResponse;
import com.ruoyi.model.api.v1.response.body.foreign.ForeignResponseBody;
import com.ruoyi.model.api.v1.response.body.foreign.ForeignSelectDictDataResponseBody;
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
@RequestMapping("/systemDictData")
public class SystemDictDataController extends BaseController {
    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private final ShopForeignApiTools shopForeignApiTools;

    /**
     * 根据字典类型查询从库字典数据
     */
    @ApiOperation(value = "根据字典类型查询从库字典数据", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/selectDictDataByType", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public synchronized ApiResponse<ForeignSelectDictDataResponseBody> selectDictDataByType(@RequestBody ApiAuthForeignRequest<ForeignSelectDictDataRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<ForeignSelectDictDataResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------SystemDictDataController selectDictDataByType Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            ForeignSelectDictDataResponseBody responseBody = new ForeignSelectDictDataResponseBody();
            // 1. 检查参数合法性
            this.checkParams(apiRequest);
            // 2. 检验签名合法性
            shopForeignApiTools.checkSignature(apiRequest);

            // 3. 处理数据
            shopForeignApiTools.handleSelectDictData(responseBody, apiRequest);

            // 5. 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new ForeignSelectDictDataResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new ForeignSelectDictDataResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------SystemDictDataController selectDictDataByType End---------------");
        }
        return apiResponse;
    }
}
