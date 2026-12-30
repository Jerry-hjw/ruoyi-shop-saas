package com.ruoyi.smc.api.controller;
import com.alibaba.fastjson.JSON;
import com.github.xiaoymin.knife4j.annotations.ApiSort;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.model.api.v1.Head;
import com.ruoyi.model.api.v1.request.ApiRequest;
import com.ruoyi.model.api.v1.response.ApiResponse;
import com.ruoyi.model.exception.ApiException;
import com.ruoyi.smc.api.tools.SmcActivityApiTools;
import com.ruoyi.smc.model.SmcActivityModel;
import com.ruoyi.smc.model.SmcProductListModel;
import com.ruoyi.smc.model.SmcRealUserModel;
import com.ruoyi.smc.model.request.ActivityListRequestBody;
import com.ruoyi.smc.model.request.ActivityProductListRequestBody;
import com.ruoyi.smc.model.response.ActivityListResponseBody;
import com.ruoyi.smc.model.response.ActivityProductListResponseBody;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang.exception.ExceptionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

@Api("SMC活动相关接口")
@ApiSort(2)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/activity")
public class SmcActivityController extends SmcBaseController{
    @Autowired
    private SmcActivityApiTools activityApiTools;
    /**
     * 获取活动列表
     */
    @ApiOperation(value = "获取活动列表", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/getList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<ActivityListResponseBody> getList(@RequestBody ApiRequest<ActivityListRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<ActivityListResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------SmcActivityController getList Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));
            // 1. 检查参数合法性
            this.checkParams(apiRequest);
            // 2. 检查token
            activityApiTools.getLoginUser(request);
            // 3. 检查身份
            ActivityListRequestBody requestBody = apiRequest.getBody();
            activityApiTools.checkIdentityInfo( true);

            TableDataInfo table = activityApiTools.getActivityList(requestBody.getCurrentPage(),requestBody.getPageSize());

            // 4. 设置 responseBody
            ActivityListResponseBody body = new ActivityListResponseBody();
            body.setTotal(table.getTotal());
            body.setActivityList((List<SmcActivityModel>) table.getRows());

            // 5. 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(body);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new ActivityListResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new ActivityListResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------SmcActivityController getList End---------------");
        }
        return apiResponse;
    }

    /**
     * 获取活动商品列表
     */
    @ApiOperation(value = "获取活动商品列表", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/getProductList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<ActivityProductListResponseBody> getProductList(@RequestBody ApiRequest<ActivityProductListRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<ActivityProductListResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------SmcActivityController getProductList Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));
            // 1. 检查参数合法性
            this.checkParams(apiRequest);
            // 2. 检查token
            activityApiTools.getLoginUser(request);
            // 3. 检查身份
            ActivityProductListRequestBody requestBody = apiRequest.getBody();
            SmcRealUserModel realUser = activityApiTools.checkIdentityInfo( true);
            // 4.检查活动
            activityApiTools.checkActivityValid(requestBody.getActivityId());

            TableDataInfo table = activityApiTools.getProductList(requestBody.getCurrentPage(),requestBody.getPageSize(),requestBody.getActivityId(),realUser);

            // 4. 设置 responseBody
            ActivityProductListResponseBody body = new ActivityProductListResponseBody();
            body.setTotal(table.getTotal());
            body.setProductList((List<SmcProductListModel>) table.getRows());

            // 5. 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(body);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new ActivityProductListResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new ActivityProductListResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------SmcActivityController getProductList End---------------");
        }
        return apiResponse;
    }
}
