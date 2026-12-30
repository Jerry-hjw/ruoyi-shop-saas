package com.ruoyi.smc.api.controller;
import com.alibaba.fastjson.JSON;
import com.github.xiaoymin.knife4j.annotations.ApiSort;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.model.api.v1.Head;
import com.ruoyi.model.api.v1.request.ApiRequest;
import com.ruoyi.model.api.v1.response.ApiResponse;
import com.ruoyi.model.exception.ApiException;
import com.ruoyi.smc.api.tools.SmcReportApiTools;
import com.ruoyi.smc.model.SmcRealUserModel;
import com.ruoyi.smc.model.SmcReportDetailModel;
import com.ruoyi.smc.model.SmcReportListModel;
import com.ruoyi.smc.model.SmcReportOrderModel;
import com.ruoyi.smc.model.request.ReportListRequestBody;
import com.ruoyi.smc.model.request.ReportOrderListRequestBody;
import com.ruoyi.smc.model.response.ReportListResponseBody;
import com.ruoyi.smc.model.response.ReportOrderListResponseBody;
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

@Api("SMC月结报表相关接口")
@ApiSort(1)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/report")
public class SmcReportController extends SmcBaseController{

    @Autowired
    private SmcReportApiTools reportApiTools;

    /**
     * 获取报表列表
     */
    @ApiOperation(value = "获取报表列表", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/getList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<ReportListResponseBody> getList(@RequestBody ApiRequest<ReportListRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<ReportListResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------SmcReportController getList Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));
            // 1. 检查参数合法性
            this.checkParams(apiRequest);
            // 2. 检查token
            reportApiTools.getLoginUser(request);
            // 3. 检查身份
            ReportListRequestBody requestBody = apiRequest.getBody();
            SmcRealUserModel realUser = reportApiTools.checkIsFranchisee();

            TableDataInfo table = reportApiTools.getReportList(requestBody.getStartTime(), requestBody.getEndTime(), requestBody.getCurrentPage(),requestBody.getPageSize(), realUser);

            // 4. 设置 responseBody
            ReportListResponseBody body = new ReportListResponseBody();
            body.setTotal(table.getTotal());
            body.setReportList((List<SmcReportListModel>) table.getRows());

            // 5. 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(body);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new ReportListResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new ReportListResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------SmcReportController getList End---------------");
        }
        return apiResponse;
    }


    /**
     * 获取报表订单列表
     */
    @ApiOperation(value = "获取报表订单列表", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/getOrderList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<ReportOrderListResponseBody> getOrderList(@RequestBody ApiRequest<ReportOrderListRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<ReportOrderListResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------SmcReportController getList Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));
            // 1. 检查参数合法性
            this.checkParams(apiRequest);
            // 2. 检查token
            reportApiTools.getLoginUser(request);
            // 3. 检查身份
            ReportOrderListRequestBody requestBody = apiRequest.getBody();
            reportApiTools.checkIsFranchisee();
            TableDataInfo table = reportApiTools.getOrderList(requestBody.getReportId(), requestBody.getCurrentPage(),requestBody.getPageSize());

            // 4. 设置 responseBody
            ReportOrderListResponseBody body = new ReportOrderListResponseBody();
            if(requestBody.getCurrentPage() == 1){
                SmcReportDetailModel model = reportApiTools.getReportDetail(requestBody.getReportId());
                body.setReport(model);
            }
            body.setTotal(table.getTotal());
            body.setOrderList((List<SmcReportOrderModel>) table.getRows());

            // 5. 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(body);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new ReportOrderListResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new ReportOrderListResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------SmcReportController getList End---------------");
        }
        return apiResponse;
    }


}
