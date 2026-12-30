package com.ruoyi.shop.api.controller.pos;

import com.alibaba.fastjson.JSON;
import com.github.xiaoymin.knife4j.annotations.ApiSort;
import com.ruoyi.common.annotation.DLock;
import com.ruoyi.erp.common.constant.CacheKeyConstant;
import com.ruoyi.model.api.v1.Head;
import com.ruoyi.model.api.v1.request.ApiRequest;
import com.ruoyi.model.api.v1.response.ApiResponse;
import com.ruoyi.model.exception.ApiException;
import com.ruoyi.pos.model.request.*;
import com.ruoyi.pos.model.response.*;
import com.ruoyi.pos.tools.PosPrinterTools;
import com.ruoyi.shop.api.controller.BaseController;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;

/**
 * POS机仓库接口
 *
 * @author ruoyi
 */
@Api("POS机仓库接口")
@ApiSort(1)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/pos/printer")
public class PosPrinterController extends BaseController {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private final PosPrinterTools posPrinterTools;

    /**
     * 获取需要打印RFID的记录
     */

    @ApiOperation(value = "获取需要打印RFID的记录", notes = "返回：需要打印的RFID列表（打印内容）", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/getPrintRfidList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @DLock(key = CacheKeyConstant.PRINT_LOCK)
    public synchronized ApiResponse<GetPrintRfidListResponseBody> getPrintRfidList(@RequestBody ApiRequest<GetPrintRfidListRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<GetPrintRfidListResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------PosPrinterController getPrintRfidList Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            GetPrintRfidListResponseBody responseBody = new GetPrintRfidListResponseBody();

            // 1. 检查参数合法性
            super.checkParams(apiRequest);

            //获取需打印的rfid列表
            posPrinterTools.getPrintRfidList(responseBody);

            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new GetPrintRfidListResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new GetPrintRfidListResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------PosPrinterController getPrintRfidList End---------------");
        }
        return apiResponse;
    }

    /**
     * 打印机回调商品RFID
     */
    @ApiOperation(value = "打印机回调商品RFID", notes = "返回：接收结果", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/printRfidCallback", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<PrintRfidCallbackResponseBody> printRfidCallback(@RequestBody ApiRequest<PrintRfidCallbackRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<PrintRfidCallbackResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------PosPrinterController printRfidCallback Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            PrintRfidCallbackResponseBody responseBody = new PrintRfidCallbackResponseBody();

            // 1. 检查参数合法性
            super.checkParams(apiRequest);

            // 更新商品rfid信息
            posPrinterTools.updatePrintResult(responseBody, apiRequest.getBody());

            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new PrintRfidCallbackResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new PrintRfidCallbackResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------PosPrinterController printRfidCallback End---------------");
        }
        return apiResponse;
    }


}
