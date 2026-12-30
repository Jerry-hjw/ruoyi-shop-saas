package com.ruoyi.shop.api.controller;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.github.xiaoymin.knife4j.annotations.ApiSort;
import com.ruoyi.common.core.cache.SystemCacheManager;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.core.domain.model.ShopMemberModel;
import com.ruoyi.erp.service.IErpInventoryService;
import com.ruoyi.model.api.v1.Head;
import com.ruoyi.model.api.v1.request.ApiRequest;
import com.ruoyi.model.api.v1.response.ApiResponse;
import com.ruoyi.model.enums.LanguageEnum;
import com.ruoyi.model.exception.ApiException;
import com.ruoyi.shop.api.utils.PhoneUtils;
import com.ruoyi.shop.common.enums.ProductType;
import com.ruoyi.shop.common.enums.SubmitTypeEnum;
import com.ruoyi.shop.common.enums.TransFeeType;
import com.ruoyi.shop.domain.ShopCartItem;
import com.ruoyi.shop.domain.ShopMemberReceiveAddress;
import com.ruoyi.shop.domain.ShopProduct;
import com.ruoyi.shop.model.api.request.body.address.*;
import com.ruoyi.shop.model.api.response.body.address.*;
import com.ruoyi.shop.model.order.MemberAddressModel;
import com.ruoyi.shop.model.order.PlaceOrderModel;
import com.ruoyi.shop.model.order.ProductModel;
import com.ruoyi.shop.service.IShopCartItemService;
import com.ruoyi.shop.service.IShopMemberReceiveAddressService;
import com.ruoyi.shop.service.IShopProductService;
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
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * 收货地址控制器
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Api("收货地址接口")
@ApiSort(4)
@RestController
@RequestMapping("/member")
public class ReceiveAddressController extends BaseController{
    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private final IShopMemberReceiveAddressService iShopMemberReceiveAddressService;

    private final SystemCacheManager systemCacheManager;

    private final IShopProductService shopProductService;

    private final IShopCartItemService shopCartItemService;

    private final IErpInventoryService erpInventoryService;

    /**
     * 添加收货信息
     */
    @ApiOperation(value = "添加收货地址", notes = "传输收货地址相关的信息进行添加", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/addReceiveAddress", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public synchronized ApiResponse<AddReceiveAddressResponseBody> addReceiveAddress(@RequestBody ApiRequest<AddReceiveAddressRequestBody> apiRequest, HttpServletRequest request){
        ApiResponse<AddReceiveAddressResponseBody> apiResponse = new ApiResponse<AddReceiveAddressResponseBody>();
        try{
            logger.info("---------------ReceiveAddressController addReceiveAddress Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));
            AddReceiveAddressResponseBody responseBody = new AddReceiveAddressResponseBody();{}
            // 1. 检查参数合法性
            this.checkParams(apiRequest);

            // 2. 根據 type language 獲取內容
            String language = LanguageEnum.CHINESE.getCode();
            LoginUser loginUser = this.tokenService.getLoginUser(request);
            if (loginUser != null && loginUser.getShopMemberModel() != null) {
            } else {
                apiResponse.setHead(Head.buildTokenFailResponseHead(apiRequest.getHead().getRequestId()));
                apiResponse.setBody(responseBody);
                return apiResponse;
            }
            ShopMemberModel shopMemberModel = loginUser.getShopMemberModel();

            //3.保存收货地址
            AddReceiveAddressRequestBody requestBody=apiRequest.getBody();
            ShopMemberReceiveAddress shopMemberReceiveAddress=getKYCInfo(requestBody);
            shopMemberReceiveAddress.setMemberId(shopMemberModel.getId());
            iShopMemberReceiveAddressService.addReceiveAddress(shopMemberReceiveAddress);

            //8.设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);

        }catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new AddReceiveAddressResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new AddReceiveAddressResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------ReceiveAddressController addReceiveAddress End---------------");
        }
        return apiResponse;
    }

