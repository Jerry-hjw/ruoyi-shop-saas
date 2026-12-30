package com.ruoyi.shop.api.controller;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.github.xiaoymin.knife4j.annotations.ApiSort;
import com.ruoyi.model.api.v1.Head;
import com.ruoyi.model.api.v1.request.ApiRequest;
import com.ruoyi.model.api.v1.response.ApiResponse;
import com.ruoyi.model.exception.ApiException;
import com.ruoyi.shop.common.enums.ProductCategoryShowStatus;
import com.ruoyi.shop.domain.ShopBrand;
import com.ruoyi.shop.domain.ShopProductCategory;
import com.ruoyi.shop.model.api.request.body.GetBrandCategoryDetailRequestBody;
import com.ruoyi.shop.model.api.request.body.product.GetProductCategoryListRequestBody;
import com.ruoyi.shop.model.api.request.body.product.GetProductCategoryRequestBody;
import com.ruoyi.shop.model.api.response.body.GetBrandCategoryDetailModel;
import com.ruoyi.shop.model.api.response.body.GetBrandCategoryDetailResponseBody;
import com.ruoyi.shop.model.api.response.body.product.GetProductCategoryListResponseBody;
import com.ruoyi.shop.model.api.response.body.product.GetProductCategoryModel;
import com.ruoyi.shop.service.IShopBrandService;
import com.ruoyi.shop.service.IShopProductCategoryService;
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

import java.util.List;

@Api("商城前台分类接口")
@ApiSort(10)
@RestController
@RequestMapping("/category")
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class CategoryController extends BaseController {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private final IShopProductCategoryService iShopProductCategoryService;

    private final IShopBrandService iShopBrandService;

    /**
     * 获取分类
     */
    @ApiOperation(value = "获取分类", notes = "获取分类", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/getProductCategory", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<GetProductCategoryModel> getProductCategory(@RequestBody ApiRequest<GetProductCategoryRequestBody> apiRequest) {
        ApiResponse<GetProductCategoryModel> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------ProductCategoryController getProductCategory Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            GetProductCategoryModel body = new GetProductCategoryModel();

            // 获得分类列表（ParentId 為0表示：一級分類）
            LambdaQueryWrapper<ShopProductCategory> lqw = new LambdaQueryWrapper<>();
            lqw.eq(ShopProductCategory::getId, apiRequest.getBody().getId());
            lqw.eq(ShopProductCategory::getShowStatus, ProductCategoryShowStatus.SHOW.getCode());
            lqw.eq(ShopProductCategory::getNavStatus, ProductCategoryShowStatus.SHOW.getCode());
            lqw.orderByAsc(ShopProductCategory::getSort);
            ShopProductCategory shopProductCategory = iShopProductCategoryService.getOne(lqw);
            body.setIcon(shopProductCategory.getIcon());
            body.setId(shopProductCategory.getId());
            body.setName(shopProductCategory.getName());

            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(body);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new GetProductCategoryModel());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new GetProductCategoryModel());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------ProductCategoryController getProductCategory End---------------");
        }
        return apiResponse;
    }

    /**
     * 获取分类列表
     */
    @ApiOperation(value = "获取分类列表", notes = "通过此接口可获取分类列表", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/getProductCategoryList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<GetProductCategoryListResponseBody> getProductCategoryList(@RequestBody ApiRequest<GetProductCategoryListRequestBody> apiRequest) {
        ApiResponse<GetProductCategoryListResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------ProductCategoryController getProductCategoryList Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            GetProductCategoryListResponseBody body = new GetProductCategoryListResponseBody();

            // 获得分类列表（ParentId 為0表示：一級分類）
            LambdaQueryWrapper<ShopProductCategory> lqw = new LambdaQueryWrapper<>();
            lqw.eq(ShopProductCategory::getParentId, apiRequest.getBody().getParentId());
            lqw.eq(ShopProductCategory::getShowStatus, ProductCategoryShowStatus.SHOW.getCode());
            lqw.eq(ShopProductCategory::getNavStatus, ProductCategoryShowStatus.SHOW.getCode());
            lqw.orderByAsc(ShopProductCategory::getSort);
            List<ShopProductCategory> shopProductCategoryList = iShopProductCategoryService.list(lqw);
            String shopProductCategoryListJson = JSON.toJSONString(shopProductCategoryList);
            List<GetProductCategoryModel> getBrandCategoryListModels = JSON.parseArray(shopProductCategoryListJson, GetProductCategoryModel.class);
            body.setGetProductCategoryModelList(getBrandCategoryListModels);

            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(body);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new GetProductCategoryListResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new GetProductCategoryListResponseBody());
            return apiResponse;
        } finally {
//            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------ProductCategoryController getProductCategoryList End---------------");
        }
        return apiResponse;
    }

    /**
     * 获得一级分类品牌的列表
     */
    @ApiOperation(value = "获取一级分类含有品牌列表", notes = "通过此接口可获取一级分类含有品牌列表", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/getBrandCategoryDetail", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<GetBrandCategoryDetailResponseBody> getBrandCategoryDetail(@RequestBody ApiRequest<GetBrandCategoryDetailRequestBody> apiRequest) {
        ApiResponse<GetBrandCategoryDetailResponseBody> apiResponse = new ApiResponse<>();
        try {
            GetBrandCategoryDetailResponseBody getBrandCategoryDetailResponseBody = new GetBrandCategoryDetailResponseBody();
            //获得一级分类品牌的列表
            List<ShopBrand> shopBrandList = iShopBrandService.getBrandByProductCategoryId(apiRequest.getBody().getId());
            String shopBrandListJson = JSON.toJSONString(shopBrandList);
            List<GetBrandCategoryDetailModel> getBrandCategoryDetailModels = JSON.parseArray(shopBrandListJson, GetBrandCategoryDetailModel.class);
            getBrandCategoryDetailResponseBody.setGetBrandCategoryDetail(getBrandCategoryDetailModels);

            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(getBrandCategoryDetailResponseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new GetBrandCategoryDetailResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new GetBrandCategoryDetailResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------BrandCategoryController getBrandCategoryDetail End---------------");
        }
        return apiResponse;
    }

}
