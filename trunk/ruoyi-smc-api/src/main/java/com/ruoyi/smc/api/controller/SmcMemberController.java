package com.ruoyi.smc.api.controller;

import com.alibaba.fastjson.JSON;
import com.github.xiaoymin.knife4j.annotations.ApiSort;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.model.api.v1.Head;
import com.ruoyi.model.api.v1.request.ApiRequest;
import com.ruoyi.model.api.v1.response.ApiResponse;
import com.ruoyi.model.exception.ApiException;
import com.ruoyi.smc.api.tools.SmcMemberTools;
import com.ruoyi.smc.model.SmcMemberModel;
import com.ruoyi.smc.model.SmcMemberStatisticsModel;
import com.ruoyi.smc.model.SmcRealUserModel;
import com.ruoyi.smc.model.request.GetMemberListRequestBody;
import com.ruoyi.smc.model.request.MemberStatisticsRequestBody;
import com.ruoyi.smc.model.response.MemberListResponseBody;
import com.ruoyi.smc.model.response.MemberStatisticsResponseBody;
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

@Api("SMC分销商会员相关接口")
@ApiSort(4)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/member")
public class SmcMemberController extends SmcBaseController{

    @Autowired
    private SmcMemberTools memberTools;

    /**
     * 获取会员列表
     */
    @ApiOperation(value = "获取会员列表", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/getMemberList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<MemberListResponseBody> getMemberList(@RequestBody ApiRequest<GetMemberListRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<MemberListResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------SmcMemberController getMemberList Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));
            // 1. 检查参数合法性
            this.checkParams(apiRequest);
            // 2. 检查token
            memberTools.getLoginUser(request);
            // 3. 检查身份
            GetMemberListRequestBody requestBody = apiRequest.getBody();
            SmcRealUserModel realUser = memberTools.checkIdentityInfo( true);

            // 4. 获取数据，设置 responseBody
            TableDataInfo dataInfo = memberTools.getMemberList(requestBody.getCurrentPage(), requestBody.getPageSize(),
                    requestBody.getStartTime(), requestBody.getEndTime(), requestBody.getType(), requestBody.getSearchValue(), realUser);

            MemberListResponseBody responseBody = new MemberListResponseBody();
            responseBody.setMemberList((List<SmcMemberModel>)dataInfo.getRows());
            responseBody.setTotalCount(dataInfo.getTotal());

            // 5. 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new MemberListResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new MemberListResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------SmcMemberController getMemberList End---------------");
        }
        return apiResponse;
    }

    /**
     * 获取会员订单统计列表
     */
    @ApiOperation(value = "获取会员订单统计列表", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/getStatisticsList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<MemberStatisticsResponseBody> getStatisticsList(@RequestBody ApiRequest<MemberStatisticsRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<MemberStatisticsResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------SmcMemberController getStatisticsList Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));
            // 1. 检查参数合法性
            this.checkParams(apiRequest);
            // 2. 检查token
            memberTools.getLoginUser(request);
            // 3. 检查身份
            MemberStatisticsRequestBody requestBody = apiRequest.getBody();
            SmcRealUserModel realUser = memberTools.checkIdentityInfo( true);

            // 4. 获取数据，设置 responseBody
            TableDataInfo dataInfo = memberTools.getMemberStatisticsList(requestBody.getCurrentPage(), requestBody.getPageSize(),
                    requestBody.getStartTime(), requestBody.getEndTime(), requestBody.getType(), requestBody.getIsSortByPriceDesc(),
                    requestBody.getIsSortByCommissionDesc(), requestBody.getSearchValue(), realUser);

            MemberStatisticsResponseBody responseBody = new MemberStatisticsResponseBody();
            responseBody.setMemberList((List<SmcMemberStatisticsModel>)dataInfo.getRows());
            responseBody.setTotalCount(dataInfo.getTotal());

            // 5. 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new MemberStatisticsResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new MemberStatisticsResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------SmcMemberController getStatisticsList End---------------");
        }
        return apiResponse;
    }


}