    /**
     * 修改收货信息
     */
    @ApiOperation(value = "修改收货地址", notes = "传输收货地址相关的信息进行修改", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/modifyReceiveAddress", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<ModifyReceiveAddressResponseBody> modifyReceiveAddress(@RequestBody ApiRequest<ModifyReceiveAddressRequestBody> apiRequest, HttpServletRequest request){
        ApiResponse<ModifyReceiveAddressResponseBody> apiResponse = new ApiResponse<ModifyReceiveAddressResponseBody>();
        try{
            logger.info("---------------ReceiveAddressController modifyReceiveAddress Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));
            ModifyReceiveAddressResponseBody responseBody = new ModifyReceiveAddressResponseBody();{}
            // 1. 检查参数合法性
            this.checkParams(apiRequest);

            // 2. 根據 type language 獲取內容
            String language = LanguageEnum.CHINESE.getCode();
            LoginUser loginUser = this.tokenService.getLoginUser(request);
            if (loginUser != null && loginUser.getShopMemberModel() != null) {
            } else {
                apiResponse.setHead(Head.buildTokenFailResponseHead(apiRequest.getHead().getRequestId()));
                apiResponse.setBody(responseBody);
                return apiResponse;
            }
            ShopMemberModel shopMemberModel = loginUser.getShopMemberModel();

            //3.修改收货信息
            ModifyReceiveAddressRequestBody getMemberReceiveAddressRequestBody=apiRequest.getBody();
            ShopMemberReceiveAddress shopMemberReceiveAddress=getKYCInfo(getMemberReceiveAddressRequestBody);
            shopMemberReceiveAddress.setMemberId(shopMemberModel.getId());
            iShopMemberReceiveAddressService.modifyReceiveAddress(shopMemberReceiveAddress);
            //6.设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);

        }catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new ModifyReceiveAddressResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new ModifyReceiveAddressResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------ReceiveAddressController modifyReceiveAddress End---------------");
        }
        return apiResponse;
    }

    /**
     * 将指定地址设置成默认
     */
    @ApiOperation(value = "将指定地址设置成默认", notes = "将指定地址设置成默认", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/modifyReceiveAddressDefaultSetting", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<ModifyReceiveAddressDefaultSettingResponseBody> modifyReceiveAddressDefaultSetting(@RequestBody ApiRequest<ModifyReceiveAddressDefaultSettingRequestBody> apiRequest, HttpServletRequest request){
        ApiResponse<ModifyReceiveAddressDefaultSettingResponseBody> apiResponse = new ApiResponse<ModifyReceiveAddressDefaultSettingResponseBody>();
        try{
            logger.info("---------------ReceiveAddressController modifyReceiveAddressDefaultSetting Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));
            ModifyReceiveAddressDefaultSettingResponseBody responseBody = new ModifyReceiveAddressDefaultSettingResponseBody();
            // 1. 检查参数合法性
            this.checkParams(apiRequest);

            // 2. 根據 type language 獲取內容
            String language = LanguageEnum.CHINESE.getCode();
            LoginUser loginUser = this.tokenService.getLoginUser(request);
            if (loginUser != null && loginUser.getShopMemberModel() != null) {
            } else {
                apiResponse.setHead(Head.buildTokenFailResponseHead(apiRequest.getHead().getRequestId()));
                apiResponse.setBody(responseBody);
                return apiResponse;
            }
            ShopMemberModel shopMemberModel = loginUser.getShopMemberModel();

            //3.修改收货信息
            boolean re = iShopMemberReceiveAddressService.modifyReceiveAddressDefaultSetting(apiRequest.getBody().getId(),shopMemberModel.getId(),apiRequest.getBody().getDefaultStatus());
            if(!re){
                apiResponse.setHead(Head.buildTokenFailResponseHead(apiRequest.getHead().getRequestId()));
                apiResponse.setBody(responseBody);
                return apiResponse;
            }
            //6.设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);

        }catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new ModifyReceiveAddressDefaultSettingResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new ModifyReceiveAddressDefaultSettingResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------ReceiveAddressController modifyReceiveAddressDefaultSetting End---------------");
        }
        return apiResponse;
    }

