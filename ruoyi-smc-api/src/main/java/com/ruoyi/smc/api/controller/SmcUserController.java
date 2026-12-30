package com.ruoyi.smc.api.controller;

import com.alibaba.fastjson.JSON;
import com.github.xiaoymin.knife4j.annotations.ApiSort;
import com.ruoyi.common.constant.SystemConfigConstant;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.model.api.v1.Head;
import com.ruoyi.model.api.v1.request.ApiRequest;
import com.ruoyi.model.api.v1.response.ApiResponse;
import com.ruoyi.model.api.v1.response.body.ResponseBody;
import com.ruoyi.model.exception.ApiException;
import com.ruoyi.shop.common.enums.UpdateTypeEnum;
import com.ruoyi.shop.model.api.response.body.ModifyIconResponseBody;
import com.ruoyi.smc.api.tools.SmcCommissionApiTools;
import com.ruoyi.smc.api.tools.SmcUserApiTools;
import com.ruoyi.smc.api.utils.Util;
import com.ruoyi.smc.model.SmcCommissionModel;
import com.ruoyi.smc.model.SmcRealUserModel;
import com.ruoyi.smc.model.SmcSuperiorModel;
import com.ruoyi.smc.model.request.*;
import com.ruoyi.smc.model.response.*;
import com.ruoyi.system.service.ISysConfigService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;


@Api("SMC会员相关接口")
@ApiSort(1)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/user")
public class SmcUserController extends SmcBaseController {

    @Autowired
    private SmcUserApiTools userTools;
    @Autowired
    private ISysConfigService sysConfigService;
    @Autowired
    private SmcCommissionApiTools commissionApiTools;

