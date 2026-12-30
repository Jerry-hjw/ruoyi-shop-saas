package com.ruoyi.shop.api.controller;

import com.alibaba.fastjson.JSON;
import com.ruoyi.common.config.RuoYiConfig;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.file.FileUploadUtils;
import com.ruoyi.model.api.v1.AuthForeignHead;
import com.ruoyi.model.api.v1.Head;
import com.ruoyi.model.api.v1.request.ApiAuthForeignRequest;
import com.ruoyi.model.api.v1.request.ApiRequest;
import com.ruoyi.model.api.v1.request.body.foreign.ForeignModifyMemberRequestBody;
import com.ruoyi.model.api.v1.response.ApiResponse;
import com.ruoyi.model.api.v1.response.body.foreign.ForeignResponseBody;
import com.ruoyi.model.exception.ApiException;
import com.ruoyi.shop.api.tools.ShopDistributorApiTools;
import com.ruoyi.shop.domain.ShopDistributor;
import com.ruoyi.shop.domain.ShopMember;
import com.ruoyi.shop.model.api.request.body.GetDistributorRequestBody;
import com.ruoyi.shop.model.api.request.body.SaveDistributorRequestBody;
import com.ruoyi.shop.model.api.response.body.GetDistributorResponseBody;
import com.ruoyi.shop.model.api.response.body.SaveDistributorResponseBody;
import com.ruoyi.shop.model.api.response.body.SavePicResponseBody;
import com.ruoyi.shop.service.IShopDistributorService;
import com.ruoyi.shop.service.IShopMemberService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;

@Api("分销商接口")
@RestController
@RequestMapping("/distributor")
public class DistributorController extends BaseController {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    private IShopDistributorService iShopDistributorService;

    @Autowired
    private IShopMemberService shopMemberService;

    @Autowired
    private ShopDistributorApiTools shopDistributorApiTools;


    @ApiOperation(value = "上传图片", notes = "返回：图片路径")
    @RequestMapping(value = "/savePic",method = RequestMethod.POST)
    public ApiResponse<SavePicResponseBody> savePic(@RequestParam("file") MultipartFile imgFile, String requestId, String version){
        ApiResponse<SavePicResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------DistributorController savePic Begin---------------");

            SavePicResponseBody body = new SavePicResponseBody();
            //保存图片
            if(StringUtils.isNotNull(imgFile)){
                String picUrl = FileUploadUtils.upload(RuoYiConfig.getProfile(), imgFile).replace("//","/");
                body.setPicUrl(picUrl);
                body.setSuccess(true);
                apiResponse.setBody(body);
            }
            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(requestId));
            apiResponse.setBody(body);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(requestId, e.getCode(), e.getMessage()));
            apiResponse.setBody(new SavePicResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(requestId));
            apiResponse.setBody(new SavePicResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------DistributorController savePic End---------------");
        }
        return apiResponse;
    }

    @RequestMapping(value = "/saveDistributor",method = RequestMethod.POST)
    public synchronized ApiResponse<SaveDistributorResponseBody> saveDistributor(@RequestBody ApiRequest<SaveDistributorRequestBody> apiRequest, HttpServletRequest request){
        ApiResponse<SaveDistributorResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------DistributorController saveDistributor Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            SaveDistributorResponseBody responseBody = new SaveDistributorResponseBody();

            // 1. 检查参数合法性
            this.checkParams(apiRequest);

            LoginUser loginUser = this.tokenService.getLoginUser(request);
            if (loginUser == null){
                apiResponse.setHead(Head.buildTokenFailResponseHead(apiRequest.getHead().getRequestId()));
                apiResponse.setBody(responseBody);
                return apiResponse;
            }

            ShopMember member = this.shopMemberService.getById(loginUser.getShopMemberModel().getId());
            if (member.getDistributorId() != null){
                ShopDistributor shopDistributor = iShopDistributorService.getById(member.getDistributorId());
                if (shopDistributor.getAuditStatus() == 0){
                    responseBody.setSuccess(true);
                    apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
                    apiResponse.setBody(responseBody);
                    return apiResponse;
                }
            }

            //处理数据
            shopDistributorApiTools.handleSaveDistributor(responseBody, apiRequest.getBody(), member);

            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new SaveDistributorResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new SaveDistributorResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------DistributorController saveDistributor End---------------");
        }
        return apiResponse;
    }

    @RequestMapping(value = "/getDistributor",method = RequestMethod.POST)
    public ApiResponse<GetDistributorResponseBody> getDistributor(@RequestBody ApiRequest<GetDistributorRequestBody> apiRequest, HttpServletRequest request){
        ApiResponse<GetDistributorResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------DistributorController getDistributor Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            GetDistributorResponseBody responseBody = new GetDistributorResponseBody();

            // 1. 检查参数合法性
//            this.checkParams(apiRequest);

            LoginUser loginUser = this.tokenService.getLoginUser(request);
            if (loginUser == null){
                apiResponse.setHead(Head.buildTokenFailResponseHead(apiRequest.getHead().getRequestId()));
                apiResponse.setBody(responseBody);
                return apiResponse;
            }
            //保存
            ShopMember member = this.shopMemberService.getById(loginUser.getShopMemberModel().getId());
            if (StringUtils.isNull(member.getDistributorId())){
                apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
                apiResponse.setBody(responseBody);
                return apiResponse;
            }
            ShopDistributor shopDistributor = iShopDistributorService.getById(member.getDistributorId());
            responseBody.setId(shopDistributor.getId());
            responseBody.setAuditStatus(shopDistributor.getAuditStatus());
            responseBody.setCertificatesNo(shopDistributor.getCertificatesNo());
            responseBody.setCertificatesPic(shopDistributor.getCertificatesPic());
            responseBody.setCertificatesType(shopDistributor.getCertificatesType());
            responseBody.setCompanyType(shopDistributor.getCompanyType());
            responseBody.setContactsPerson(shopDistributor.getContactsPerson());
            responseBody.setContactsPhone(shopDistributor.getContactsPhone());
            responseBody.setDistributorType(shopDistributor.getDistributorType());
            responseBody.setEmail(shopDistributor.getEmail());
            responseBody.setIdentityPicNegative(shopDistributor.getIdentityPicNegative());
            responseBody.setIdentityPicPositive(shopDistributor.getIdentityPicPositive());
            responseBody.setName(shopDistributor.getName());
            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new GetDistributorResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new GetDistributorResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------DistributorController getDistributor End---------------");
        }
        return apiResponse;
    }
}
