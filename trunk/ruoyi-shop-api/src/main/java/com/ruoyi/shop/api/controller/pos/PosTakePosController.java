package com.ruoyi.shop.api.controller.pos;

import com.alibaba.fastjson.JSON;
import com.github.xiaoymin.knife4j.annotations.ApiSort;
import com.ruoyi.common.core.cache.SystemCacheManager;
import com.ruoyi.erp.service.IErpTakeAreaChildService;
import com.ruoyi.erp.service.IErpTakeAreaService;
import com.ruoyi.erp.service.IErpWarehouseService;
import com.ruoyi.model.api.v1.Head;
import com.ruoyi.model.api.v1.request.ApiRequest;
import com.ruoyi.model.api.v1.response.ApiResponse;
import com.ruoyi.model.exception.ApiException;
import com.ruoyi.pos.model.request.GetMemberProfileByPosRequestBody;
import com.ruoyi.pos.model.request.GetTerminalInformationRequestBody;
import com.ruoyi.pos.model.response.GetMemberProfileByPosResponseBody;
import com.ruoyi.pos.model.response.GetTerminalInformationResponseBody;
import com.ruoyi.pos.tools.PosTakeTools;
import com.ruoyi.shop.api.controller.BaseController;
import com.ruoyi.pos.model.request.InitPOSRequestBody;
import com.ruoyi.pos.model.request.LoginRequestBody;
import com.ruoyi.pos.model.response.InitPOSResponseBody;
import com.ruoyi.pos.model.response.LoginResponseBody;
import com.ruoyi.shop.service.*;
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
 * @author haojun.wu
 */
@Api("POS机仓库接口")
@ApiSort(1)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/takeDelivery")
public class PosTakePosController extends BaseController {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private final IShopTakeDeliveryPosOperatorService shopTakeDeliveryPosOperatorService;

    private final IShopTakeDeliveryOperatorService shopTakeDeliveryOperatorService;

    private final IShopTakeDeliveryAreaPosService shopTakeDeliveryAreaPosService;

    private final IShopTakeDeliveryPosService shopTakeDeliveryPosService;

    private final IErpTakeAreaService erpTakeAreaService;

    private final IErpTakeAreaChildService erpTakeAreaChildService;

    private final IErpWarehouseService erpWarehouseService;

    private final SystemCacheManager systemCacheManager;

    private final IShopMemberService shopMemberService;

    private final IShopMemberLevelService shopMemberLevelService;

    private final IShopDistributorService shopDistributorService;

    private final PosTakeTools posTakeTools;

    /**
     * POS机初始化
     */
    @ApiOperation(value = "POS机初始化", notes = "POS机初始化", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/initPOS", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<InitPOSResponseBody> initPOS(@RequestBody ApiRequest<InitPOSRequestBody> apiRequest) {
        ApiResponse<InitPOSResponseBody> apiResponse = new ApiResponse<InitPOSResponseBody>();
        try {
            logger.info("---------------PosTakePosController initPOS Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            InitPOSResponseBody body = new InitPOSResponseBody();

            //1.校验数据合法性
            this.checkParams(apiRequest);

            posTakeTools.handleInitPOS(body,apiRequest.getBody());
            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(body);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new InitPOSResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new InitPOSResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------PosTakePosController initPOS End---------------");
        }
        return apiResponse;
    }

    /**
     * 用户密码登录
     */
    @ApiOperation(value = "用户密码登录", notes = "通過此接口可以让用户使用密码登录", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/login", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<LoginResponseBody> login(@RequestBody ApiRequest<LoginRequestBody> apiRequest) {
        ApiResponse<LoginResponseBody> apiResponse = new ApiResponse<LoginResponseBody>();
        try {
            logger.info("---------------PosTakePosController login Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            LoginResponseBody body = new LoginResponseBody();

            //1.校验数据合法性
            this.checkParams(apiRequest);

            posTakeTools.handleLogin(body,apiRequest.getBody());

            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(body);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new LoginResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new LoginResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------PosTakePosController login End---------------");
        }
        return apiResponse;
    }

    /**
     * 用户密码登录
     */
    @ApiOperation(value = "获取终端配置信息", notes = "返回：取货点ID、取货点名称、仓库ID、仓库名称、是否支持销售功能、是否支持盘点", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/getTerminalInformation", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<GetTerminalInformationResponseBody> getTerminalInformation(@RequestBody ApiRequest<GetTerminalInformationRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<GetTerminalInformationResponseBody> apiResponse = new ApiResponse<GetTerminalInformationResponseBody>();
        try {
            logger.info("---------------PosTakePosController getTerminalInformation Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            GetTerminalInformationResponseBody body = new GetTerminalInformationResponseBody();

            //1.校验数据合法性
            this.checkParams(apiRequest);

            posTakeTools.handleGetTerminalInformation(body,apiRequest.getBody(),request);

            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(body);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new GetTerminalInformationResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new GetTerminalInformationResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------PosTakePosController getTerminalInformation End---------------");
        }
        return apiResponse;
    }

    /**
     * 用户密码登录
     */
    @ApiOperation(value = "获取会员信息", notes = "返回：会员名称、会员等级、会员等级说明、会员身份（分销商等级）", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/getMemberProfileByPos", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<GetMemberProfileByPosResponseBody> getMemberProfileByPos(@RequestBody ApiRequest<GetMemberProfileByPosRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<GetMemberProfileByPosResponseBody> apiResponse = new ApiResponse<GetMemberProfileByPosResponseBody>();
        try {
            logger.info("---------------PosTakePosController getMemberProfileByPos Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            GetMemberProfileByPosResponseBody responseBody = new GetMemberProfileByPosResponseBody();

            //1.校验数据合法性
            this.checkParams(apiRequest);

            posTakeTools.handleGetMemberProfileByPos(responseBody,apiRequest.getBody(),request);

//            responseBody.setMemberLevelNote("购物享" +
//                    shopMemberLevel.getDiscountRate().multiply(BigDecimal.TEN).toString() +
//                    "折优惠,积分享受" + shopMemberLevel.getReturnTimes().toString() + "倍回馈");

            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new GetMemberProfileByPosResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new GetMemberProfileByPosResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------PosTakePosController getMemberProfileByPos End---------------");
        }
        return apiResponse;
    }

}