    @ApiOperation(value = "用户密码登录", notes = "通過此接口可以让用户使用密码登录", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/login", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<LoginResponseBody> login(@RequestBody ApiRequest<LoginRequestBody> apiRequest) {
        ApiResponse<LoginResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------SmcUserController login Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            LoginResponseBody responseBody = new LoginResponseBody();
            userTools.handleLogin(responseBody,apiRequest.getBody());

            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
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
            logger.info("---------------SmcUserController login End---------------");
        }
        return apiResponse;
    }

    /**
     * 获取验证码
     */
    @ApiOperation(value = "获取验证码", notes = "通過此接口可以在注册时，登录时，忘记密码,POS机会员验证等操作中获取验证码", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/sendVerificationCode", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<SendLoginVerificationCodeResponseBody> sendLoginVerificationCode(@RequestBody ApiRequest<SendLoginVerificationCodeRequestBody> apiRequest) {
        ApiResponse<SendLoginVerificationCodeResponseBody> apiResponse = new ApiResponse<SendLoginVerificationCodeResponseBody>();
        try {
            logger.info("---------------SmcUserController sendVerificationCode Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            SendLoginVerificationCodeResponseBody responseBody = new SendLoginVerificationCodeResponseBody();

            userTools.handleSendLoginVerificationCode(responseBody,apiRequest.getBody());

            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new SendLoginVerificationCodeResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new SendLoginVerificationCodeResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------SmcUserController sendVerificationCode End---------------");
        }
        return apiResponse;
    }

    /**
     * 忘记密码
     */
    @ApiOperation(value = "忘记密码", notes = "通過此接口可以手机验证来修改密码", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/forgetPassword", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<ForgetPasswordResponseBody> forgetPassword(@RequestBody ApiRequest<ForgetPasswordRequestBody> apiRequest) {
        ApiResponse<ForgetPasswordResponseBody> apiResponse = new ApiResponse<ForgetPasswordResponseBody>();
        try {
            logger.info("---------------SmcUserController forgetPassword Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            ForgetPasswordResponseBody responseBody = new ForgetPasswordResponseBody();

            userTools.handleForgetPassword(responseBody,apiRequest.getBody());
            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new ForgetPasswordResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new ForgetPasswordResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------SmcUserController forgetPassword End---------------");
        }
        return apiResponse;
    }

    /**
     * 修改密码
     */
    @ApiOperation(value = "修改密码", notes = "通過此接口来修改密码", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/changePassword", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<ForgetPasswordResponseBody> changePassword(@RequestBody ApiRequest<ChangePasswordRequestBody> apiRequest,  HttpServletRequest request) {
        ApiResponse<ForgetPasswordResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------SmcUserController changePassword Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));
            // 1. 检查参数合法性
            this.checkParams(apiRequest);
            // 2. 检查token
            userTools.getLoginUser(request);
            // 3. 检查身份
            ChangePasswordRequestBody requestBody = apiRequest.getBody();
            SmcRealUserModel realUser = userTools.checkIdentityInfo( true);
            ForgetPasswordResponseBody responseBody = new ForgetPasswordResponseBody();

            userTools.changPassword(requestBody.getOldPassword(), requestBody.getNewPassword(), realUser.getId());
            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new ForgetPasswordResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new ForgetPasswordResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------SmcUserController changePassword End---------------");
        }
        return apiResponse;
    }

    /**
     * 短信验证码登录
     */
    @ApiOperation(value = "短信验证码登录", notes = "通過此接口可以让用户使用短信验证码登录", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/smsLogin", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<LoginResponseBody> smsLogin(@RequestBody ApiRequest<SmsLoginRequestBody> apiRequest) {
        ApiResponse<LoginResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------SmcUserController smsLogin Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            LoginResponseBody responseBody = new LoginResponseBody();
            SmsLoginRequestBody requestBody = apiRequest.getBody();
            userTools.handleSmsLogin(responseBody, requestBody);

            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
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
            logger.info("---------------SmcUserController smsLogin End---------------");
        }
        return apiResponse;
    }

    @ApiOperation(value = "获取用户信息", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/profile", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<ProfileResponseBody> profile(@RequestBody ApiRequest<ProfileRequestBody> apiRequest,  HttpServletRequest request) {
        ApiResponse<ProfileResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------SmcUserController profile Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));
            // 1. 检查参数合法性
            this.checkParams(apiRequest);
            // 2. 检查token
            LoginUser loginUser = userTools.getLoginUser(request);
            // 3. 检查身份
            ProfileRequestBody requestBody = apiRequest.getBody();
            SmcRealUserModel realUser = userTools.checkIdentityInfo( true);
            ProfileResponseBody responseBody = new ProfileResponseBody();

            responseBody.setMemberId(realUser.getId());
            responseBody.setPhoto(realUser.getIcon());
            responseBody.setUserName(realUser.getUserName());
            responseBody.setDistributorId(realUser.getDistributorId());
            responseBody.setFranchiseeId(realUser.getFranchiseeId());
            responseBody.setPromoterId(realUser.getPromoterId());
            responseBody.setFranchiseeLevel(realUser.getFranchiseeType());
            responseBody.setFranchiseeName(realUser.getFranchiseeName());
            responseBody.setDistributorName(realUser.getDistributorName());
            responseBody.setGender(realUser.getGender());
            responseBody.setBirthday(realUser.getBirthday());

            SmcCommissionModel commission = commissionApiTools.getCommission(realUser.getId());
            if (commission != null){
                responseBody.setFrozenBalance(commission.getFrozenBalance());
                responseBody.setAvailableBalance(commission.getAvailableBalance());
            }

            SmcSuperiorModel superiorModel = userTools.getSuperior(loginUser.getSmcMemberModel().getAreaCode(), loginUser.getSmcMemberModel().getPhone());
            if(superiorModel != null){
                responseBody.setSuperiorName(superiorModel.getName());
                responseBody.setSuperiorType(superiorModel.getType());
            }
            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new ProfileResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new ProfileResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------SmcUserController profile End---------------");
        }
        return apiResponse;
    }

    /**
     * 上传头像
     */
    @ApiOperation(value = "上传头像", notes = "通過此接口可以修改头像", httpMethod = "POST", consumes = MediaType.MULTIPART_FORM_DATA_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/uploadIcon", method = RequestMethod.POST, consumes = MediaType.MULTIPART_FORM_DATA_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<ModifyIconResponseBody> uploadIcon(HttpServletRequest request, @RequestParam("file") MultipartFile file, String requestId, String version) {
        ApiResponse<ModifyIconResponseBody> apiResponse = new ApiResponse<ModifyIconResponseBody>();
        try {
            logger.info("---------------SmcUserController modifyIcon Begin---------------");
            // 1. 检查token
            userTools.getLoginUser(request);

            ModifyIconResponseBody responseBody = new ModifyIconResponseBody();
            userTools.handleModifyIcon(responseBody,file,request);

            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(requestId));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(requestId, e.getCode(), e.getMessage()));
            apiResponse.setBody(new ModifyIconResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(requestId));
            apiResponse.setBody(new ModifyIconResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------SmcUserController modifyIcon End---------------");
        }
        return apiResponse;
    }

    /**
     * 修改用户信息
     */
    @ApiOperation(value = "修改用户信息", notes = "通過此接口可以修改用户信息", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/modifyProfile", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<ResponseBody> modifyProfile(@RequestBody ApiRequest<SmcModifyProfileRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<ResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------SmcUserController modifyProfile Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));
            // 1. 检查参数合法性
            this.checkParams(apiRequest);
            // 2. 检查token
            userTools.getLoginUser(request);
            // 3. 检查身份
            SmcRealUserModel realUser = userTools.checkIdentityInfo( true);

            userTools.handleModifyMember(apiRequest.getBody(),request, realUser.getId());

            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new ResponseBody());
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new ResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new ResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------SmcUserController modifyProfile End---------------");
        }
        return apiResponse;
    }

    /**
     * 登出
     */
    @ApiOperation(value = "登出", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/logout", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<ResponseBody> logout(@RequestBody ApiRequest<LogoutRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<ResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------SmcUserController logout Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));
            // 1. 检查参数合法性
            this.checkParams(apiRequest);
            // 2. 检查token
            LoginUser user = userTools.getLoginUser(request);

            userTools.logout(user.getSmcMemberModel().getAreaCode(), user.getSmcMemberModel().getPhone());

            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new ResponseBody());
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new ResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new ResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------SmcUserController logout End---------------");
        }
        return apiResponse;
    }


    /**
     * 版本检查
     */
    @ApiOperation(value = "版本检查", notes = "版本检查", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/checkVersion", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<CheckVersionResponseBody> checkVersion(@RequestBody ApiRequest<CheckVersionRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<CheckVersionResponseBody> apiResponse = new ApiResponse<CheckVersionResponseBody>();
        try {
            logger.info("---------------SmcUserController checkVersion Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            CheckVersionResponseBody body = new CheckVersionResponseBody();

            //1.校验数据合法性
            this.checkParams(apiRequest);
            String maxVersion = sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.SMC_MAX_VERSION);
            String minVersion = sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.SMC_MIN_VERSION);
            String paramVersion = apiRequest.getBody().getVersion();
            String path = sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.SMC_DOWNLOAD_PATH);

            if (Util.compareVersion(paramVersion,minVersion) == -1) {
                body.setUpdateType(UpdateTypeEnum.UPDATE_TYPE_MUST_UPDATE.getCode());
                body.setPath(path);
            }else if (Util.compareVersion(paramVersion,maxVersion) == 1){
                body.setUpdateType(UpdateTypeEnum.UPDATE_TYPE_NOT_UPDATE.getCode());
            }else if (Util.compareVersion(paramVersion,minVersion) >= 0 && Util.compareVersion(paramVersion,maxVersion) == -1){
                body.setUpdateType(UpdateTypeEnum.UPDATE_TYPE_HAS_UPDATE.getCode());
                body.setPath(path);
            }else {
                body.setUpdateType(UpdateTypeEnum.UPDATE_TYPE_NOT_UPDATE.getCode());
            }

            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(body);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new CheckVersionResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new CheckVersionResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------SmcUserController checkVersion End---------------");
        }
        return apiResponse;
    }

    /**
     * 版本检查
     */
    @ApiOperation(value = "版本检查iOS", notes = "版本检查iOS", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/checkiOSVersion", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<CheckVersionResponseBody> checkiOSVersion(@RequestBody ApiRequest<CheckVersionRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<CheckVersionResponseBody> apiResponse = new ApiResponse<CheckVersionResponseBody>();
        try {
            logger.info("---------------SmcUserController checkiOSVersion Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            CheckVersionResponseBody body = new CheckVersionResponseBody();

            //1.校验数据合法性
            this.checkParams(apiRequest);
            String maxVersion = sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.SMC_MAX_VERSION_IOS);
            String minVersion = sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.SMC_MIN_VERSION_IOS);
            String paramVersion = apiRequest.getBody().getVersion();
            String path = sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.SMC_DOWNLOAD_PATH_IOS);

            if (Util.compareVersion(paramVersion,minVersion) == -1) {
                body.setUpdateType(UpdateTypeEnum.UPDATE_TYPE_MUST_UPDATE.getCode());
                body.setPath(path);
            }else if (Util.compareVersion(paramVersion,maxVersion) == 1){
                body.setUpdateType(UpdateTypeEnum.UPDATE_TYPE_NOT_UPDATE.getCode());
            }else if (Util.compareVersion(paramVersion,minVersion) >= 0 && Util.compareVersion(paramVersion,maxVersion) == -1){
                body.setUpdateType(UpdateTypeEnum.UPDATE_TYPE_HAS_UPDATE.getCode());
                body.setPath(path);
            }else {
                body.setUpdateType(UpdateTypeEnum.UPDATE_TYPE_NOT_UPDATE.getCode());
            }

            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(body);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new CheckVersionResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new CheckVersionResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------SmcUserController checkiOSVersion End---------------");
        }
        return apiResponse;
    }

    /**
     * iOS
     * 申请加入
     */
    @ApiOperation(value = "iOS申请加入", notes = "版本检查iOS", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/iOSApplyJoin", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<ApplyJoinResponseBody> iOSApplyJoin(@RequestBody ApiRequest<ApplyJoinRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<ApplyJoinResponseBody> apiResponse = new ApiResponse<ApplyJoinResponseBody>();
        ApplyJoinResponseBody responseBody = new ApplyJoinResponseBody();
        try {
            logger.info("---------------SmcUserController iOSApplyJoin Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            //1.校验数据合法性
            this.checkParams(apiRequest);
            userTools.handleApplyJoin(responseBody, apiRequest.getBody());

            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(responseBody);
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new ApplyJoinResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------SmcUserController iOSApplyJoin End---------------");
        }
        return apiResponse;
    }

    /**
     * 注销
     */
    @ApiOperation(value = "注销", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/logoff", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<ResponseBody> logoff(@RequestBody ApiRequest<LogoutRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<ResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------SmcUserController logoff Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));
            // 1. 检查参数合法性
            this.checkParams(apiRequest);
            // 2. 检查token
            LoginUser user = userTools.getLoginUser(request);

            userTools.logoff(user.getSmcMemberModel().getAreaCode(), user.getSmcMemberModel().getPhone());

            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new ResponseBody());
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new ResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new ResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------SmcUserController logoff End---------------");
        }
        return apiResponse;
    }



}
