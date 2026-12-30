package com.ruoyi.shop.api.controller;


import com.alibaba.fastjson.JSON;
import com.github.pagehelper.PageHelper;
import com.github.xiaoymin.knife4j.annotations.ApiSort;
import com.ruoyi.common.enums.SecondkillActivityTimeStatusEnums;
import com.ruoyi.common.utils.bean.BeanUtils;
import com.ruoyi.model.api.v1.Head;
import com.ruoyi.model.api.v1.request.ApiRequest;
import com.ruoyi.model.api.v1.response.ApiResponse;
import com.ruoyi.model.exception.ApiException;
import com.ruoyi.shop.common.enums.ProductType;
import com.ruoyi.shop.common.enums.SpecTypeEnum;
import com.ruoyi.shop.common.enums.WarehouseTypeEnum;
import com.ruoyi.shop.domain.ShopSecondkillActivityTime;
import com.ruoyi.shop.domain.ShopSuperWarehouse;
import com.ruoyi.shop.model.activity.ProductDetailModel;
import com.ruoyi.shop.model.api.request.body.GetSecKillProductListRequestBody;
import com.ruoyi.shop.model.api.request.body.GetSeckillTimeListRequestBody;
import com.ruoyi.shop.model.api.request.body.activity.GetProductDetailRequestBody;
import com.ruoyi.shop.model.api.response.body.GetSeckillProductListResponseBody;
import com.ruoyi.shop.model.api.response.body.GetSeckillTimeListResponseBody;
import com.ruoyi.shop.model.api.response.body.SecKillProductModel;
import com.ruoyi.shop.model.api.response.body.activity.GetProductDetailResponseBody;
import com.ruoyi.shop.model.seckill.SeckillTimeModel;
import com.ruoyi.shop.service.*;
import com.ruoyi.shop.utils.CommonUtils;
import com.ruoyi.shop.utils.TaxUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 秒杀活动相关接口
 *
 * @author Ben
 */
@Api("秒杀活动相关接口")
@ApiSort(6)
@RestController
@RequestMapping("/seckill")
public class SeckillController extends BaseController {
    private final Logger logger = LoggerFactory.getLogger(this.getClass());
    @Autowired
    private IShopSecondkillActivityService shopSecondkillActivityService;
    @Autowired
    private IShopSecondkillActivityTimeService shopSecondkillActivityTimeService;
    @Autowired
    private IShopSeckillActivityTimeProductService shopSeckillActivityTimeProductService;
    @Autowired
    private IShopSeckillActivityTimeSkuService shopSeckillActivityTimeSkuService;
    @Autowired
    private IShopRateService shopRateService;
    @Autowired
    private IShopProductService shopProductService;