    /**
     * 通过ID获取收货地址信息
     */
    @ApiOperation(value = "通过ID获取收货地址信息", notes = "通过ID获取收货地址信息", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/getReceiveAddress", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<GetReceiveAddressResponseBody> getReceiveAddress(@RequestBody ApiRequest<GetReceiveAddressRequestBody> apiRequest, HttpServletRequest request){
        ApiResponse<GetReceiveAddressResponseBody> apiResponse = new ApiResponse<GetReceiveAddressResponseBody>();
        try{
            logger.info("---------------ReceiveAddressController getReceiveAddress Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));
            GetReceiveAddressResponseBody responseBody = new GetReceiveAddressResponseBody();
            // 1. 检查参数合法性
            this.checkParams(apiRequest);

            // 2. 根據 type language 獲取內容
            String language = LanguageEnum.CHINESE.getCode();
            LoginUser loginUser = this.tokenService.getLoginUser(request);
            if (loginUser != null && loginUser.getShopMemberModel() != null) {
            } else {
                apiResponse.setHead(Head.buildTokenFailResponseHead(apiRequest.getHead().getRequestId()));
                apiResponse.setBody(responseBody);
                return apiResponse;
            }
            ShopMemberModel shopMemberModel = loginUser.getShopMemberModel();

            //3.修改收货信息
            ShopMemberReceiveAddress shopMemberReceiveAddress = iShopMemberReceiveAddressService.getById(apiRequest.getBody().getId());
            BeanUtils.copyProperties(shopMemberReceiveAddress,responseBody);
            //4.将地址set进缓存
            PlaceOrderModel placeOrderModel = systemCacheManager.getCacheObject(String.valueOf(shopMemberModel.getId()));
            placeOrderModel.setMemberAddressModel(addressToModel(shopMemberReceiveAddress));
            updatePlaceOrderModel(placeOrderModel,shopMemberReceiveAddress);
            systemCacheManager.setCacheObject(String.valueOf(shopMemberModel.getId()),placeOrderModel);
            responseBody.setPlaceOrderModel(placeOrderModel);
            //5.设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);

        }catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new GetReceiveAddressResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new GetReceiveAddressResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------ReceiveAddressController getReceiveAddress End---------------");
        }
        return apiResponse;
    }

    /**
     * 通过ID获取收货地址信息
     */
    @ApiOperation(value = "通过ID获取收货地址信息", notes = "通过ID获取收货地址信息", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/getReceiveAddressEdit", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<GetReceiveAddressEditResponseBody> getReceiveAddressEdit(@RequestBody ApiRequest<GetReceiveAddressRequestBody> apiRequest, HttpServletRequest request){
        ApiResponse<GetReceiveAddressEditResponseBody> apiResponse = new ApiResponse<GetReceiveAddressEditResponseBody>();
        try{
            logger.info("---------------ReceiveAddressController getReceiveAddressEdit Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));
            GetReceiveAddressEditResponseBody responseBody = new GetReceiveAddressEditResponseBody();
            // 1. 检查参数合法性
            this.checkParams(apiRequest);

            // 2. 根據 type language 獲取內容
            String language = LanguageEnum.CHINESE.getCode();
            LoginUser loginUser = this.tokenService.getLoginUser(request);
            if (loginUser != null && loginUser.getShopMemberModel() != null) {
            } else {
                apiResponse.setHead(Head.buildTokenFailResponseHead(apiRequest.getHead().getRequestId()));
                apiResponse.setBody(responseBody);
                return apiResponse;
            }
            ShopMemberModel shopMemberModel = loginUser.getShopMemberModel();

            //3.修改收货信息
            ShopMemberReceiveAddress shopMemberReceiveAddress = iShopMemberReceiveAddressService.getById(apiRequest.getBody().getId());
            BeanUtils.copyProperties(shopMemberReceiveAddress,responseBody);
            //4.设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);

        }catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new GetReceiveAddressEditResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new GetReceiveAddressEditResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------ReceiveAddressController getReceiveAddressEdit End---------------");
        }
        return apiResponse;
    }

    public MemberAddressModel addressToModel(ShopMemberReceiveAddress shopMemberReceiveAddress){
        MemberAddressModel model = new MemberAddressModel();
        model.setName(shopMemberReceiveAddress.getName());
        model.setMemberReceiveAddressId(shopMemberReceiveAddress.getId());
        model.setPhoneNumber(shopMemberReceiveAddress.getPhoneNumber());
        model.setRegion(shopMemberReceiveAddress.getRegion());
        model.setDefaultStatus(shopMemberReceiveAddress.getDefaultStatus());
        model.setDetailAddress(shopMemberReceiveAddress.getProvince() + shopMemberReceiveAddress.getCity() + shopMemberReceiveAddress.getRegion() + shopMemberReceiveAddress.getDetailAddress());
        return model;
    }

