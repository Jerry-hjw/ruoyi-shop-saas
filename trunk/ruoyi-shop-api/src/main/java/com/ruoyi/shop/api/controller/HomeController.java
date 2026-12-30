package com.ruoyi.shop.api.controller;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.github.xiaoymin.knife4j.annotations.ApiSort;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.utils.ServletUtils;
import com.ruoyi.common.utils.bean.BeanUtils;
import com.ruoyi.erp.service.IErpInventoryService;
import com.ruoyi.framework.web.service.TokenService;
import com.ruoyi.model.api.v1.Head;
import com.ruoyi.model.api.v1.request.ApiRequest;
import com.ruoyi.model.api.v1.response.ApiResponse;
import com.ruoyi.model.exception.ApiException;
import com.ruoyi.shop.common.enums.FranchiseeTypeEnum;
import com.ruoyi.shop.domain.ShopAdvertisement;
import com.ruoyi.shop.domain.ShopProductCategory;
import com.ruoyi.shop.form.H5ProductQueryForm;
import com.ruoyi.shop.model.GetRecommendModel;
import com.ruoyi.shop.model.api.request.body.GetAdListRequestBody;
import com.ruoyi.shop.model.api.request.body.GetCategoryListRequestBody;
import com.ruoyi.shop.model.api.request.body.GetNewProductListRequestBody;
import com.ruoyi.shop.model.api.request.body.GetRecommendListRequestBody;
import com.ruoyi.shop.model.api.response.body.*;
import com.ruoyi.shop.service.*;
import com.ruoyi.shop.utils.CommonUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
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

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

/**
 * 首页轮播图广告相关接口
 */
@Api("首页轮播图")
@ApiSort(1)
@RestController
@RequestMapping("/home")
public class HomeController extends BaseController {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    private TokenService tokenService;

    @Autowired
    private IShopAdvertisementService iShopAdvertisementService;

    @Autowired
    private IShopProductCategoryService shopProductCategoryService;

    @Autowired
    private IShopProductService iShopProductService;

    @Autowired
    private IShopHomeRecommendProductService shopHomeRecommendProductService;

    @Autowired
    private IShopHomeNewProductService shopHomeNewProductService;

    @Autowired
    private IShopHotKeywordsService shopHotKeywordsService;

    @Autowired
    private IErpInventoryService erpInventoryService;

