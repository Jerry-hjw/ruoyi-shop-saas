package com.ruoyi.smc.api.controller;

import com.alibaba.fastjson.JSON;
import com.github.xiaoymin.knife4j.annotations.ApiSort;
import com.ruoyi.model.api.v1.Head;
import com.ruoyi.model.api.v1.request.ApiRequest;
import com.ruoyi.model.api.v1.response.ApiResponse;
import com.ruoyi.model.exception.ApiException;
import com.ruoyi.smc.api.tools.*;
import com.ruoyi.smc.model.SmcActivityModel;
import com.ruoyi.smc.model.SmcProductListModel;
import com.ruoyi.smc.model.SmcRealUserModel;
import com.ruoyi.smc.model.request.HomeRequestBody;
import com.ruoyi.smc.model.response.HomeResponseBody;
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

@Api("SMC主页相关接口")
@ApiSort(2)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/home")
public class SmcHomeController extends SmcBaseController{

    @Autowired
    private SmcProductApiTools productApiTools;
    @Autowired
    private SmcActivityApiTools activityApiTools;
    @Autowired
    private SmcAdvertisementApiTools advertisementApiTools;
    @Autowired
    private SmcOrderApiTools orderApiTools;
    @Autowired
    private SmcMemberTools memberApiTools;
    @Autowired
    private SmcCommissionApiTools commissionApiTools;

    @ApiOperation(value = "获取首页信息", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/getAll", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<HomeResponseBody> getAll(@RequestBody ApiRequest<HomeRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<HomeResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------SmcHomeController getAll Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));
            // 1. 检查参数合法性
            this.checkParams(apiRequest);
            // 2. 检查token
            memberApiTools.getLoginUser(request);
            // 3. 检查身份
            HomeRequestBody requestBody = apiRequest.getBody();
            SmcRealUserModel realUser = memberApiTools.checkIdentityInfo( true);

            // 4. 设置 responseBody
            HomeResponseBody body = new HomeResponseBody();
            if(realUser.getPromoterId() == null) {
                body.setCommission(commissionApiTools.getCommissionTotal(realUser.getId()));
                body.setProgressCommission(orderApiTools.getProgressCommission(realUser.getDistributorId()));
                body.setMonthlyCommission(orderApiTools.getMonthlyCommission(realUser.getDistributorId()));
                body.setMonthlyMemberQty(memberApiTools.getMonthlyMemberQty(realUser.getDistributorId()));
            }else {
                body.setMonthlyMemberQty(memberApiTools.getPromoterMonthlyMemberQty(realUser.getPromoterId()));
            }

            body.setAdvertisingList(advertisementApiTools.getAdvertisementList());
            body.setActivityList((List<SmcActivityModel>) activityApiTools.getActivityList(1, 4).getRows());
            body.setHotProductList((List<SmcProductListModel>) productApiTools.getHotProductList(1, 3, realUser).getRows());
            body.setHighCommissionList((List<SmcProductListModel>) productApiTools.getHighCommissionList(1, 3, realUser).getRows());

            // 5. 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(body);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new HomeResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new HomeResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------SmcHomeController getAll End---------------");
        }
        return apiResponse;
    }
}
