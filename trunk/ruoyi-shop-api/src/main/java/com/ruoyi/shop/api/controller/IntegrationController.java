package com.ruoyi.shop.api.controller;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.github.xiaoymin.knife4j.annotations.ApiSort;
import com.ruoyi.common.constant.SystemConfigConstant;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.model.api.v1.Head;
import com.ruoyi.model.api.v1.request.ApiRequest;
import com.ruoyi.model.api.v1.response.ApiResponse;
import com.ruoyi.model.exception.ApiException;
import com.ruoyi.shop.common.enums.IntegrationChangeType;
import com.ruoyi.shop.common.enums.IntegrationConfigType;
import com.ruoyi.shop.common.enums.IntegrationSourceType;
import com.ruoyi.shop.domain.ShopMemberLevel;
import com.ruoyi.shop.model.ShopIntegrationChangeHistoryModel;
import com.ruoyi.shop.model.api.request.body.GetIntegrationHistoryListRequestBody;
import com.ruoyi.shop.model.api.request.body.GetUseUintRequestBody;
import com.ruoyi.shop.model.api.response.body.GetIntegrationHistoryListResponseBody;
import com.ruoyi.shop.model.api.response.body.GetUseUintResponseBody;
import com.ruoyi.shop.model.api.response.body.IntegrationHistoryModel;
import com.ruoyi.shop.service.IShopIntegrationChangeHistoryService;
import com.ruoyi.shop.service.IShopMemberLevelService;
import com.ruoyi.shop.service.IShopMemberService;
import com.ruoyi.system.service.ISysConfigService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.List;

