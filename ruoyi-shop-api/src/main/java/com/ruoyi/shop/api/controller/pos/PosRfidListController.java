package com.ruoyi.shop.api.controller.pos;

import java.util.List;

import javax.servlet.http.HttpServletRequest;

import org.apache.commons.lang3.exception.ExceptionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import com.alibaba.fastjson.JSON;
import com.github.xiaoymin.knife4j.annotations.ApiSort;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.model.api.v1.Head;
import com.ruoyi.model.api.v1.request.ApiRequest;
import com.ruoyi.model.api.v1.response.ApiResponse;
import com.ruoyi.model.exception.ApiException;
import com.ruoyi.pos.model.PosInventoryModel;
import com.ruoyi.pos.model.PosRfidRecordModel;
import com.ruoyi.pos.model.request.GetInventoryListRequestBody;
import com.ruoyi.pos.model.request.GetRfidListRequestBody;
import com.ruoyi.pos.model.response.GeRfidyListResponseBody;
import com.ruoyi.pos.model.response.GetInventoryListResponseBody;
import com.ruoyi.pos.tools.PosSynchronizationDataTools;
import com.ruoyi.shop.api.controller.BaseController;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;

/**
 * POS机 同步RFID表接口
 *
 * @author haojun.wu
 */
@Api("POS机同步RFID表接口")
@ApiSort(1)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/pos/rfid/")
public class PosRfidListController extends BaseController {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private final PosSynchronizationDataTools tools;

    /**
     * 同步RFID列表
     */
    @ApiOperation(value = "同步RFID列表", notes = "按更新时间倒序", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/getList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<GeRfidyListResponseBody> getList(@RequestBody ApiRequest<GetRfidListRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<GeRfidyListResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------PosRfidListController getList Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            GeRfidyListResponseBody responseBody = new GeRfidyListResponseBody();

            // 1. 检查参数合法性
            super.checkParams(apiRequest);

            TableDataInfo dataInfo = tools.getRfidList(apiRequest.getBody());
            responseBody.setTotal(dataInfo.getTotal());
            responseBody.setRfidList((List<PosRfidRecordModel>)dataInfo.getRows());
            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new GeRfidyListResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new GeRfidyListResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------PosRfidListController getList End---------------");
        }
        return apiResponse;
    }


}
