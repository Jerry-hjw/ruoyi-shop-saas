package com.ruoyi.smc.api.controller;

import com.alibaba.fastjson.JSON;
import com.github.xiaoymin.knife4j.annotations.ApiSort;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.model.api.v1.Head;
import com.ruoyi.model.api.v1.request.ApiRequest;
import com.ruoyi.model.api.v1.response.ApiResponse;
import com.ruoyi.model.api.v1.response.body.ResponseBody;
import com.ruoyi.model.exception.ApiException;
import com.ruoyi.smc.api.tools.SmcCommissionApiTools;
import com.ruoyi.smc.model.SmcCommissionListModel;
import com.ruoyi.smc.model.SmcCommissionModel;
import com.ruoyi.smc.model.SmcRealUserModel;
import com.ruoyi.smc.model.SmcWithdrawListModel;
import com.ruoyi.smc.model.request.CommissionListRequestBody;
import com.ruoyi.smc.model.request.GetCommissionRequestBody;
import com.ruoyi.smc.model.request.WithdrawListRequestBody;
import com.ruoyi.smc.model.request.WithdrawalRequestBody;
import com.ruoyi.smc.model.response.CommissionListResponseBody;
import com.ruoyi.smc.model.response.GetCommissionResponseBody;
import com.ruoyi.smc.model.response.WithdrawListResponseBody;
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

@Api("SMC佣金相关接口")
@ApiSort(2)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/commission")
public class SmcCommissionController extends SmcBaseController {

    @Autowired
    private SmcCommissionApiTools commissionApiTools;

    /**
     * 获取佣金
     */
    @ApiOperation(value = "获取佣金", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/getCommission", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<GetCommissionResponseBody> getCommission(@RequestBody ApiRequest<GetCommissionRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<GetCommissionResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------SmcCommissionController getCommission Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));
            // 1. 检查参数合法性
            this.checkParams(apiRequest);
            // 2. 检查token
            commissionApiTools.getLoginUser(request);
            // 3. 检查身份
            GetCommissionRequestBody requestBody = apiRequest.getBody();
            SmcRealUserModel realUser = commissionApiTools.checkIdentityInfo( false);

            // 4. 获取数据，设置 responseBody
            SmcCommissionModel commission = commissionApiTools.getCommission(realUser.getId());

            GetCommissionResponseBody responseBody = new GetCommissionResponseBody();
            responseBody.setFrozenBalance(commission.getFrozenBalance());
            responseBody.setAvailableBalance(commission.getAvailableBalance());

            // 5. 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new GetCommissionResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new GetCommissionResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------SmcCommissionController getCommission End---------------");
        }
        return apiResponse;
    }

    /**
     * 获取账户佣金流水
     */
    @ApiOperation(value = "获取账户佣金流水", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/getCommissionList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<CommissionListResponseBody> getCommissionList(@RequestBody ApiRequest<CommissionListRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<CommissionListResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------SmcCommissionController getCommissionList Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));
            // 1. 检查参数合法性
            this.checkParams(apiRequest);
            // 2. 检查token
            commissionApiTools.getLoginUser(request);
            // 3. 检查身份
            CommissionListRequestBody requestBody = apiRequest.getBody();
            SmcRealUserModel realUser = commissionApiTools.checkIdentityInfo( false);

            // 4. 获取数据，设置 responseBody
            TableDataInfo dataInfo = commissionApiTools.getCommissionList(requestBody.getStatus(), requestBody.getStartTime(),requestBody.getEndTime(),
                    realUser.getId(),  requestBody.getCurrentPage(), requestBody.getPageSize());

            CommissionListResponseBody responseBody = new CommissionListResponseBody();
            responseBody.setCommissionList((List<SmcCommissionListModel>)dataInfo.getRows());
            responseBody.setTotalCount(dataInfo.getTotal());

            // 5. 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new CommissionListResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new CommissionListResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------SmcCommissionController getCommissionList End---------------");
        }
        return apiResponse;
    }


    /**
     * 提现
     */
    @ApiOperation(value = "提现", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/withdrawal", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<ResponseBody> withdrawal(@RequestBody ApiRequest<WithdrawalRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<ResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------SmcCommissionController withdrawal Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));
            // 1. 检查参数合法性
            this.checkParams(apiRequest);
            // 2. 检查token
            commissionApiTools.getLoginUser(request);
            // 3. 检查身份
            WithdrawalRequestBody requestBody = apiRequest.getBody();
            SmcRealUserModel realUser = commissionApiTools.checkIdentityInfo( false);

            // 4. 获取数据，设置 responseBody
            commissionApiTools.withdrawal(requestBody.getWithdrawalAmount(), requestBody.getBankCardNO(), requestBody.getBankName(), requestBody.getIdCardNO(), realUser);
            /*
            if(requestBody.getDatasource().equals(SmcDatasourceEnum.Domestic.getCode())) {
                commissionApiTools.withdrawal(requestBody.getWithdrawalAmount(), requestBody.getBankCardNO(), requestBody.getBankName(), requestBody.getIdCardNO(), realUser);
            }else {
               commissionApiTools.withdrawalSlave(requestBody.getWithdrawalAmount(), requestBody.getBankCardNO(), requestBody.getBankName(), requestBody.getIdCardNO(), realUser);
            }*/



            ResponseBody responseBody = new ResponseBody();

            // 5. 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new ResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new ResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------SmcCommissionController withdrawal End---------------");
        }
        return apiResponse;
    }


    /**
     * 获取提现记录
     */
    @ApiOperation(value = "获取提现记录", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/getWithdrawList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<WithdrawListResponseBody> getWithdrawList(@RequestBody ApiRequest<WithdrawListRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<WithdrawListResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------SmcCommissionController getWithdrawList Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));
            // 1. 检查参数合法性
            this.checkParams(apiRequest);
            // 2. 检查token
            commissionApiTools.getLoginUser(request);
            // 3. 检查身份
            WithdrawListRequestBody requestBody = apiRequest.getBody();
            SmcRealUserModel realUser = commissionApiTools.checkIdentityInfo( false);

            // 4. 获取数据，设置 responseBody
            TableDataInfo dataInfo = commissionApiTools.getWithdrawList(requestBody.getStatus(), requestBody.getStartTime(),requestBody.getEndTime(),
                    realUser.getId(),  requestBody.getCurrentPage(), requestBody.getPageSize());

            WithdrawListResponseBody responseBody = new WithdrawListResponseBody();
            responseBody.setWithdrawList((List<SmcWithdrawListModel>)dataInfo.getRows());
            responseBody.setTotalCount(dataInfo.getTotal());

            // 5. 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new WithdrawListResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new WithdrawListResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------SmcCommissionController getWithdrawList End---------------");
        }
        return apiResponse;
    }


}
