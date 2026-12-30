package com.ruoyi.shop.api.controller;

import com.alibaba.fastjson.JSON;
import com.github.pagehelper.Page;
import com.github.xiaoymin.knife4j.annotations.ApiSort;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.core.domain.model.ShopMemberModel;
import com.ruoyi.common.utils.bean.BeanUtils;
import com.ruoyi.model.api.v1.Head;
import com.ruoyi.model.api.v1.request.ApiRequest;
import com.ruoyi.model.api.v1.response.ApiResponse;
import com.ruoyi.model.exception.ApiException;
import com.ruoyi.shop.common.enums.ProductType;
import com.ruoyi.shop.common.enums.SpecTypeEnum;
import com.ruoyi.shop.common.enums.WarehouseTypeEnum;
import com.ruoyi.shop.domain.ShopActivity;
import com.ruoyi.shop.domain.ShopSuperWarehouse;
import com.ruoyi.shop.model.activity.ProductDetailModel;
import com.ruoyi.shop.model.api.request.body.GetActivityDetailRequestBody;
import com.ruoyi.shop.model.api.request.body.GetActivityListRequestBody;
import com.ruoyi.shop.model.api.request.body.GetActivityProductListRequestBody;
import com.ruoyi.shop.model.api.request.body.activity.GetProductDetailRequestBody;
import com.ruoyi.shop.model.api.response.body.*;
import com.ruoyi.shop.model.api.response.body.activity.GetProductDetailResponseBody;
import com.ruoyi.shop.service.*;
import com.ruoyi.shop.utils.CommonUtils;
import com.ruoyi.shop.utils.TaxUtil;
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

import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Api("精选活动相关接口")
@ApiSort(9)
@RestController
@RequestMapping("/activity")
public class ActivityController extends BaseController{

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    private IShopActivityService iShopActivityService;

    @Autowired
    private IShopActivityProductService iShopActivityProductService;

    @Autowired
    private IShopActivitySkuService iShopActivitySkuService;

    @Autowired
    private IShopRateService shopRateService;

    @Autowired
    private IShopProductService shopProductService;

    /**
     * 获取精选活动列表
     */
    @ApiOperation(value = "获取精选活动列表", notes = "通过此接口可获取精选活动", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/getActivityList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<GetActivityListResponseBody> getActivityList(@RequestBody ApiRequest<GetActivityListRequestBody> apiRequest) {
        ApiResponse<GetActivityListResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------ActivityController getActivityList Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            GetActivityListResponseBody body = new GetActivityListResponseBody();
            //获得精选活动
            List<ShopActivity> shopActivityList = iShopActivityService.getActivityList(apiRequest.getBody().getCurrentPage(),apiRequest.getBody().getPageSize());
            int totalCount = iShopActivityService.getTotalCount();
            List<ActivityModel> activityListModel = new ArrayList<>();
            ActivityModel model;
            boolean isMoblie = CommonUtils.JudgeIsMoblie();
            for(ShopActivity shopActivity:shopActivityList){
                model = new ActivityModel();
                model.setId(shopActivity.getId());
                model.setLogo(shopActivity.getLogo());
                model.setTitle(shopActivity.getTitle());
                if(isMoblie){
                    model.setBigPic(shopActivity.getBigPic());
                }else{
                    model.setBigPic(shopActivity.getPcBigPic());
                }
                activityListModel.add(model);
            }
            body.setGetActivityList(activityListModel);
            body.setTotalCount(totalCount);

            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(body);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new GetActivityListResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new GetActivityListResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------ActivityController getActivityList End---------------");
        }
        return apiResponse;
    }

