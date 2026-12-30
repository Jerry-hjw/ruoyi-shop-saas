package com.ruoyi.shop.api.controller;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.github.xiaoymin.knife4j.annotations.ApiSort;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.model.api.v1.Head;
import com.ruoyi.model.api.v1.request.ApiRequest;
import com.ruoyi.model.api.v1.response.ApiResponse;
import com.ruoyi.model.exception.ApiException;
import com.ruoyi.shop.domain.ShopBrand;
import com.ruoyi.shop.domain.ShopProduct;
import com.ruoyi.shop.domain.ShopProductCategory;
import com.ruoyi.shop.domain.ShopRateTemplate;
import com.ruoyi.shop.model.ShopProductCategoryBrandModel;
import com.ruoyi.shop.model.api.request.body.GetBrandDetailRequestBody;
import com.ruoyi.shop.model.api.request.body.GetBrandListRequestBody;
import com.ruoyi.shop.model.api.request.body.GetDynamicBrandListRequestBody;
import com.ruoyi.shop.model.api.response.body.*;
import com.ruoyi.shop.service.IShopBrandService;
import com.ruoyi.shop.service.IShopProductCategoryService;
import com.ruoyi.shop.tools.BrandTools;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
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
 * 商品品牌
 * <p>
 * yongxuan.chen
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Api("商品品牌")
@ApiSort(3)
@RestController
@RequestMapping("/brand")
public class BrandController extends BaseController {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private final IShopBrandService iShopBrandService;
    private final IShopProductCategoryService productCategoryService;
    private final BrandTools brandTools;

    /**
     * 动态获取品牌列表
     */
    @ApiOperation(value = "动态获取品牌列表", notes = "动态获取品牌列表", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/getDynamicBrandList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<GetDynamicBrandListResponseBody> getDynamicBrandList(@RequestBody ApiRequest<GetDynamicBrandListRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<GetDynamicBrandListResponseBody> apiResponse = new ApiResponse<>();
        try {

            logger.info("---------------GoodsBrandController getDynamicBrandList Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            GetDynamicBrandListResponseBody responseBody = new GetDynamicBrandListResponseBody();

            // 1. 检查参数合法性
            this.checkParams(apiRequest);

            String keywords = apiRequest.getBody().getKeywords();
            Long[] categoryIdArray = apiRequest.getBody().getCategoryId();

            if (categoryIdArray != null && categoryIdArray.length > 0) {
                List<ShopProductCategoryBrandModel> productCategoryBrandModelList = this.brandTools.productCategoryBrandModelListFinalHandle(this.iShopBrandService.getProductCategoryBrandModelList(categoryIdArray));
                this.setResponseBrandModelList(responseBody, productCategoryBrandModelList);
            } else {
                if (StringUtils.isNotBlank(keywords)) {
                    LambdaQueryWrapper<ShopProductCategory> lqw = new LambdaQueryWrapper<>();
                    lqw.like(ShopProductCategory::getKeywords, keywords);
                    List<ShopProductCategory> categoryList = this.productCategoryService.list(lqw);
                    List<ShopProductCategoryBrandModel> productCategoryBrandModelList = this.brandTools.getBrandListByCategoryList(categoryList);
                    this.setResponseBrandModelList(responseBody, productCategoryBrandModelList);
                } else {
                    List<ShopProductCategoryBrandModel> productCategoryBrandModelList = this.brandTools.getAllBrandListByCategoryList();
                    this.setResponseBrandModelList(responseBody, productCategoryBrandModelList);
                }
            }

            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);

        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new GetDynamicBrandListResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new GetDynamicBrandListResponseBody());
            return apiResponse;
        } finally {
//            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------GoodsBrandController getDynamicBrandList End---------------");
        }

        return apiResponse;
    }

