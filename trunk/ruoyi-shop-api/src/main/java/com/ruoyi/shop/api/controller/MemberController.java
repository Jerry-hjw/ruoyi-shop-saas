package com.ruoyi.shop.api.controller;

import com.alibaba.fastjson.JSON;
import com.github.xiaoymin.knife4j.annotations.ApiSort;
import com.ruoyi.common.config.RuoYiConfig;
import com.ruoyi.common.constant.Constants;
import com.ruoyi.common.constant.SystemConfigConstant;
import com.ruoyi.common.core.cache.SystemCacheManager;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.core.domain.model.ShopMemberModel;
import com.ruoyi.common.enums.ActivityAuditStatusEnums;
import com.ruoyi.common.enums.CommonStatus;
import com.ruoyi.common.enums.DistributorStatus;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.common.utils.VerifyCodeUtils;
import com.ruoyi.common.utils.bean.BeanUtils;
import com.ruoyi.common.utils.file.FileUploadUtils;
import com.ruoyi.common.utils.sign.Base64;
import com.ruoyi.common.utils.sms.SendSmsUtils;
import com.ruoyi.common.utils.uuid.IdUtils;
import com.ruoyi.framework.web.service.TokenService;
import com.ruoyi.model.api.v1.Head;
import com.ruoyi.model.api.v1.request.ApiRequest;
import com.ruoyi.model.api.v1.response.ApiResponse;
import com.ruoyi.model.enums.LanguageEnum;
import com.ruoyi.model.exception.ApiException;
import com.ruoyi.shop.api.tools.ShopMemberDetailTools;
import com.ruoyi.shop.api.tools.ShopMemberSecurityTools;
import com.ruoyi.shop.common.enums.CouponUseStatus;
import com.ruoyi.shop.common.enums.SendSmsCodeType;
import com.ruoyi.shop.domain.ShopDistributor;
import com.ruoyi.shop.domain.ShopFranchisee;
import com.ruoyi.shop.domain.ShopMember;
import com.ruoyi.shop.handler.AsyncHandler;
import com.ruoyi.shop.model.api.request.body.*;
import com.ruoyi.shop.model.api.response.body.*;
import com.ruoyi.shop.model.common.SmsCodeModel;
import com.ruoyi.shop.service.*;
import com.ruoyi.system.service.ISysConfigService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.lang3.RandomStringUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.io.ByteArrayOutputStream;
import java.text.MessageFormat;
import java.text.ParseException;
import java.util.Calendar;
import java.util.Date;
import java.util.concurrent.TimeUnit;

/**
 * 用户操作相关接口进
 *
 * @author Ben.
 */
@Api("用户操作相关接口")
@ApiSort(0)
@RestController
@RequestMapping("/member")
public class MemberController extends BaseController {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    private ShopMemberSecurityTools shopMemberSecurityTools;

    @Autowired
    private ShopMemberDetailTools shopMemberDetailTools;

    @Autowired
    private SystemCacheManager systemCacheManager;

