package com.ruoyi.smc.api.controller;

import com.alibaba.fastjson.JSON;
import com.github.xiaoymin.knife4j.annotations.ApiSort;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.model.api.v1.Head;
import com.ruoyi.model.api.v1.request.ApiRequest;
import com.ruoyi.model.api.v1.response.ApiResponse;
import com.ruoyi.model.exception.ApiException;
import com.ruoyi.smc.api.tools.SmcOrderApiTools;
import com.ruoyi.smc.model.*;
import com.ruoyi.smc.model.request.MemberOrderListRequestBody;
import com.ruoyi.smc.model.request.GetOrderDetailRequestBody;
import com.ruoyi.smc.model.request.GetOrderListRequestBody;
import com.ruoyi.smc.model.request.PromoterOrderListRequestBody;
import com.ruoyi.smc.model.response.GetMemberOrderListResponseBody;
import com.ruoyi.smc.model.response.GetOrderDetailResponseBody;
import com.ruoyi.smc.model.response.GetOrderListResponseBody;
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
import java.math.BigDecimal;
import java.util.List;

/**
 * 订单相关接口
 *
 * @author haojun.wu
 */
@Api("订单相关接口")
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@ApiSort(1)
@RestController
@RequestMapping("/order")
public class SmcOrderController extends SmcBaseController {

    private final SmcOrderApiTools smcOrderApiTools;

    /**
     * 获取订单列表
     */
    @ApiOperation(value = "获取订单列表", notes = "通過传递status、pageSize和currentPage等参数获取对应订单列表", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/getOrderList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<GetOrderListResponseBody> getOrderList(@RequestBody ApiRequest<GetOrderListRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<GetOrderListResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------SmcOrderController getOrderList Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));
            // 1. 检查参数合法性
            this.checkParams(apiRequest);
            // 2. 检查token
            smcOrderApiTools.getLoginUser(request);
            // 3. 检查身份
            GetOrderListRequestBody requestBody = apiRequest.getBody();
            SmcRealUserModel realUser = smcOrderApiTools.checkIdentityInfo( true);

            // 4. 获取数据，设置 responseBody
            TableDataInfo dataInfo;
            BigDecimal TotalCommission;
            if(realUser.getPromoterId() == null) {
                dataInfo = smcOrderApiTools.getOrderList(requestBody.getStatus(), requestBody.getStartTime(), requestBody.getEndTime(), requestBody.getSearchValue(),
                        realUser.getDistributorId(),  requestBody.getCurrentPage(), requestBody.getPageSize());
                TotalCommission = smcOrderApiTools.getCommissionByStatus(requestBody.getStatus(), requestBody.getStartTime(), requestBody.getEndTime(), requestBody.getSearchValue(),
                        realUser.getDistributorId());
            }else {
                dataInfo = smcOrderApiTools.getOrderListByPromoter(realUser.getPromoterId(), requestBody.getStatus(), requestBody.getStartTime(), requestBody.getEndTime(), requestBody.getSearchValue(),
                         requestBody.getCurrentPage(), requestBody.getPageSize());
                TotalCommission = smcOrderApiTools.getPromoterCommissionByStatus(requestBody.getStatus(), requestBody.getStartTime(), requestBody.getEndTime(), requestBody.getSearchValue(),
                        realUser.getPromoterId());
            }

            GetOrderListResponseBody responseBody = new GetOrderListResponseBody();
            responseBody.setOrderList((List<SmcOrderListModel>)dataInfo.getRows());
            responseBody.setTotalCount(dataInfo.getTotal());
            if(TotalCommission != null) {
                responseBody.setTotalCommission(TotalCommission);
            } else {
                responseBody.setTotalCommission(BigDecimal.valueOf(0.0));
            }