    /**
     * 获取品牌列表
     */
    @ApiOperation(value = "获取品牌列表", notes = "获取品牌列表", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/getBrandList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<GetBrandListResponseBody> getBrandList(@RequestBody ApiRequest<GetBrandListRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<GetBrandListResponseBody> apiResponse = new ApiResponse<>();
        try {

            logger.info("---------------GoodsBrandController getBrandList Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            GetBrandListResponseBody responseBody = new GetBrandListResponseBody();

            // 1. 检查参数合法性
            this.checkParams(apiRequest);

            String firstLetter = apiRequest.getBody().getFirstLetter();
            String brandName = apiRequest.getBody().getBrandName();
            Integer currentPage = apiRequest.getBody().getCurrentPage();
            Integer pageSize = apiRequest.getBody().getPageSize();

            // 查询并设置 responseBody
            this.setResponseBrandModelList(responseBody, firstLetter, brandName, currentPage, pageSize);

            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);

        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new GetBrandListResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new GetBrandListResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------GoodsBrandController getBrandList End---------------");
        }

        return apiResponse;
    }

    /**
     * 获取订单列表信息的api
     */
    @ApiOperation(value = "品牌详情", notes = "通过传输品牌id来获取应对的品牌内容", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/getBrandDetail", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<GetBrandDetailResponseBody> getBrandDetail(@RequestBody ApiRequest<GetBrandDetailRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<GetBrandDetailResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------GoodsBrandController getBrandDetail Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));
            GetBrandDetailResponseBody responseBody = new GetBrandDetailResponseBody();

            // 1. 检查参数合法性
            this.checkParams(apiRequest);

            ShopBrand brand = this.iShopBrandService.getShopBrandById(apiRequest.getBody().getId());
            responseBody.setId(brand.getId());
            responseBody.setName(brand.getName());
            responseBody.setPic(brand.getBigPic());
            responseBody.setLogo(brand.getLogo());
            responseBody.setPcPic(brand.getPcBigPic());
            responseBody.setProductCount(brand.getProductCount());

            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);

        } catch (ApiException e) {
            logger.info(e.getMessage());

            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new GetBrandDetailResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.info(e.getMessage());
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new GetBrandDetailResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------GoodsBrandController getBrandDetail End---------------");
        }
        return apiResponse;
    }


    /**
     * 查询并设置 responseBody
     */
    private void setResponseBrandModelList(GetBrandListResponseBody responseBody, String firstLetter, String brandName,
                                           Integer currentPage, Integer pageSize) {

        TableDataInfo tableDataInfo = this.iShopBrandService.getBrandList(firstLetter, brandName, pageSize, currentPage);
        List<ShopBrand> brandList = (List<ShopBrand>) tableDataInfo.getRows();

        List<ShopBrandModel> brandModelList = new ArrayList<>();
        ShopBrandModel brandModel;
        for (ShopBrand shopBrand : brandList) {
            brandModel = new ShopBrandModel();
            brandModel.setId(shopBrand.getId());
            brandModel.setLogo(shopBrand.getLogo());
            brandModel.setPic(shopBrand.getBigPic());
            brandModel.setPcPic(shopBrand.getPcBigPic());
            brandModel.setName(shopBrand.getName());
            brandModel.setProductCount(shopBrand.getProductCount());
            brandModelList.add(brandModel);
        }

        responseBody.setGetBrandList(brandModelList);
        responseBody.setTotal(tableDataInfo.getTotal());
    }

    private void setResponseBrandModelList(GetDynamicBrandListResponseBody responseBody, List<ShopProductCategoryBrandModel> productCategoryBrandModelList) {
        List<ShopBrandModel> brandModelList = new ArrayList<>();
        ShopBrandModel brandModel;
        for (ShopProductCategoryBrandModel shopBrand : productCategoryBrandModelList) {
            brandModel = new ShopBrandModel();
            brandModel.setId(shopBrand.getBrandId());
            brandModel.setName(shopBrand.getBrandName());
            brandModelList.add(brandModel);
        }
        responseBody.setGetBrandList(brandModelList);
    }

    private List<BrandProductModel> getProductListModels(List<ShopProduct> shopBrandLists) {
        List<BrandProductModel> brandProductModelList = new ArrayList<>();
        for (ShopProduct shopProduct : shopBrandLists) {
            BrandProductModel brandProductModel = new BrandProductModel();
            BeanUtils.copyProperties(shopProduct, brandProductModel);
            brandProductModelList.add(brandProductModel);
        }
        return brandProductModelList;
    }

}