    /**
     * 获取会员简介
     */
    @ApiOperation(value = "会员简介", notes = "获取会员简介", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/profile", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<MemberProfileResponseBody> memberProfile(@RequestBody ApiRequest<MemberProfileRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<MemberProfileResponseBody> apiResponse = new ApiResponse<>();
        try {
            logger.info("---------------MemberController memberProfile Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            MemberProfileResponseBody responseBody = new MemberProfileResponseBody();

            shopMemberDetailTools.handleMemberProfile(responseBody,apiRequest.getBody(),request);
            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new MemberProfileResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new MemberProfileResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------MemberController memberProfile End---------------");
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
            logger.info("---------------MemberController login Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            LoginResponseBody responseBody = new LoginResponseBody();

            shopMemberSecurityTools.handleLogin(responseBody,apiRequest.getBody());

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
            logger.info("---------------MemberController login End---------------");
        }
        return apiResponse;
    }

    /**
     * 用户注册成功后密码登录
     */
    @ApiOperation(value = "用户注册成功后密码登录", notes = "通過此接口可以让用户使用密码登录", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/signUpLogin", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<LoginResponseBody> signUpLogin(@RequestBody ApiRequest<LoginRequestBody> apiRequest) {
        ApiResponse<LoginResponseBody> apiResponse = new ApiResponse<LoginResponseBody>();
        try {
            logger.info("---------------MemberController signUpLogin Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            LoginResponseBody responseBody = new LoginResponseBody();

            //1.校验数据合法性
            this.checkParams(apiRequest);
            //2.验证数据库是否存在该商户
            shopMemberSecurityTools.handleSignUpLogin(responseBody,apiRequest.getBody());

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
            logger.info("---------------MemberController signUpLogin End---------------");
        }
        return apiResponse;
    }

    /**
     * 用户密码登录
     */
    @ApiOperation(value = "退出登录", notes = "退出登录", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/logout", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<LoginResponseBody> logout(@RequestBody ApiRequest<LoginRequestBody> apiRequest,HttpServletRequest request) {
        ApiResponse<LoginResponseBody> apiResponse = new ApiResponse<LoginResponseBody>();
        try {
            logger.info("---------------MemberController Logout Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            LoginResponseBody body = new LoginResponseBody();
            //清除token
            tokenService.delLoginUser(request);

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
            logger.info("---------------MemberController Logout End---------------");
        }
        return apiResponse;
    }

    /**
     * 用户密码登录
     */
    @ApiOperation(value = "用户短信登录", notes = "通過此接口可以让用户使用短信登录", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/smsLogin", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<SmsLoginResponseBody> smsLogin(@RequestBody ApiRequest<SmsLoginRequestBody> apiRequest) {
        ApiResponse<SmsLoginResponseBody> apiResponse = new ApiResponse<SmsLoginResponseBody>();
        try {
            logger.info("---------------MemberController login Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            SmsLoginResponseBody responseBody = new SmsLoginResponseBody();

            shopMemberSecurityTools.handleSignUpLogin(responseBody,apiRequest.getBody());

            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new SmsLoginResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new SmsLoginResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------MemberController login End---------------");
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
            logger.info("---------------MemberController sendVerificationCode Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            SendLoginVerificationCodeResponseBody responseBody = new SendLoginVerificationCodeResponseBody();

            shopMemberSecurityTools.handleSendLoginVerificationCode(responseBody,apiRequest.getBody());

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
            logger.info("---------------MemberController sendVerificationCode End---------------");
        }
        return apiResponse;
    }

    /**
     * 用户注册
     */
    @ApiOperation(value = "用户注册", notes = "通過此接口可以获取用户注册的结果", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/register", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public synchronized ApiResponse<RegisterResponseBody> register(@RequestBody ApiRequest<RegisterRequestBody> apiRequest) {
        ApiResponse<RegisterResponseBody> apiResponse = new ApiResponse<RegisterResponseBody>();
        try {
            logger.info("---------------MemberController register Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            RegisterResponseBody responseBody = new RegisterResponseBody();

            shopMemberSecurityTools.handleRegister(responseBody,apiRequest.getBody());

            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new RegisterResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new RegisterResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------MemberController register End---------------");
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
            logger.info("---------------MemberController forgetPassword Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            ForgetPasswordResponseBody responseBody = new ForgetPasswordResponseBody();

            shopMemberSecurityTools.handleForgetPassword(responseBody,apiRequest.getBody());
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
            logger.info("---------------MemberController forgetPassword End---------------");
        }
        return apiResponse;
    }

    /**
     * 修改密码
     */
    @ApiOperation(value = "修改密码", notes = "通過此接口修改密码", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/modifyPassword", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<ModifyPasswordResponseBody> modifyPassword(@RequestBody ApiRequest<ModifyPasswordRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<ModifyPasswordResponseBody> apiResponse = new ApiResponse<ModifyPasswordResponseBody>();
        try {
            logger.info("---------------MemberController modifyPassword Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            ModifyPasswordResponseBody responseBody = new ModifyPasswordResponseBody();

            shopMemberSecurityTools.handleForgetPassword(responseBody,apiRequest.getBody(),request);

            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new ModifyPasswordResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new ModifyPasswordResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------MemberController modifyPassword End---------------");
        }
        return apiResponse;
    }

    /**
     * 修改用户信息
     */
    @ApiOperation(value = "修改用户信息", notes = "通過此接口可以修改用户信息", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/modifyMember", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<ModifyMemberResponseBody> modifyMember(@RequestBody ApiRequest<ModifyMemberRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<ModifyMemberResponseBody> apiResponse = new ApiResponse<ModifyMemberResponseBody>();
        try {
            logger.info("---------------MemberController modifyMember Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            ModifyMemberResponseBody responseBody = new ModifyMemberResponseBody();

            shopMemberDetailTools.handleModifyMember(responseBody,apiRequest.getBody(),request);

            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new ModifyMemberResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new ModifyMemberResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------MemberController modifyMember End---------------");
        }
        return apiResponse;
    }

    /**
     * 修改用户信息
     */
    @ApiOperation(value = "修改实名认证", notes = "通過此接口可以修改用户信息", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/modifyVerified", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<ModifyVerifiedResponseBody> modifyVerified(@RequestBody ApiRequest<ModifyMemberRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<ModifyVerifiedResponseBody> apiResponse = new ApiResponse<ModifyVerifiedResponseBody>();
        try {
            logger.info("---------------MemberController modifyVerified Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            ModifyVerifiedResponseBody responseBody = new ModifyVerifiedResponseBody();

            shopMemberDetailTools.handleModifyVerified(responseBody,apiRequest.getBody(),request);

            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new ModifyVerifiedResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new ModifyVerifiedResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------MemberController modifyVerified End---------------");
        }
        return apiResponse;
    }

    /**
     * 修改用户信息
     */
    @ApiOperation(value = "修改提货密码选项", notes = "修改提货密码选项", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/modifyTakePasswordSelect", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<ModifyTakePasswordSelectResponseBody> modifyTakePasswordSelect(@RequestBody ApiRequest<ModifyTakePasswordSelectRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<ModifyTakePasswordSelectResponseBody> apiResponse = new ApiResponse<ModifyTakePasswordSelectResponseBody>();
        try {
            logger.info("---------------MemberController modifyTakePasswordSelect Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            ModifyTakePasswordSelectResponseBody responseBody = new ModifyTakePasswordSelectResponseBody();

            shopMemberSecurityTools.handleModifyTakePasswordSelect(responseBody,apiRequest.getBody(),request);

            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new ModifyTakePasswordSelectResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new ModifyTakePasswordSelectResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------MemberController modifyTakePasswordSelect End---------------");
        }
        return apiResponse;
    }

    /**
     * 修改头像
     */
    @ApiOperation(value = "修改头像", notes = "通過此接口可以修改头像", httpMethod = "POST", consumes = MediaType.MULTIPART_FORM_DATA_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/modifyIcon", method = RequestMethod.POST, consumes = MediaType.MULTIPART_FORM_DATA_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<ModifyIconResponseBody> modifyIcon(HttpServletRequest request, @RequestParam("file") MultipartFile file, String requestId, String version) {
        ApiResponse<ModifyIconResponseBody> apiResponse = new ApiResponse<ModifyIconResponseBody>();
        try {
            logger.info("---------------MemberController modifyIcon Begin---------------");

            ModifyIconResponseBody responseBody = new ModifyIconResponseBody();

            shopMemberDetailTools.handleModifyIcon(responseBody,file,request);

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
            logger.info("---------------MemberController modifyIcon End---------------");
        }
        return apiResponse;
    }

    /**
     * 获取验证码
     */
    @ApiOperation(value = "获取验证码", notes = "通過此接口可以在注册时获取验证码", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/getImageCode", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<GetImageCodeResponseBody> getImageCode(@RequestBody ApiRequest<GetImageCodeRequestBody> apiRequest) {
        ApiResponse<GetImageCodeResponseBody> apiResponse = new ApiResponse<GetImageCodeResponseBody>();
        try {
            logger.info("---------------MemberController getImageCode Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            GetImageCodeResponseBody body = new GetImageCodeResponseBody();

            //1.校验数据合法性
            this.checkParams(apiRequest);

            // 生成随机字串
            String verifyCode = VerifyCodeUtils.generateVerifyCode(4);

            // 唯一标识
            String uuid = IdUtils.simpleUUID();
            System.out.println("uuid:" + uuid);
            String verifyKey = Constants.CAPTCHA_CODE_KEY + uuid;

            systemCacheManager.setCacheObject(verifyKey, verifyCode, Constants.CAPTCHA_EXPIRATION, TimeUnit.MINUTES);
            // 生成图片
            int w = 111, h = 36;
            ByteArrayOutputStream stream = new ByteArrayOutputStream();
            VerifyCodeUtils.outputImage(w, h, stream, verifyCode);

            body.setImg(Base64.encode(stream.toByteArray()));
            body.setUuid(uuid);
            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(body);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new GetImageCodeResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new GetImageCodeResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------MemberController getImageCode End---------------");
        }
        return apiResponse;
    }

    @ApiOperation(value = "获得用户信息", notes = "通過此接口可以获得用户信息", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/getMemberInfo", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<GetMemberInfoResponseBody> getMemberInfo(@RequestBody ApiRequest<GetMemberInfoRequestBody> apiRequest, HttpServletRequest request) {
        ApiResponse<GetMemberInfoResponseBody> apiResponse = new ApiResponse<GetMemberInfoResponseBody>();
        try {
            logger.info("---------------MemberController getMemberInfo Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            GetMemberInfoResponseBody responseBody = new GetMemberInfoResponseBody();

            shopMemberDetailTools.handleGetMemberInfo(responseBody,apiRequest.getBody(),request);

            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new GetMemberInfoResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new GetMemberInfoResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------MemberController getMemberInfo End---------------");
        }
        return apiResponse;
    }

    /**
     * 忘记密码
     */
    @ApiOperation(value = "忘记密码", notes = "通過此接口可以手机验证来修改密码", httpMethod = "POST", consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @RequestMapping(value = "/updateTakeDeliveryPassword", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_UTF8_VALUE, produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ApiResponse<UpdateTakeDeliveryPasswordResponseBody> updateTakeDeliveryPassword(@RequestBody ApiRequest<UpdateTakeDeliveryPasswordRequestBody> apiRequest) {
        ApiResponse<UpdateTakeDeliveryPasswordResponseBody> apiResponse = new ApiResponse<UpdateTakeDeliveryPasswordResponseBody>();
        try {
            logger.info("---------------MemberController updateTakeDeliveryPassword Begin---------------");
            logger.info("---------------request parameter:" + JSON.toJSONString(apiRequest));

            UpdateTakeDeliveryPasswordResponseBody responseBody = new UpdateTakeDeliveryPasswordResponseBody();

            //1.校验数据合法性
            this.checkParams(apiRequest);
            shopMemberSecurityTools.handleUpdateTakeDeliveryPassword(responseBody,apiRequest.getBody());
            // 设置客户端响应信息
            apiResponse.setHead(Head.buildSuccessResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(responseBody);
        } catch (ApiException e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildResponseHead(apiRequest.getHead().getRequestId(), e.getCode(), e.getMessage()));
            apiResponse.setBody(new UpdateTakeDeliveryPasswordResponseBody());
            return apiResponse;
        } catch (Exception e) {
            logger.error(ExceptionUtils.getStackTrace(e));
            apiResponse.setHead(Head.buildSystemErrorResponseHead(apiRequest.getHead().getRequestId()));
            apiResponse.setBody(new UpdateTakeDeliveryPasswordResponseBody());
            return apiResponse;
        } finally {
            logger.info("---------------response parameter:" + JSON.toJSONString(apiResponse));
            logger.info("---------------MemberController updateTakeDeliveryPassword End---------------");
        }
        return apiResponse;
    }
}