            // 5. 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new GetOrderListResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new GetOrderListResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------SmcOrderController getOrderList End---------------");
        }
        return apiResponse;
    }

    /**
     * 获取订单详情
     */
    @ApiOperation(value = "获取订单详情", notes = "通過该接口获取对应的订单详情内容", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/getOrderDetail", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<GetOrderDetailResponseBody> getOrderDetail(@RequestBody ApiRequest<GetOrderDetailRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<GetOrderDetailResponseBody> apiResponse = new ApiResponse<GetOrderDetailResponseBody>();
        try {
            logger.info("---------------SmcOrderController getOrderDetail Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            // 1. 检查参数合法性
            this.checkParams(apiRequest);
            // 2. 检查token
            smcOrderApiTools.getLoginUser(request);
            // 3. 检查身份
            GetOrderDetailRequestBody requestBody = apiRequest.getBody();
            SmcRealUserModel realUser = smcOrderApiTools.checkIdentityInfo( true);

            // 4. 获取数据，设置 responseBody
            GetOrderDetailResponseBody responseBody = new GetOrderDetailResponseBody();
            smcOrderApiTools.getOrderDetail(requestBody.getOrderSn(),  responseBody, realUser.getDistributorId(), realUser.getId());

            // 5. 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(org.apache.commons.lang3.exception.ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new GetOrderDetailResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(org.apache.commons.lang3.exception.ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new GetOrderDetailResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------SmcOrderController getOrderDetail End---------------");
        }
        return apiResponse;
    }


    /**
     * 获取会员订单列表
     */
    @ApiOperation(value = "获取会员订单列表", notes = "通過传递status、pageSize和currentPage等参数获取对应订单列表", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/getMemberOrderList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<GetMemberOrderListResponseBody> getMemberOrderList(@RequestBody ApiRequest<MemberOrderListRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<GetMemberOrderListResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------SmcOrderController getMemberOrderList Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));
            // 1. 检查参数合法性
            this.checkParams(apiRequest);
            // 2. 检查token
            smcOrderApiTools.getLoginUser(request);
            // 3. 检查身份
            MemberOrderListRequestBody requestBody = apiRequest.getBody();
            SmcRealUserModel realUser = smcOrderApiTools.checkIdentityInfo( true);

            // 4. 获取数据，设置 responseBody
            TableDataInfo dataInfo = smcOrderApiTools.getMemberOrderList(requestBody.getStatus(), requestBody.getStartTime(), requestBody.getEndTime(), realUser.getDistributorId(), requestBody.getMemberId(), requestBody.getPromoterId(), requestBody.getSearchValue(),  requestBody.getCurrentPage(), requestBody.getPageSize());

            BigDecimal totalCommission = smcOrderApiTools.getMemberCommissionByStatus(requestBody.getStatus(), requestBody.getStartTime(), requestBody.getEndTime(), requestBody.getSearchValue(), realUser.getDistributorId(), requestBody.getMemberId(),
                    requestBody.getPromoterId());

            GetMemberOrderListResponseBody responseBody = new GetMemberOrderListResponseBody();
            responseBody.setOrderList((List<SmcOrderListModel>)dataInfo.getRows());
            responseBody.setTotalCommission(totalCommission);
            responseBody.setTotalCount(dataInfo.getTotal());

            // 5. 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new GetMemberOrderListResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new GetMemberOrderListResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------SmcOrderController getMemberOrderList End---------------");
        }
        return apiResponse;
    }

    /**
     * 获取销售员订单列表
     */
    @ApiOperation(value = "获取销售员订单列表", notes = "获取对应订单列表", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/getPromoterOrderList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<GetOrderListResponseBody> getPromoterOrderList(@RequestBody ApiRequest<PromoterOrderListRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<GetOrderListResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------SmcOrderController getOrderList Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));
            // 1. 检查参数合法性
            this.checkParams(apiRequest);
            // 2. 检查token
            smcOrderApiTools.getLoginUser(request);
            // 3. 检查身份
            PromoterOrderListRequestBody requestBody = apiRequest.getBody();
            SmcRealUserModel realUser = smcOrderApiTools.checkIdentityInfo( true);

            // 4. 获取数据，设置 responseBody
            TableDataInfo dataInfo = smcOrderApiTools.getOrderListByPromoter(requestBody.getPromoterId(), requestBody.getStatus(), requestBody.getStartTime(), requestBody.getEndTime(), requestBody.getSearchValue(),
                     requestBody.getCurrentPage(), requestBody.getPageSize());

            BigDecimal TotalCommission = smcOrderApiTools.getPromoterCommissionByStatus(requestBody.getStatus(), requestBody.getStartTime(), requestBody.getEndTime(), requestBody.getSearchValue(),
                    requestBody.getPromoterId());

            GetOrderListResponseBody responseBody = new GetOrderListResponseBody();
            responseBody.setOrderList((List<SmcOrderListModel>)dataInfo.getRows());
            responseBody.setTotalCount(dataInfo.getTotal());
            if(TotalCommission != null) {
                responseBody.setTotalCommission(TotalCommission);
            } else {
                responseBody.setTotalCommission(BigDecimal.valueOf(0.0));
            }

            // 5. 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new GetOrderListResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new GetOrderListResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------SmcOrderController getOrderList End---------------");
        }
        return apiResponse;
    }
}
