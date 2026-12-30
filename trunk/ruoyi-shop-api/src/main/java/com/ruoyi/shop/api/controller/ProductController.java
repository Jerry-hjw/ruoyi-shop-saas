package com.ruoyi.shop.api.controller;

import com.alibaba.fastjson.JSON;
import com.github.xiaoymin.knife4j.annotations.ApiSort;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.core.domain.model.ShopMemberModel;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.CommonIsStatus;
import com.ruoyi.common.utils.ServletUtils;
import com.ruoyi.erp.service.IErpInventoryService;
import com.ruoyi.model.api.v1.Head;
import com.ruoyi.model.api.v1.request.ApiRequest;
import com.ruoyi.model.api.v1.response.ApiResponse;
import com.ruoyi.model.exception.ApiException;
import com.ruoyi.shop.api.tools.ShopProductApiTools;
import com.ruoyi.shop.common.enums.*;
import com.ruoyi.shop.domain.*;
import com.ruoyi.shop.form.H5ProductQueryForm;
import com.ruoyi.shop.model.ShopCateProductDetailModel;
import com.ruoyi.shop.model.ShopProductAttributeAndValueModel;
import com.ruoyi.shop.domain.ShopProductAttributeValue;
import com.ruoyi.shop.model.ShopProductDetailModel;
import com.ruoyi.shop.model.api.request.body.GetDynamicQueryObjectRequestBody;
import com.ruoyi.shop.model.api.request.body.product.GetCateProductByHomeRequestBody;
import com.ruoyi.shop.model.api.request.body.product.GetHotKeywordRequestBody;
import com.ruoyi.shop.model.api.request.body.product.GetProductByKeywordRequestBody;
import com.ruoyi.shop.model.api.request.body.product.GetProductDetailRequestBody;
import com.ruoyi.shop.model.api.request.body.GetWarehouseProductRequestBody;
import com.ruoyi.shop.model.api.response.body.product.*;
import com.ruoyi.shop.model.common.DynamicSearchModel;
import com.ruoyi.shop.service.*;
import com.ruoyi.shop.tools.ProductTools;
import com.ruoyi.shop.utils.CommonUtils;
import com.ruoyi.shop.utils.TaxUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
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
import java.util.ArrayList;
import java.util.List;

/**
 * 商品相关接口
 */
@Api("商品相关接口")
@ApiSort(1)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/product")
public class ProductController extends BaseController {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private final ShopProductApiTools shopProductApiTools;

    /**
     * 搜索商品列表（所有含有搜索条件的 H5 页面都用该方法）
     */
    @ApiOperation(value = "搜索商品列表", notes = "通过此接口可获取搜索商品列表", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/getSearchProduct", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<GetProductListResponseBody> getSearchProduct(@RequestBody ApiRequest<GetWarehouseProductRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<GetProductListResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------ProductController getSearchProduct Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            GetProductListResponseBody responseBody = new GetProductListResponseBody();

            this.shopProductApiTools.handleGetSearchProduct(responseBody,apiRequest.getBody(),request);

            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new GetProductListResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new GetProductListResponseBody());
            return apiResponse;
        } finally {
//            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------ProductController getSearchProduct End---------------");
        }
        return apiResponse;
    }

    /**
     * 获取动态查询对象
     */
    @ApiOperation(value = "获取动态查询对象", notes = "获取动态查询对象", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/getDynamicQueryObject", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<GetDynamicQueryObjectResponseBody> getDynamicQueryObject(@RequestBody ApiRequest<GetDynamicQueryObjectRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<GetDynamicQueryObjectResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------ProductController getDynamicQueryObject Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            GetDynamicQueryObjectResponseBody responseBody = new GetDynamicQueryObjectResponseBody();

            this.shopProductApiTools.handleGetDynamicQueryObject(responseBody,apiRequest.getBody(),request);

            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);

        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new GetDynamicQueryObjectResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new GetDynamicQueryObjectResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------ProductController getDynamicQueryObject End---------------");
        }
        return apiResponse;
    }

    /**
     * 获取商品详情
     */
    @ApiOperation(value = "获取商品详情", notes = "通过此接口可获取商品详情", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/getProductDetail", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<GetProductDetailResponseBody> getProductDetail(@RequestBody ApiRequest<GetProductDetailRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<GetProductDetailResponseBody> apiResponse = new ApiResponse<GetProductDetailResponseBody>();
        try {
            logger.info("---------------ProductController getProductDetail Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            GetProductDetailResponseBody responseBody = new GetProductDetailResponseBody();

            this.shopProductApiTools.handleGetProductDetail(responseBody,apiRequest.getBody(),request);

            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new GetProductDetailResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new GetProductDetailResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------ProductController getProductDetail End---------------");
        }
        return apiResponse;
    }

    /**
     * 获取热门关键字列表
     */
    @ApiOperation(value = "获取热门关键字列表", notes = "获取热门关键字列表", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/getHotKeyword", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<GetHotKeywordResponseBody> getHotKeyword(@RequestBody ApiRequest<GetHotKeywordRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<GetHotKeywordResponseBody> apiResponse = new ApiResponse<GetHotKeywordResponseBody>();
        try {
            logger.info("---------------ProductController getHotKeyword Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            GetHotKeywordResponseBody responseBody = new GetHotKeywordResponseBody();

            this.shopProductApiTools.handleGetHotKeyword(responseBody,apiRequest.getBody(),request);

            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new GetHotKeywordResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new GetHotKeywordResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------ProductController getHotKeyword End---------------");
        }
        return apiResponse;
    }



    /**
     * 获取首页显示的两个分类
     */
    @ApiOperation(value = "获取首页显示的两个分类", notes = "通过此接口可获取首页显示的两个分类", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/getCateProductByHome", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<GetCateProductByHomeResponseBody> getCateProductByHome(@RequestBody ApiRequest<GetCateProductByHomeRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<GetCateProductByHomeResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------ProductController getCateProductByHome Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            GetCateProductByHomeResponseBody responseBody = new GetCateProductByHomeResponseBody();

            this.shopProductApiTools.handleGetCateProductByHome(responseBody,apiRequest.getBody(),request);

            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new GetCateProductByHomeResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new GetCateProductByHomeResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------ProductController getCateProductByHome End---------------");
        }
        return apiResponse;
    }

}