    //设置运费
    public void updatePlaceOrderModel(PlaceOrderModel placeOrderModel,ShopMemberReceiveAddress shopMemberReceiveAddress){

        List<ProductModel> productModelList = placeOrderModel.getProductModelList();
        ShopCartItem shopCartItem;
        ShopProduct shopProduct;
        BigDecimal shipPrice = BigDecimal.ZERO;
        placeOrderModel.setPayPrice(placeOrderModel.getPayPrice().subtract(placeOrderModel.getShipPrice()));
        for(ProductModel productModel : productModelList){
            if(SubmitTypeEnum.BUY_NOW.getCode().equals(placeOrderModel.getSubmitType())){
                shopCartItem = placeOrderModel.getShopCartItem();
            }else{
                shopCartItem = shopCartItemService.getById(productModel.getCartItemId());
            }
            shopProduct = shopProductService.getById(productModel.getProductId());
            productModel.setStock(shopCartItemService.getInventoryByArea(shopMemberReceiveAddress.getProvince(),shopCartItem));
            if(TransFeeType.FREE.getCode().equals(placeOrderModel.getTransFee())){
                continue;
            }
            if(ProductType.COMBINPRODUCT.getCode().equals(shopProduct.getProductType())){
                shipPrice = compareShipPrice(shopProduct.getTransportTemplateId(),placeOrderModel.getMemberAddressModel().getRegion(),shopCartItem.getPrice().multiply(new BigDecimal(shopCartItem.getQuantity())),shipPrice,placeOrderModel.getMemberAddressModel().getMemberReceiveAddressId());
            }else{
                shipPrice = compareShipPrice(shopProductService.getShopSuperWarehouse(shopProduct.getId(),shopCartItem.getWarehouseType()).getTransportTemplateId(),placeOrderModel.getMemberAddressModel().getRegion(),shopCartItem.getPrice().multiply(new BigDecimal(shopCartItem.getQuantity())),shipPrice,placeOrderModel.getMemberAddressModel().getMemberReceiveAddressId());
            }
        }
        if(TransFeeType.FREE.getCode().equals(placeOrderModel.getTransFee())){
            shipPrice = BigDecimal.ZERO;
        }
        placeOrderModel.setShipPrice(shipPrice);
        placeOrderModel.setPayPrice(placeOrderModel.getPayPrice().add(shipPrice));
    }

    /**
     * 删除收货信息
     */
    @ApiOperation(value = "删除收货地址", notes = "传输id进行删除", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/deleteReceiveAddress", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<DeleteReceiveAddressResponseBody> deleteReceiveAddress(@RequestBody ApiRequest<DeleteReceiveAddressRequestBody> apiRequest, HttpServletRequest request){
        ApiResponse<DeleteReceiveAddressResponseBody> apiResponse = new ApiResponse<DeleteReceiveAddressResponseBody>();
        try{
            logger.info("---------------ReceiveAddressController deleteReceiveAddress Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));
            DeleteReceiveAddressResponseBody responseBody = new DeleteReceiveAddressResponseBody();{}
            // 1. 检查参数合法性
            this.checkParams(apiRequest);

            // 2. 根據 type language 獲取內容
            String language = LanguageEnum.CHINESE.getCode();
            LoginUser loginUser = this.tokenService.getLoginUser(request);
            if (loginUser != null && loginUser.getShopMemberModel() != null) {
            } else {
                apiResponse.setHead(Head.buildTokenFailResponseHead(apiRequest.getHead().getRequestId()));
                apiResponse.setBody(responseBody);
                return apiResponse;
            }
            ShopMemberModel shopMemberModel = loginUser.getShopMemberModel();

            //1.删除收货信息
            iShopMemberReceiveAddressService.deleteReceiveAddress(apiRequest.getBody().getId());

            //6.设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);

        }catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new DeleteReceiveAddressResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new DeleteReceiveAddressResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------ReceiveAddressController deleteReceiveAddress End---------------");
        }
        return apiResponse;
    }