    /**
     * 根据限时活动时间段ID获取秒杀活动商品列表
     */
    @ApiOperation(value = "根据限时活动时间段ID获取秒杀活动商品列表", notes = "当id为空时，表示获取当前时间的秒杀活动商品(主要用于首页展示)", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/getSeckillProductList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<GetSeckillProductListResponseBody> getSeckillProductList(@RequestBody ApiRequest<GetSecKillProductListRequestBody> apiRequest) {
        ApiResponse<GetSeckillProductListResponseBody> apiResponse = new ApiResponse<GetSeckillProductListResponseBody>();
        try {
            logger.info("---------------SeckillController getSeckillProductList Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            GetSeckillProductListResponseBody body = new GetSeckillProductListResponseBody();
            ShopSecondkillActivityTime shopSecondkillActivityTime;
            // ID为空表明获取当前时间的限制抢购商品
            if (apiRequest.getBody().getId() == null) {
                //根据当前时间查找当前限时活动时间段
                shopSecondkillActivityTime = this.shopSecondkillActivityTimeService.getCurrentBeginTime();
                if(shopSecondkillActivityTime == null){
                    apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
                    apiResponse.setBody(body);
                    return apiResponse;
                }
                apiRequest.getBody().setId(shopSecondkillActivityTime.getId());
            }else{
                shopSecondkillActivityTime = shopSecondkillActivityTimeService.getById(apiRequest.getBody().getId());
            }
            //获取倒计时
            if(SecondkillActivityTimeStatusEnums.IN_PROGRESS.getCode().equals(shopSecondkillActivityTime.getStatus())){
                body.setTime(getTime(shopSecondkillActivityTime.getEndTime()));
            }else if(SecondkillActivityTimeStatusEnums.NOT_START.getCode().equals(shopSecondkillActivityTime.getStatus())){
                body.setTime(getTime(shopSecondkillActivityTime.getBeginTime()));
            }
            body.setCurrentTimeId(apiRequest.getBody().getId());
            body.setStatus(Integer.parseInt(shopSecondkillActivityTime.getStatus()));
            // 根据秒杀活动时间段id获取秒杀活动商品列表
            PageHelper.startPage(apiRequest.getBody().getCurrentPage(), apiRequest.getBody().getPageSize());
            List<Map<String, Object>> secKillProductList = this.shopSeckillActivityTimeProductService.getSeckillActivityTimeProductList(apiRequest.getBody().getId(),null);
            List<SecKillProductModel> list = JSON.parseArray(JSON.toJSONString(secKillProductList), SecKillProductModel.class);
            body.setList(list);

            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(body);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new GetSeckillProductListResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new GetSeckillProductListResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------SeckillController getSeckillProductList End---------------");
        }
        return apiResponse;
    }

    public Long getTime(Date acTime) throws Exception {
        //获取倒计时
        Date now = new Date();
        String date = DateFormatUtils.format(now,"yyyyMMdd") + DateFormatUtils.format(acTime,"HHmmss");
        Date nowAcTime = DateUtils.parseDate(date,"yyyyMMddHHmmss");
        Long time = nowAcTime.getTime() - now.getTime();
        return time;
    }


    /**
     * 获取限时活动时间段列表
     */
    @ApiOperation(value = "获取限时活动时间段列表", notes = "获取限时活动时间段列表", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/getSeckillTimeList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<GetSeckillTimeListResponseBody> getSeckillTimeList(@RequestBody ApiRequest<GetSeckillTimeListRequestBody> apiRequest) {
        ApiResponse<GetSeckillTimeListResponseBody> apiResponse = new ApiResponse<GetSeckillTimeListResponseBody>();
        try {
            logger.info("---------------SeckillController getSeckillTimeList Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            GetSeckillTimeListResponseBody body = new GetSeckillTimeListResponseBody();
            // 根据当前正在进行的秒杀活动活动
            ShopSecondkillActivityTime shopSecondkillActivityTime = this.shopSecondkillActivityTimeService.getCurrentBeginTime();
            if(shopSecondkillActivityTime == null){
                apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
                apiResponse.setBody(body);
                return apiResponse;
            }
            List<SeckillTimeModel> list = shopSecondkillActivityTimeService.getTimeByAcId(shopSecondkillActivityTime.getActivityId());
            //List<SecKillProductModel> list = JSON.parseArray(JSON.toJSONString(secKillProductList), SecKillProductModel.class);
            body.setList(list);
            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(body);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new GetSeckillTimeListResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new GetSeckillTimeListResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------SeckillController getSeckillTimeList End---------------");
        }
        return apiResponse;
    }

    /**
     * 获取商品详情
     */
    @ApiOperation(value = "获取秒杀活动商品详情", notes = "通过此接口可获取商品详情", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/getProductDetail", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<GetProductDetailResponseBody> getProductDetail(@RequestBody ApiRequest<GetProductDetailRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<GetProductDetailResponseBody> apiResponse = new ApiResponse<GetProductDetailResponseBody>();
        try {
            logger.info("---------------ProductController getProductDetail Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            GetProductDetailResponseBody responseBody = new GetProductDetailResponseBody();
            // 1. 检查参数合法性
            this.checkParams(apiRequest);

            //2. 获取商品详情基本信息
            ProductDetailModel productDetailModel = shopSeckillActivityTimeProductService.getProductDetailById(apiRequest.getBody().getId());
            BeanUtils.copyNotNullProperties(productDetailModel,responseBody);
            boolean isMoblie = CommonUtils.JudgeIsMoblie();
            if(isMoblie){
                responseBody.setDetailHtml(productDetailModel.getDetailMobileHtml());
            }else{
                responseBody.setDetailHtml(productDetailModel.getDetailHtml());
            }
            responseBody.setTime(getTime(productDetailModel.getEndTime()));
            //3.判断商品是多规格还是无规格
            if(SpecTypeEnum.NOTNULL.getCode().equals(productDetailModel.getSpecType())){
                responseBody.setGetProductDetailSkuModelList(shopSeckillActivityTimeSkuService.getProductDetailSkuModel(apiRequest.getBody().getId()));
            }
            //添加默认价格的预计税费
            if (ProductType.SINGPRODUCT.getCode().equals(productDetailModel.getProductType())) {
                ShopSuperWarehouse shopSuperWarehouse = shopProductService.getShopSuperWarehouse(productDetailModel.getId(), productDetailModel.getWarehouseType());
                if (shopSuperWarehouse != null && shopSuperWarehouse.getPrice() != null) {
                    productDetailModel.setRateTemplateId(shopSuperWarehouse.getRateTemplateId());
                }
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
