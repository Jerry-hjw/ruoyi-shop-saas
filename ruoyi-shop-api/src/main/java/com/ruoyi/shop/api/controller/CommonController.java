package com.ruoyi.shop.api.controller;


import com.alibaba.fastjson.JSON;
import com.github.xiaoymin.knife4j.annotations.ApiSort;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.model.api.v1.Head;
import com.ruoyi.model.api.v1.request.ApiRequest;
import com.ruoyi.model.api.v1.response.ApiResponse;
import com.ruoyi.model.enums.LanguageEnum;
import com.ruoyi.model.exception.ApiErrorCode;
import com.ruoyi.model.exception.ApiException;
import com.ruoyi.shop.api.utils.EnumUtil;
import com.ruoyi.shop.common.enums.OrderStatusEnum;
import com.ruoyi.shop.model.api.request.body.GetContentRequestBody;
import com.ruoyi.shop.model.api.request.body.common.GetEnumRequestBody;
import com.ruoyi.shop.model.api.request.body.common.GetSysConfigRequestBody;
import com.ruoyi.shop.model.api.response.body.GetContentResponseBody;
import com.ruoyi.shop.model.api.response.body.common.GetEnumResponseBody;
import com.ruoyi.shop.model.api.response.body.common.GetSysConfigResponseBody;
import com.ruoyi.system.domain.SysConfig;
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
import java.text.MessageFormat;

/**
 * 资讯信息接口
 *
 * @author haojun.wu
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Api("资讯接口")
@ApiSort(6)
@RestController
@RequestMapping("/common")
public class CommonController extends BaseController{
    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private final ISysConfigService sysConfigService;

    /**
     * 通过该接口获取相关枚举
     */
    @ApiOperation(value = "通过该接口获取相关枚举", notes = "通过该接口获取相关枚举", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/getEnum", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<GetEnumResponseBody> getEnum(@RequestBody ApiRequest<GetEnumRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<GetEnumResponseBody> apiResponse = new ApiResponse<GetEnumResponseBody>();
        try {
            logger.info("---------------MoreController getContent Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            GetEnumResponseBody responseBody = new GetEnumResponseBody();
            // 1. 检查参数合法性
            this.checkParams(apiRequest);

            String enumName = apiRequest.getBody().getEnumName();
            responseBody.setGetEnumModelList(EnumUtil.getEnumModelList(enumName));
            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new GetEnumResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new GetEnumResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------MoreController getContent End---------------");
        }
        return apiResponse;
    }

    /**
     * 通过该接口获取相关枚举
     */
    @ApiOperation(value = "通过该接口获取相关系统配置项", notes = "通过该接口获取相关系统配置项", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/getSysConfig", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<GetSysConfigResponseBody> getSysConfig(@RequestBody ApiRequest<GetSysConfigRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<GetSysConfigResponseBody> apiResponse = new ApiResponse<GetSysConfigResponseBody>();
        try {
            logger.info("---------------MoreController getContent Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            GetSysConfigResponseBody responseBody = new GetSysConfigResponseBody();
            // 1. 检查参数合法性
            this.checkParams(apiRequest);

            String key = apiRequest.getBody().getKey();
            responseBody.setValue(sysConfigService.getConfigValueByConfigKey(key));
            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new GetSysConfigResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new GetSysConfigResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------MoreController getContent End---------------");
        }
        return apiResponse;
    }

    private String getContentByType(String contentType, String language) {
        if (StringUtils.isBlank(contentType)) {
            throw new ApiException(ApiErrorCode.CODE_01.getCode(), MessageFormat.format(ApiErrorCode.CODE_01.getMessage(), "content_type 不能为空"));
        }

        language = StringUtils.isBlank(language) ? LanguageEnum.CHINESE.getCode() : language;
        SysConfig sysConfig = this.sysConfigService.getByKeyAndLanguage(contentType, language);
        if (sysConfig == null) {
            throw new ApiException(ApiErrorCode.CODE_02.getCode(), MessageFormat.format(ApiErrorCode.CODE_02.getMessage(), "content_type", "無法根據 content_type 找到對應的 sysConfig"));
        }
        return sysConfig.getConfigValue();
    }
}
