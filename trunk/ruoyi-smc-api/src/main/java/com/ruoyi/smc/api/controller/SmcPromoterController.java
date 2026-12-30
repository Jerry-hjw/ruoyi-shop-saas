package com.ruoyi.smc.api.controller;

import com.alibaba.fastjson.JSON;
import com.github.xiaoymin.knife4j.annotations.ApiSort;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.model.api.v1.Head;
import com.ruoyi.model.api.v1.request.ApiRequest;
import com.ruoyi.model.api.v1.response.ApiResponse;
import com.ruoyi.model.api.v1.response.body.ResponseBody;
import com.ruoyi.model.exception.ApiException;
import com.ruoyi.smc.api.tools.SmcMemberTools;
import com.ruoyi.smc.api.tools.SmcOrderApiTools;
import com.ruoyi.smc.api.tools.SmcPromoterApiTools;
import com.ruoyi.smc.model.SmcMemberStatisticsModel;
import com.ruoyi.smc.model.SmcPromoterModel;
import com.ruoyi.smc.model.SmcPromoterStatisticsModel;
import com.ruoyi.smc.model.SmcRealUserModel;
import com.ruoyi.smc.model.request.*;
import com.ruoyi.smc.model.response.MemberStatisticsResponseBody;
import com.ruoyi.smc.model.response.PromoterListResponseBody;
import com.ruoyi.smc.model.response.PromoterStatisticsResponseBody;
import com.ruoyi.smc.model.response.SendLoginVerificationCodeResponseBody;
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

@Api("SMC销售员相关接口")
@ApiSort(1)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/promoter")
public class SmcPromoterController extends SmcBaseController{

    @Autowired
    private SmcPromoterApiTools promoterApiTools;
    @Autowired
    private SmcMemberTools memberTools;
    @Autowired
    private SmcOrderApiTools orderApiTools;


    /**
     * 获取销售员列表
     */
    @ApiOperation(value = "获取销售员列表", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/getPromoterList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<PromoterListResponseBody> getPromoterList(@RequestBody ApiRequest<PromoterListRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<PromoterListResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------SmcPromoterController getPromoterList Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));
            // 1. 检查参数合法性
            this.checkParams(apiRequest);
            // 2. 检查token
            promoterApiTools.getLoginUser(request);
            // 3. 检查身份
            PromoterListRequestBody requestBody = apiRequest.getBody();
            SmcRealUserModel realUser = promoterApiTools.checkIdentityInfo( false);

            // 4. 获取数据，设置 responseBody
            TableDataInfo dataInfo = promoterApiTools.getPromoterList(realUser.getDistributorId(), requestBody.getSearchValue(), requestBody.getCurrentPage(), requestBody.getPageSize());

            PromoterListResponseBody responseBody = new PromoterListResponseBody();
            responseBody.setPromoterList((List<SmcPromoterModel>)dataInfo.getRows());
            responseBody.setTotalCount(dataInfo.getTotal());