    /**
     * 获取首页轮播图广告（PC）
     */
    @ApiOperation(value = "获取首页轮播图广告接口（PC）", notes = "通过此接口可获取首页轮播图广告（PC）", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/getPcAdList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<GetAdListResponseBody> getPcAdList(@RequestBody ApiRequest<GetAdListRequestBody> apiRequest) {
        ApiResponse<GetAdListResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------HomepageAdsController getPcAdList Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            GetAdListResponseBody body = new GetAdListResponseBody();
            // 获得首页轮播图
            List<ShopAdvertisement> shopAdvertisementList = this.iShopAdvertisementService.list(new LambdaQueryWrapper<ShopAdvertisement>()
                    .eq(ShopAdvertisement::getPosition, apiRequest.getBody().getPosition())
                    .eq(ShopAdvertisement::getStatus, 0)
                    .orderByAsc(ShopAdvertisement::getSort)
            );
            List<GetShopAdvertisementModel> h5ModelList = new LinkedList<>();
            GetShopAdvertisementModel h5Model;
            for (ShopAdvertisement shopAdvertisement : shopAdvertisementList) {
                h5Model = new GetShopAdvertisementModel();
                h5Model.setPicture(shopAdvertisement.getPicture());
                h5Model.setId(shopAdvertisement.getId());
                h5Model.setType(shopAdvertisement.getType());
                h5Model.setTypeContent(shopAdvertisement.getTypeContent());

                h5ModelList.add(h5Model);
            }
            body.setAdList(h5ModelList);
            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(body);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new GetAdListResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new GetAdListResponseBody());
            return apiResponse;
        } finally {
//            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------HomepageAdsController getPcAdList End---------------");
        }
        return apiResponse;
    }

    /**
     * 获取首页轮播图广告
     */
    @ApiOperation(value = "获取首页轮播图广告接口", notes = "通过此接口可获取首页轮播图广告", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/getAdList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<GetAdListResponseBody> getAdList(@RequestBody ApiRequest<GetAdListRequestBody> apiRequest) {
        ApiResponse<GetAdListResponseBody> apiResponse = new ApiResponse<GetAdListResponseBody>();
        try {
            logger.info("---------------HomepageAdsController getAdList Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            GetAdListResponseBody body = new GetAdListResponseBody();
            //获得首页轮播图
            List<ShopAdvertisement> shopAdvertisements = iShopAdvertisementService.getAdList();
            List<GetShopAdvertisementModel> getShopAdvertisementModels = new LinkedList<>();
            for (ShopAdvertisement shopAdvertisement : shopAdvertisements) {
                GetShopAdvertisementModel getShopAdvertisementModel = new GetShopAdvertisementModel();
                getShopAdvertisementModel.setPicture(shopAdvertisement.getPicture());
                getShopAdvertisementModel.setId(shopAdvertisement.getId());
                getShopAdvertisementModel.setType(shopAdvertisement.getType());
                getShopAdvertisementModel.setTypeContent(shopAdvertisement.getTypeContent());
                getShopAdvertisementModels.add(getShopAdvertisementModel);
            }
            body.setAdList(getShopAdvertisementModels);
            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(body);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new GetAdListResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new GetAdListResponseBody());
            return apiResponse;
        } finally {
//            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------HomepageAdsController getAdList End---------------");
        }
        return apiResponse;
    }

    /**
     * 获取首页商品分类接口
     */
    @ApiOperation(value = "获取首页商品分类接口", notes = "通過此接口可以获取首页商品分类", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/getCategoryList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<GetCategoryListResponseBody> getCategoryList(@RequestBody ApiRequest<GetCategoryListRequestBody> apiRequest) {
        ApiResponse<GetCategoryListResponseBody> apiResponse = new ApiResponse<GetCategoryListResponseBody>();
        try {
            logger.info("---------------ProductCategoryController getCategoryList Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            GetCategoryListResponseBody body = new GetCategoryListResponseBody();
            List<ShopProductCategory> shopProductCategories = shopProductCategoryService.getProductCateGoryByIndex();
            body.setProductCateGoryModelList(ShopProductCategoryToModel(shopProductCategories));
            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(body);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new GetCategoryListResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new GetCategoryListResponseBody());
            return apiResponse;
        } finally {
//            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------ProductCategoryController getCategoryList End---------------");
        }
        return apiResponse;
    }

    public List<GetCategoryListModel> ShopProductCategoryToModel(List<ShopProductCategory> shopProductCategories) {
        GetCategoryListModel model;
        List<GetCategoryListModel> productCateGoryModels = new ArrayList<GetCategoryListModel>();
        for (ShopProductCategory shopProductCategory : shopProductCategories) {
            model = new GetCategoryListModel();
            BeanUtils.copyNotNullProperties(shopProductCategory, model);
            productCateGoryModels.add(model);
        }
        return productCateGoryModels;
    }

    /**
     * 获取新品推荐
     */
    @ApiOperation(value = "获取新品推荐接口", notes = "通过此接口可获取新品推荐", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/getNewProductList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<GetNewProductListResponseBody> getNewProductList(@RequestBody ApiRequest<GetNewProductListRequestBody> apiRequest) {
        ApiResponse<GetNewProductListResponseBody> apiResponse = new ApiResponse<GetNewProductListResponseBody>();
        try {
            logger.info("---------------HomepageAdsController getNewProductList Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            GetNewProductListResponseBody body = new GetNewProductListResponseBody();

            // 1. 检查参数合法性
            this.checkParams(apiRequest);

            // 2. 初始化查询条件FORM
            H5ProductQueryForm queryForm = this.initQueryForm(apiRequest.getBody());

            // 3. 查询
            TableDataInfo tableDataInfo = this.shopHomeNewProductService.getRecommendList(queryForm);
            List<GetRecommendModel> shopHomeRecommendProductList = (List<GetRecommendModel>) tableDataInfo.getRows();

//            String jsonStr = JSON.toJSONString(shopHomeRecommendProductList);
//            List<GetNewProductListModel> getNewProductListModels = JSON.parseArray(jsonStr, GetNewProductListModel.class);

            Integer franchiseeType = CommonUtils.getFranchiseeType(this.tokenService.getLoginUser(ServletUtils.getRequest()));
            List<GetNewProductListModel> h5ModelList = new ArrayList<>();
            GetNewProductListModel h5Model;
            for (GetRecommendModel model : shopHomeRecommendProductList) {
                h5Model = new GetNewProductListModel();
                h5Model.setId(model.getId());
                h5Model.setPic(model.getPic());
                h5Model.setOriginalPrice(model.getOriginalPrice());
                h5Model.setSubTitle(model.getSubTitle());
                h5Model.setWarehouseType(model.getWarehouseType());
                h5Model.setName(model.getName());
                h5Model.setStockQuantity(model.getStockQuantity() == null ? 0 : model.getStockQuantity());
                if (franchiseeType == FranchiseeTypeEnum.SENIOR_FRANCHISEE.getCode().intValue()) {
                    h5Model.setPrice(model.getSecAgentPrice());
                } else if (franchiseeType == FranchiseeTypeEnum.JUNIOR_FRANCHISEE.getCode().intValue()) {
                    h5Model.setPrice(model.getAgentPrice());
                }else if (franchiseeType == FranchiseeTypeEnum.REGIONAL_FRANCHISEE.getCode().intValue()) {
                    h5Model.setPrice(model.getRegionalAgentPrice());
                }else if (franchiseeType == FranchiseeTypeEnum.PROVINCIAL_FRANCHISEE.getCode().intValue()) {
                    h5Model.setPrice(model.getProvincialAgentPrice());
                } else {
                    h5Model.setPrice(model.getPrice());
                }
                h5Model.setIsCollection(model.getIsCollection() == null ? 1 : model.getIsCollection());
                h5ModelList.add(h5Model);
            }

            // 4. 设置 responseBody
            body.setTotal(tableDataInfo.getTotal());
            body.setGetNewProductList(h5ModelList);

            // 5.将查询商品添加到HotKeyword表中
            if (apiRequest.getBody().getClickSearch() != null && apiRequest.getBody().getClickSearch()) {
                shopHotKeywordsService.handleHotKeywords(apiRequest.getBody().getSearchValue());
            }

            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(body);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new GetNewProductListResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new GetNewProductListResponseBody());
            return apiResponse;
        } finally {
//            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------HomepageAdsController getNewProductList End---------------");
        }
        return apiResponse;
    }

    private H5ProductQueryForm initQueryForm(GetNewProductListRequestBody requestBody) {
        H5ProductQueryForm queryForm = new H5ProductQueryForm();
        if (requestBody.getWarehouseType() != null && requestBody.getWarehouseType().length > 0) {
            queryForm.setWarehouseTypeArray(requestBody.getWarehouseType());
        }
        if (requestBody.getBrandId() != null && requestBody.getBrandId().length > 0) {
            queryForm.setBrandIdArray(requestBody.getBrandId());
        }
        queryForm.setPageSize(requestBody.getPageSize());
        queryForm.setCurrentPage(requestBody.getCurrentPage());
        queryForm.setSortBySalesDesc(requestBody.getIsSortBySales());
        queryForm.setSortByPriceAsc(requestBody.getIsSortByPriceAsc());
//        queryForm.setCategoryId(requestBody.getCategoryId());

        if (StringUtils.isNotBlank(requestBody.getSearchValue())) {
            queryForm.setSearchValue(requestBody.getSearchValue());
        }

        return queryForm;
    }

    /**
     * 获取人气推荐
     */
    @ApiOperation(value = "获取人气推荐接口", notes = "通过此接口可获取人气推荐", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/getRecommendList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<GetRecommendListResponseBody> getRecommendProductList(@RequestBody ApiRequest<GetRecommendListRequestBody> apiRequest) {
        ApiResponse<GetRecommendListResponseBody> apiResponse = new ApiResponse<GetRecommendListResponseBody>();
        try {
            logger.info("---------------HomepageAdsController getRecommendProductList Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            GetRecommendListResponseBody body = new GetRecommendListResponseBody();
            //获得人气推荐
            GetRecommendListRequestBody getRecommendListRequestBody = apiRequest.getBody();
            TableDataInfo tableDataInfo = shopHomeRecommendProductService.getRecommendList(getRecommendListRequestBody.getPageSize(), getRecommendListRequestBody.getCurrentPage());
            List<GetRecommendModel> shopHomeRecommendProductList = (List<GetRecommendModel>) tableDataInfo.getRows();

            Integer franchiseeType = CommonUtils.getFranchiseeType(this.tokenService.getLoginUser(ServletUtils.getRequest()));
            List<GetRecommendListModel> h5ModelList = new ArrayList<>();
            GetRecommendListModel h5Model;
            for (GetRecommendModel model : shopHomeRecommendProductList) {
                h5Model = new GetRecommendListModel();
                h5Model.setId(model.getId());
                h5Model.setPic(model.getPic());
                h5Model.setOriginalPrice(model.getOriginalPrice());
                h5Model.setSubTitle(model.getSubTitle());
                h5Model.setWarehouseType(model.getWarehouseType());
                h5Model.setName(model.getName());
                h5Model.setStockQuantity(model.getStockQuantity() == null ? 0 : model.getStockQuantity());
                if (franchiseeType == FranchiseeTypeEnum.SENIOR_FRANCHISEE.getCode().intValue()) {
                    h5Model.setPrice(model.getSecAgentPrice());
                } else if (franchiseeType == FranchiseeTypeEnum.JUNIOR_FRANCHISEE.getCode().intValue()) {
                    h5Model.setPrice(model.getAgentPrice());
                }else if (franchiseeType == FranchiseeTypeEnum.REGIONAL_FRANCHISEE.getCode().intValue()) {
                    h5Model.setPrice(model.getRegionalAgentPrice());
                }else if (franchiseeType == FranchiseeTypeEnum.PROVINCIAL_FRANCHISEE.getCode().intValue()) {
                    h5Model.setPrice(model.getProvincialAgentPrice());
                } else {
                    h5Model.setPrice(model.getPrice());
                }
                h5Model.setIsCollection(model.getIsCollection() == null ? 1 : model.getIsCollection());
                h5ModelList.add(h5Model);
            }

            body.setGetRecommendList(h5ModelList);
            body.setTotal(tableDataInfo.getTotal());

            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(body);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new GetRecommendListResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new GetRecommendListResponseBody());
            return apiResponse;
        } finally {
//            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------HomepageAdsController getRecommendList End---------------");
        }
        return apiResponse;
    }

}