    /**
     * 删除收货信息
     */
    @ApiOperation(value = "获取收货地址列表", notes = "获取收货地址列表", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/getReceiveAddressList", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<GetReceiveAddressListResponseBody> getReceiveAddressList(@RequestBody ApiRequest<GetReceiveAddressListRequestBody> apiRequest, HttpServletRequest request){
        ApiResponse<GetReceiveAddressListResponseBody> apiResponse = new ApiResponse<GetReceiveAddressListResponseBody>();
        try{
            logger.info("---------------ReceiveAddressController getReceiveAddressList Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));
            GetReceiveAddressListResponseBody responseBody = new GetReceiveAddressListResponseBody();{}
            // 1. 检查参数合法性
            this.checkParams(apiRequest);

            // 2. 根據 type language 獲取內容
            String language = LanguageEnum.CHINESE.getCode();
            LoginUser loginUser = this.tokenService.getLoginUser(request);
            if (loginUser != null && loginUser.getShopMemberModel() != null) {
            } else {
                apiResponse.setHead(Head.buildTokenFailResponseHead(apiRequest.getHead().getRequestId()));
                apiResponse.setBody(responseBody);
                return apiResponse;
            }
            ShopMemberModel shopMemberModel = loginUser.getShopMemberModel();
            //1.查询收货信息
            List<ShopMemberReceiveAddress> list=iShopMemberReceiveAddressService.list(new LambdaQueryWrapper<ShopMemberReceiveAddress>().eq(ShopMemberReceiveAddress::getMemberId,shopMemberModel.getId()));
            List<MemberReceiveAddressModel> memberReceiveAddressModelList=getReceiveAddressInfo(list);
            responseBody.setMemberReceiveAddressModelList(memberReceiveAddressModelList);

            //6.设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);

        }catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new GetReceiveAddressListResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new GetReceiveAddressListResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------ReceiveAddressController getReceiveAddressList End---------------");
        }
        return apiResponse;
    }

    public String checkPhoneNumber(String phoneNumber){
        String checkPhoneNumberInfo="yes";
        if (StringUtils.isBlank(phoneNumber)){
            checkPhoneNumberInfo="请填写手机号码";
            return checkPhoneNumberInfo;
        }
        if (!PhoneUtils.isPhoneLegal(phoneNumber)){
            checkPhoneNumberInfo="请正确填写手机号";
        }
        return checkPhoneNumberInfo;
    }

    /**
     * 验证收货人姓名
     * @param name
     * @return
     */
    private String checkName(String name){
        String checkName="yes";
        if(null == name || name.trim().isEmpty()){
            checkName="真实姓名不能为空";
            return checkName;
        }
        if (name.length()>100){
            checkName="姓名最大长度为100";
            return checkName;
        }
        return checkName;
    }

    /**
     * 验证邮政编码
     * @param postCode
     * @return
     */
    private String checkPostCode(String postCode){
        String checkName="yes";
        if(null == postCode || postCode.trim().isEmpty()){
            checkName="邮政编码不能为空";
            return checkName;
        }
        if (postCode.length()>100){
            checkName="邮政编码最大长度为100";
            return checkName;
        }
        return checkName;
    }

    /**
     * 详细地址验证
     * @param detailAddress
     * @return
     */
    private String checkDetailAddress(String detailAddress){
        String checkName="yes";
        if(null == detailAddress || detailAddress.trim().isEmpty()){
            checkName="详细地址不能为空";
            return checkName;
        }
        if (detailAddress.length()>128){
            checkName="详细地址最大长度为128";
            return checkName;
        }
        return checkName;
    }

    /**
     * model copy 实体
     * @param
     * @return
     */
    public ShopMemberReceiveAddress getKYCInfo(Object obj){
        ShopMemberReceiveAddress shopMemberReceiveAddress=new ShopMemberReceiveAddress();
        BeanUtils.copyProperties(obj,shopMemberReceiveAddress);
        return shopMemberReceiveAddress;
    }

    /**
     * 转换集合
     * @param
     * @return
     */
    public List<MemberReceiveAddressModel> getReceiveAddressInfo(List<ShopMemberReceiveAddress> shopMemberReceiveAddressesList){
        List<MemberReceiveAddressModel> memberReceiveAddressModelList=new ArrayList<>();
        for (ShopMemberReceiveAddress shopMemberReceiveAddress:shopMemberReceiveAddressesList){
            MemberReceiveAddressModel memberReceiveAddressModel=new MemberReceiveAddressModel();
            BeanUtils.copyProperties(shopMemberReceiveAddress,memberReceiveAddressModel);
            memberReceiveAddressModelList.add(memberReceiveAddressModel);
        }
        return memberReceiveAddressModelList;
    }

}