            // 5. 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new PromoterListResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new PromoterListResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------SmcPromoterController getPromoterList End---------------");
        }
        return apiResponse;
    }

    /**
     * 获取销售员订单统计列表
     */
    @ApiOperation(value = "获取销售员订单统计列表", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/getStatisticsList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<PromoterStatisticsResponseBody> getStatisticsList(@RequestBody ApiRequest<PromoterStatisticsRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<PromoterStatisticsResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------SmcPromoterController getStatisticsList Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));
            // 1. 检查参数合法性
            this.checkParams(apiRequest);
            // 2. 检查token
            promoterApiTools.getLoginUser(request);
            // 3. 检查身份
            PromoterStatisticsRequestBody requestBody = apiRequest.getBody();
            SmcRealUserModel realUser = promoterApiTools.checkIdentityInfo( false);

            // 4. 获取数据，设置 responseBody
            TableDataInfo dataInfo = promoterApiTools.getStatisticsList(realUser.getDistributorId(), requestBody.getStartTime(), requestBody.getEndTime(), requestBody.getSearchValue(), requestBody.getIsSortByPriceDesc(), requestBody.getIsSortByCommissionDesc(), requestBody.getCurrentPage(), requestBody.getPageSize());

            PromoterStatisticsResponseBody responseBody = new PromoterStatisticsResponseBody();
            responseBody.setPromoterList((List<SmcPromoterStatisticsModel>)dataInfo.getRows());
            responseBody.setTotalCount(dataInfo.getTotal());

            // 5. 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new PromoterStatisticsResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new PromoterStatisticsResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------SmcPromoterController getStatisticsList End---------------");
        }
        return apiResponse;
    }


    /**
     * 获取验证码
     */
    @ApiOperation(value = "获取验证码", notes = "添加销售员时获取验证码", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/sendVerificationCode", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<ResponseBody> sendVerificationCode(@RequestBody ApiRequest<SendPromoterVerCodeRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<ResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------SmcPromoterController sendVerificationCode Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));
            // 1. 检查参数合法性
            this.checkParams(apiRequest);
            // 2. 检查token
            promoterApiTools.getLoginUser(request);
            // 3. 检查身份
            SendPromoterVerCodeRequestBody requestBody = apiRequest.getBody();
            SmcRealUserModel realUser = promoterApiTools.checkIdentityInfo( false);

            ResponseBody responseBody = new ResponseBody();

            promoterApiTools.sendVerificationCode(realUser.getDistributorId(), requestBody.getAreaCode(), requestBody.getPhone());

            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(org.apache.commons.lang3.exception.ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new SendLoginVerificationCodeResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(org.apache.commons.lang3.exception.ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new SendLoginVerificationCodeResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------SmcPromoterController sendVerificationCode End---------------");
        }
        return apiResponse;
    }


    /**
     * 添加销售员
     */
    @ApiOperation(value = "添加销售员", notes = "添加销售员", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/addPromoter", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<ResponseBody> addPromoter(@RequestBody ApiRequest<AddPromoterRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<ResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------SmcPromoterController addPromoter Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));
            // 1. 检查参数合法性
            this.checkParams(apiRequest);
            // 2. 检查token
            promoterApiTools.getLoginUser(request);
            // 3. 检查身份
            AddPromoterRequestBody requestBody = apiRequest.getBody();
            SmcRealUserModel user = promoterApiTools.checkIdentityInfo( false);

            ResponseBody responseBody = new ResponseBody();

            promoterApiTools.addPromoter(requestBody.getAreaCode(), requestBody.getPhone(), requestBody.getSmsCode(), requestBody.getName(), user);

            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(org.apache.commons.lang3.exception.ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new SendLoginVerificationCodeResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(org.apache.commons.lang3.exception.ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new SendLoginVerificationCodeResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------SmcPromoterController addPromoter End---------------");
        }
        return apiResponse;
    }

    /**
     * 修改销售员状态
     */
    @ApiOperation(value = "修改销售员状态", notes = "修改销售员状态", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/changePromoter", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<ResponseBody> changePromoter(@RequestBody ApiRequest<ChangePromoterRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<ResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------SmcPromoterController addPromoter Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));
            // 1. 检查参数合法性
            this.checkParams(apiRequest);
            // 2. 检查token
            promoterApiTools.getLoginUser(request);
            // 3. 检查身份
            ChangePromoterRequestBody requestBody = apiRequest.getBody();
            SmcRealUserModel realUser = promoterApiTools.checkIdentityInfo( false);

            ResponseBody responseBody = new ResponseBody();
            promoterApiTools.changePromoterStatus(realUser.getDistributorId(), realUser.getDistributorCode(), requestBody.getPromoterId(), requestBody.getStatus());

            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(org.apache.commons.lang3.exception.ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new SendLoginVerificationCodeResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(org.apache.commons.lang3.exception.ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new SendLoginVerificationCodeResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------SmcPromoterController addPromoter End---------------");
        }
        return apiResponse;
    }


    /**
     * 获取销售员拓展的会员列表
     */
    @ApiOperation(value = "获取销售员拓展的会员列表", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/getMemberList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<MemberStatisticsResponseBody> getMemberList(@RequestBody ApiRequest<PromoterMemberListRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<MemberStatisticsResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------SmcPromoterController getMemberList Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));
            // 1. 检查参数合法性
            this.checkParams(apiRequest);
            // 2. 检查token
            memberTools.getLoginUser(request);
            // 3. 检查身份
            PromoterMemberListRequestBody requestBody = apiRequest.getBody();
            memberTools.checkIdentityInfo( false);

            // 4. 获取数据，设置 responseBody
            TableDataInfo dataInfo = memberTools.getMemberListByPromoter(requestBody.getCurrentPage(), requestBody.getPageSize(),
                    requestBody.getPromoterId(), requestBody.getIsSortByPriceDesc(),
                    requestBody.getIsSortByCommissionDesc(), requestBody.getSearchValue());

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
            logger.info("---------------SmcPromoterController getMemberList End---------------");
        }
        return apiResponse;
    }

}