    /**
     * 获取对应精选活动详情
     */
    @ApiOperation(value = "获取精选活动商品列表", notes = "通过此接口可获取精选活动商品列表", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/getActivityDetail", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<GetActivityDetailResponseBody> getActivityDetail(@RequestBody ApiRequest<GetActivityDetailRequestBody> apiRequest) {
        ApiResponse<GetActivityDetailResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------ActivityController getActivityDetail Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));
            GetActivityDetailResponseBody body = new GetActivityDetailResponseBody();
            //获得精选活动商品
            ShopActivity shopActivity = iShopActivityService.getById(apiRequest.getBody().getId());
            body.setId(shopActivity.getId());
            body.setTitle(shopActivity.getTitle());
            body.setLogo(shopActivity.getLogo());
            body.setBigPic(shopActivity.getBigPic());
            body.setPcBigPic(shopActivity.getPcBigPic());
            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(body);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new GetActivityDetailResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new GetActivityDetailResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------ActivityController getActivityDetail End---------------");
        }
        return apiResponse;
    }

    /**
     * 获取精选活动商品列表
     */
    @ApiOperation(value = "获取精选活动商品列表", notes = "通过此接口可获取精选活动商品列表", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/getActivityProductList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<GetActivityProductListResponseBody> getActivityProductList(@RequestBody ApiRequest<GetActivityProductListRequestBody> apiRequest) {
        ApiResponse<GetActivityProductListResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------ActivityController getActivityProductList Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            GetActivityProductListResponseBody body = new GetActivityProductListResponseBody();
            //获得精选活动商品
            Page<Map<String,Object>> activityProductList = (Page<Map<String, Object>>) iShopActivityProductService.getActivityProductList(apiRequest.getBody().getId(),apiRequest.getBody().getCurrentPage(),apiRequest.getBody().getPageSize());
            body.setTotalCount(activityProductList.getTotal());
            String activityProductListJson = JSON.toJSONString(activityProductList);
            List<ActivityProductModel> activityProductModelList = JSON.parseArray(activityProductListJson, ActivityProductModel.class);
            body.setList(activityProductModelList);

            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(body);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new GetActivityProductListResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new GetActivityProductListResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------ActivityController getActivityProductList End---------------");
        }
        return apiResponse;
    }


    /**
     * 获取商品详情
     */
    @ApiOperation(value = "获取精选活动商品详情", notes = "通过此接口可获取商品详情", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/getProductDetail", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<GetProductDetailResponseBody> getProductDetail(@RequestBody ApiRequest<GetProductDetailRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<GetProductDetailResponseBody> apiResponse = new ApiResponse<GetProductDetailResponseBody>();
        try {
            logger.info("---------------ProductController getProductDetail Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            GetProductDetailResponseBody responseBody = new GetProductDetailResponseBody();

            ShopMemberModel shopMemberModel = null;
            LoginUser loginUser = this.tokenService.getLoginUser(request);
            if (loginUser != null && loginUser.getShopMemberModel() != null) {
                shopMemberModel = loginUser.getShopMemberModel();
            }
            // 1. 检查参数合法性
            this.checkParams(apiRequest);

            //2. 获取商品详情基本信息
            ProductDetailModel productDetailModel = iShopActivityProductService.getProductDetailById(apiRequest.getBody().getId());
            //添加默认价格的预计税费
            if (ProductType.SINGPRODUCT.getCode().equals(productDetailModel.getProductType())) {
                ShopSuperWarehouse shopSuperWarehouse = shopProductService.getShopSuperWarehouse(productDetailModel.getId(), productDetailModel.getWarehouseType());
                if (shopSuperWarehouse != null && shopSuperWarehouse.getPrice() != null) {
                    productDetailModel.setRateTemplateId(shopSuperWarehouse.getRateTemplateId());
                    //活动商品的零售价根据所在仓库类型设置
                    if(shopMemberModel != null && shopMemberModel.getFranchiseeType() != -1){
                        productDetailModel.setOriginalPrice(shopSuperWarehouse.getPrice());
                    }else{
                        productDetailModel.setOriginalPrice(shopSuperWarehouse.getOriginalPrice());
                    }
                }
            }

            BeanUtils.copyNotNullProperties(productDetailModel,responseBody);
            boolean isMoblie = CommonUtils.JudgeIsMoblie();
            if(isMoblie){
                responseBody.setDetailHtml(productDetailModel.getDetailMobileHtml());
            }else{
                responseBody.setDetailHtml(productDetailModel.getDetailHtml());
            }
            //3.判断商品是多规格还是无规格
            if(SpecTypeEnum.NOTNULL.getCode().equals(productDetailModel.getSpecType())){
                responseBody.setGetProductDetailSkuModelList(iShopActivitySkuService.getProductDetailSkuModel(apiRequest.getBody().getId()));
            }
            TaxUtil.setShopRate(shopRateService.getByRateTemplateId(productDetailModel.getRateTemplateId()));
            responseBody.setTax((TaxUtil.calcSellPrice(responseBody.getPrice(), WarehouseTypeEnum.convert(productDetailModel.getWarehouseType()))).subtract(responseBody.getPrice()));
            //添加计量单位
            responseBody.setUnit(this.getUnitName(productDetailModel.getErpUnitId()));

            //销量
            int sales = productDetailModel.getCount() - productDetailModel.getStock().intValue();
            responseBody.setSales(Math.max(sales, 0));

            //轮播图
            if (StringUtils.isNotEmpty(productDetailModel.getAlbumPics())) {
                responseBody.setPic(productDetailModel.getPic() + "," + productDetailModel.getAlbumPics());
            } else {
                responseBody.setPic(productDetailModel.getPic());
            }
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

}