/**
 * 积分
 * haojun.wu
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Api("积分")
@ApiSort(3)
@RestController
@RequestMapping("/integration")
public class IntegrationController extends BaseController {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private final IShopIntegrationChangeHistoryService iShopIntegrationChangeHistoryService;
    private final IShopMemberService memberService;
    private final IShopMemberLevelService shopMemberLevelService;
    private final ISysConfigService sysConfigService;

    /**
     * 获取积分历史
     */
    @ApiOperation(value = "获取积分历史", notes = "获取积分历史", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/getHistoryList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<GetIntegrationHistoryListResponseBody> getHistoryList(@RequestBody ApiRequest<GetIntegrationHistoryListRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<GetIntegrationHistoryListResponseBody> apiResponse = new ApiResponse<>();
        try {

            logger.info("---------------IntegrationController getHistoryList Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            GetIntegrationHistoryListResponseBody responseBody = new GetIntegrationHistoryListResponseBody();

            // 1. 检查参数合法性
            this.checkParams(apiRequest);

            // 2. 获取积分历史
            LoginUser loginUser = super.tokenService.getLoginUser(request);
            Long userId = loginUser.getShopMemberModel().getId();
            ShopIntegrationChangeHistoryModel params = new ShopIntegrationChangeHistoryModel();
            params.setMemberId(userId);
            Integer pageSize = apiRequest.getBody().getPageSize();
            Integer currentPage = apiRequest.getBody().getCurrentPage();
            TableDataInfo tableDataInfo = this.iShopIntegrationChangeHistoryService.getIntegrationChangeHistoryTableDataInfo(params, pageSize, currentPage);

            List<IntegrationHistoryModel> h5ModelList = new ArrayList<>();
            IntegrationHistoryModel h5Mode;
            for (ShopIntegrationChangeHistoryModel model : (List<ShopIntegrationChangeHistoryModel>) tableDataInfo.getRows()) {
                h5Mode = new IntegrationHistoryModel();
                h5Mode.setChangeCount(model.getChangeCount());
                h5Mode.setChangeType(model.getChangeType());

                if (model.getCreateTime() != null) {
                    h5Mode.setChangeTime(DateFormatUtils.format(model.getCreateTime(), "yyyy-MM-dd HH:mm:ss"));
                }

                String message;
                if (IntegrationSourceType.LOGIN.getCode().intValue() == model.getSourceType()) {
                    message = "登录赠送";
                } else if (IntegrationSourceType.COMMENT.getCode().intValue() == model.getSourceType()) {
                    message = "评论赠送";
                } else if (IntegrationSourceType.REGISTER.getCode().intValue() == model.getSourceType()) {
                    message = "注册赠送";
                } else if (IntegrationSourceType.CONSUME.getCode().intValue() == model.getSourceType()) {
                    message = "消费抵扣";
                } else if (IntegrationSourceType.PAY.getCode().intValue() == model.getSourceType()) {
                    message = "购物赠送";
                } else if (IntegrationSourceType.ADMINISTRATOR_CHANGE.getCode().intValue() == model.getSourceType()) {
                    if (IntegrationChangeType.ADD.getCode().intValue() == model.getChangeType()) {
                        message = "系统赠送";
                    } else {
                        message = "系统抵扣";
                    }
                } else if (IntegrationSourceType.REFUND.getCode().intValue() == model.getSourceType()) {
                    message = "退货回退";
                } else if (IntegrationSourceType.RETURN_DEDUCTION.getCode().intValue() == model.getSourceType()) {
                    message = "退货扣除";
                } else {
                    message = "未知";
                }
                h5Mode.setMessage(message);

                h5ModelList.add(h5Mode);
            }

            responseBody.setIntegrationHistoryModelList(h5ModelList);
            responseBody.setTotal(tableDataInfo.getTotal());
            responseBody.setCurrentIntegration(this.memberService.getById(userId).getIntegration());
            buildResponse(userId, responseBody);

            // 3. 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);

        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new GetIntegrationHistoryListResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new GetIntegrationHistoryListResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------IntegrationController getHistoryList End---------------");
        }

        return apiResponse;
    }

    /**
     * 获取最低使用积分
     */
    @ApiOperation(value = "获取最低使用积分", notes = "获取最低使用积分", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/getUseUint", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<GetUseUintResponseBody> getUseUint(@RequestBody ApiRequest<GetUseUintRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<GetUseUintResponseBody> apiResponse = new ApiResponse<>();
        try {

            logger.info("---------------IntegrationController getUseUint Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            GetUseUintResponseBody responseBody = new GetUseUintResponseBody();

            // 1. 检查参数合法性
            this.checkParams(apiRequest);

            // 2. 获取最少使用积分


            if(apiRequest.getBody().getType().equals(IntegrationConfigType.OBTAIN.getCode())){
                responseBody.setUseUnit(sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.USE_UNIT));
            }


            // 3. 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);

        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new GetUseUintResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new GetUseUintResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------IntegrationController getUseUint End---------------");
        }

        return apiResponse;
    }


    private void buildResponse(Long userId, GetIntegrationHistoryListResponseBody responseBody) {
        int historyIntegration = memberService.getById(userId).getHistoryIntegration().intValue();
        int index = 0;
        List<ShopMemberLevel> memberLevelList = shopMemberLevelService.list(new LambdaQueryWrapper<ShopMemberLevel>().orderByAsc(ShopMemberLevel::getGrowthPoint));
        int convert = historyIntegration - memberLevelList.get(0).getGrowthPoint().intValue();
        int tempIntegration = historyIntegration;
        for (ShopMemberLevel shopMemberLevel : memberLevelList) {
            int nex = historyIntegration - shopMemberLevel.getGrowthPoint().intValue();
            if (nex <= convert && nex >= 0) {
                index++;
                convert = nex;
            }

            if(shopMemberLevel.getGrowthPoint().intValue() > tempIntegration){
                if (tempIntegration > shopMemberLevel.getGrowthPoint().intValue() || historyIntegration == tempIntegration) {
                    tempIntegration = shopMemberLevel.getGrowthPoint().intValue();
                }
            }
        }

        if (index > 0) {
            ShopMemberLevel shopMemberLevel = memberLevelList.get(index - 1);
            responseBody.setDiscountRate(shopMemberLevel.getDiscountRate());
            responseBody.setReturnTimes(shopMemberLevel.getReturnTimes());
            responseBody.setLevelNote(shopMemberLevel.getNote());
            responseBody.setLevel(shopMemberLevel.getName());
        }
        responseBody.setHistoryIntegration(historyIntegration);
        responseBody.setNeedIntegration(tempIntegration - historyIntegration);

    }

}
