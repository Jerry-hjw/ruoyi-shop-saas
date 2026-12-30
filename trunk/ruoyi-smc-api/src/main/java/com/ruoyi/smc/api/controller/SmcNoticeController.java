package com.ruoyi.smc.api.controller;

import com.alibaba.fastjson.JSON;
import com.github.xiaoymin.knife4j.annotations.ApiSort;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.model.api.v1.Head;
import com.ruoyi.model.api.v1.request.ApiRequest;
import com.ruoyi.model.api.v1.response.ApiResponse;
import com.ruoyi.model.exception.ApiException;
import com.ruoyi.smc.api.tools.SmcNoticeAPiTools;
import com.ruoyi.smc.model.SmcNoticeListModel;
import com.ruoyi.smc.model.SmcNoticeModel;
import com.ruoyi.smc.model.request.NoticeDetailRequestBody;
import com.ruoyi.smc.model.request.NoticeListRequestBody;
import com.ruoyi.smc.model.response.NoticeDetailResponseBody;
import com.ruoyi.smc.model.response.NoticeListResponseBody;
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

@Api("SMC公告通知接口")
@ApiSort(2)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/notice")
public class SmcNoticeController extends SmcBaseController{

    @Autowired
    private SmcNoticeAPiTools noticeAPiTools;


    /**
     * 获取通知列表
     */
    @ApiOperation(value = "获取通知列表", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/getList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<NoticeListResponseBody> getList(@RequestBody ApiRequest<NoticeListRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<NoticeListResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------SmcNoticeController getList Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));
            // 1. 检查参数合法性
            this.checkParams(apiRequest);
            // 2. 检查token
            noticeAPiTools.getLoginUser(request);
            // 3. 检查身份
            NoticeListRequestBody requestBody = apiRequest.getBody();
            noticeAPiTools.checkIdentityInfo( true);

            TableDataInfo table = noticeAPiTools.getNoticeList(requestBody.getCurrentPage(),requestBody.getPageSize());

            // 4. 设置 responseBody
            NoticeListResponseBody body = new NoticeListResponseBody();
            body.setTotal(table.getTotal());
            body.setNoticeList((List<SmcNoticeListModel>) table.getRows());

            // 5. 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(body);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new NoticeListResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new NoticeListResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------SmcNoticeController getList End---------------");
        }
        return apiResponse;
    }

    /**
     * 获取通知详情
     */
    @ApiOperation(value = "获取通知详情", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/getDetail", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<NoticeDetailResponseBody> getDetail(@RequestBody ApiRequest<NoticeDetailRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<NoticeDetailResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------SmcNoticeController getDetail Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));
            // 1. 检查参数合法性
            this.checkParams(apiRequest);
            // 2. 检查token
            noticeAPiTools.getLoginUser(request);
            // 3. 检查身份
            NoticeDetailRequestBody requestBody = apiRequest.getBody();
            noticeAPiTools.checkIdentityInfo( true);
            SmcNoticeModel model = noticeAPiTools.getNoticeDetail(requestBody.getId());
            NoticeDetailResponseBody responseBody = new NoticeDetailResponseBody();
            responseBody.setNoticeId(model.getNoticeId());
            responseBody.setContent(model.getContent());
            responseBody.setTitle(model.getTitle());
            responseBody.setCreateDateTime(model.getCreateDateTime());
            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(org.apache.commons.lang3.exception.ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new NoticeDetailResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(org.apache.commons.lang3.exception.ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new NoticeDetailResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------SmcNoticeController getDetail End---------------");
        }
        return apiResponse;
    }
}
