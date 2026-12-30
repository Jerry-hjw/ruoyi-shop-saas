package com.ruoyi.shop.api.tools;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.PropertyNamingStrategy;
import com.alibaba.fastjson.TypeReference;
import com.alibaba.fastjson.serializer.SerializeConfig;
import com.ruoyi.common.constant.Constants;
import com.ruoyi.common.constant.SystemConfigConstant;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.core.domain.model.ShopMemberModel;
import com.ruoyi.common.enums.CommonStatus;
import com.ruoyi.common.enums.DistributorStatus;
import com.ruoyi.common.enums.ForeignSyncTypeEnum;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.common.utils.bean.BeanUtils;
import com.ruoyi.common.utils.sms.SendSmsUtils;
import com.ruoyi.common.utils.uuid.IdUtils;
import com.ruoyi.erp.tools.ForeignPostTools;
import com.ruoyi.model.domain.ErpPlatform;
import com.ruoyi.model.domain.ErpSyncData;
import com.ruoyi.erp.service.IErpPlatformService;
import com.ruoyi.erp.service.IErpSyncDataService;
import com.ruoyi.model.api.v1.AuthForeignHead;
import com.ruoyi.model.api.v1.request.ApiAuthForeignRequest;
import com.ruoyi.model.api.v1.request.body.foreign.ForeignModifyMemberRequestBody;
import com.ruoyi.model.api.v1.response.ApiResponse;
import com.ruoyi.model.exception.ApiErrorCode;
import com.ruoyi.model.exception.ApiException;
import com.ruoyi.common.utils.SignatureUtil;
import com.ruoyi.shop.common.enums.DeleteStatus;
import com.ruoyi.shop.common.enums.SendSmsCodeType;
import com.ruoyi.shop.domain.ShopFranchisee;
import com.ruoyi.shop.domain.ShopMember;
import com.ruoyi.shop.model.api.request.body.*;
import com.ruoyi.model.api.v1.request.body.foreign.ForeignRegisterRequestBody;
import com.ruoyi.shop.model.api.response.body.*;
import com.ruoyi.model.api.v1.response.body.foreign.ForeignResponseBody;
import com.ruoyi.shop.model.common.SmsCodeModel;
import com.ruoyi.shop.service.IShopCouponHistoryService;
import com.ruoyi.shop.service.IShopFranchiseeService;
import com.ruoyi.shop.service.IShopMemberCollectionService;
import com.ruoyi.shop.service.IShopPromoterService;
import org.apache.commons.lang3.RandomStringUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import javax.servlet.http.HttpServletRequest;
import java.text.MessageFormat;
import java.util.*;

@Component
public class ShopMemberSecurityTools extends ShopBaseTools {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());
    @Value("${common.platformType:HK}")
    private String platformType;

    @Autowired
    private IShopFranchiseeService shopFranchiseeService;
    @Autowired
    private IErpPlatformService erpPlatformService;
    @Autowired
    private IErpSyncDataService erpSyncDataService;
    @Autowired
    private ForeignPostTools foreignPostTools;
    /**
     * 用户密码登录
     */
    public void handleLogin(LoginResponseBody responseBody, LoginRequestBody requestBody) throws Exception {
        //1. 校验数据是否正确
        this.checkLogin(requestBody);
        //2. 处理返回数据
        this.setLoginResponseBody(responseBody,requestBody);
    }

    public void checkLogin(LoginRequestBody requestBody) {

    }

    public void setLoginResponseBody(LoginResponseBody responseBody, LoginRequestBody requestBody) {
        //2.验证数据库是否存在该商户
        ShopMember shopMember = shopMemberService.login(requestBody.getPhone(),requestBody.getAreaCode());
        if(shopMember == null){
            throw new ApiException(ApiErrorCode.CODE_02.getCode(),"手机号码或密码错误");
        }
        if (shopMember.getStatus().equals(CommonStatus.DISABLE.getCode())) {
            throw new ApiException(ApiErrorCode.CODE_02.getCode(),"会员已被禁用，请联系管理员");
        }
        if(!SecurityUtils.matchesPassword(requestBody.getPassword(),shopMember.getPassword())){
            throw new ApiException(ApiErrorCode.CODE_02.getCode(),"手机号码或密码错误");
        }

        String isOpenQrcodeStr = sysConfigService.selectSysConfigByKey(SystemConfigConstant.IS_OPEN_LOGIN_QRCODE).getConfigValue();
        boolean isOpenImageCode = StringUtils.isBlank(isOpenQrcodeStr) || Boolean.parseBoolean(isOpenQrcodeStr);
        if(isOpenImageCode){
            String verifyKey = Constants.CAPTCHA_CODE_KEY + requestBody.getUuid();
            String captcha = systemCacheManager.getCacheObject(verifyKey);
            systemCacheManager.deleteObject(verifyKey);
            if (captcha == null){
                throw new ApiException(ApiErrorCode.CODE_02.getCode(),"图形验证码已过期");
            }

            if (!captcha.equalsIgnoreCase(requestBody.getImageCode())){
                throw new ApiException(ApiErrorCode.CODE_02.getCode(),"图形验证码不正确");
            }
        }
        //3.将验证通过的商户信息装进LoginUser,生成token返回给前端
        responseBody.setToken(createToken(shopMember));
    }

    public String createToken(ShopMember shopMember){
        //保存最后登陆时间
        if(shopMember.getLoginTime() == null || shopMember.getLoginTime().compareTo(DateUtils.truncate(new Date(), Calendar.DATE)) == -1){
            shopMember.setLoginTime(new Date());
            shopMemberService.updateById(shopMember);
            shopIntegrationChangeHistoryService.getIntegrationByLogin(shopMember);
        }else{
            shopMember.setLoginTime(new Date());
            shopMemberService.updateById(shopMember);
        }
        LoginUser loginUser = new LoginUser();
        ShopMemberModel model = new ShopMemberModel();
        BeanUtils.copyNotNullProperties(shopMember,model);
        model.setFranchiseeType(-1);
        if(shopMember.getFranchiseeId() != null){
            ShopFranchisee shopFranchisee = shopFranchiseeService.getById(shopMember.getFranchiseeId());
            if(shopFranchisee != null &&
                    DistributorStatus.APPROVED.getCode().equals(shopFranchisee.getAuditStatus()) &&
                    DeleteStatus.N.getCode().equals(shopFranchisee.getDeleteStatus())){
                model.setFranchiseeType(shopFranchisee.getType());
            }
        }
        loginUser.setShopMemberModel(model);
        String token = tokenService.createToken(loginUser);
        return token;
    }

    /**
     * 用户注册成功后密码登录
     */
    public void handleSignUpLogin(LoginResponseBody responseBody, LoginRequestBody requestBody) throws Exception {
        //1. 校验数据是否正确
        this.checkSignUpLogin(requestBody);
        //2. 处理返回数据
        this.setSignUpLoginResponseBody(responseBody,requestBody);
    }

    public void checkSignUpLogin(LoginRequestBody requestBody) {

    }

    public void setSignUpLoginResponseBody(LoginResponseBody responseBody, LoginRequestBody requestBody) {
        ShopMember shopMember = shopMemberService.login(requestBody.getPhone(),requestBody.getAreaCode());
        if(shopMember == null){
            throw new ApiException(ApiErrorCode.CODE_02.getCode(),"手机号码或密码错误");
        }

        if (shopMember.getStatus().equals(CommonStatus.DISABLE.getCode())) {
            throw new ApiException(ApiErrorCode.CODE_02.getCode(),"会员已被禁用，请联系管理员");
        }

        if(!SecurityUtils.matchesPassword(requestBody.getPassword(),shopMember.getPassword())){
            throw new ApiException(ApiErrorCode.CODE_02.getCode(),"手机号码或密码错误");
        }
        //3.将验证通过的商户信息装进LoginUser,生成token返回给前端
        responseBody.setToken(createToken(shopMember));
    }

    /**
     * 用户短信登录
     */
    public void handleSignUpLogin(SmsLoginResponseBody responseBody, SmsLoginRequestBody requestBody) throws Exception {
        //1. 校验数据是否正确
        this.checkSmsLogin(requestBody);
        //2. 处理返回数据
        this.setSmsLoginResponseBody(responseBody,requestBody);
    }

    public void checkSmsLogin(SmsLoginRequestBody requestBody) {
        if(StringUtils.isEmpty(requestBody.getPhone())){
            throw new ApiException(ApiErrorCode.CODE_02.getCode(),"手机号码不能为空");
        }
    }

    public void setSmsLoginResponseBody(SmsLoginResponseBody responseBody, SmsLoginRequestBody requestBody) {
        //3.验证验证码是否正确
        SmsCodeModel smsCodeModel = systemCacheManager.getCacheObject(requestBody.getAreaCode() + requestBody.getPhone());
        if(smsCodeModel ==null){
            throw new ApiException(ApiErrorCode.CODE_02.getCode(),"验证码已过期，请重新点击发送");
        }
        if(!smsCodeModel.getSmsCode().equals(requestBody.getSmsCode())){
            throw new ApiException(ApiErrorCode.CODE_02.getCode(),"验证码不正确");
        }
        if(!smsCodeModel.getType().equals(SendSmsCodeType.LOGIN.getCode())){
            throw new ApiException(ApiErrorCode.CODE_02.getCode(),"验证码已过期");
        }
        //4.验证验证码是否过期
        Date sendTime = smsCodeModel.getSendTime();
        Integer validateMin = 30;
        String validateMinStr = sysConfigService.selectConfigByKey(SystemConfigConstant.SMS_CODE_VALIDATE_TIME);
        if(StringUtils.isNotEmpty(validateMinStr)){
            validateMin = Integer.parseInt(validateMinStr);
        }
        if(DateUtils.addSeconds(sendTime,validateMin).compareTo(new Date()) < 0){
            throw new ApiException(ApiErrorCode.CODE_02.getCode(),"验证码已过期，请重新点击发送");
        }
        //5.使用手机号登录
        ShopMember shopMember = shopMemberService.login(requestBody.getPhone(),requestBody.getAreaCode());
        if(shopMember == null){
            throw new ApiException(ApiErrorCode.CODE_02.getCode(),"手机号码未注册");
        }
        if (shopMember.getStatus() == 0){
            throw new ApiException(ApiErrorCode.CODE_02.getCode(),"会员已被禁用，请联系管理员");
        }
        //6.将验证通过的商户信息装进LoginUser,生成token返回给前端
        responseBody.setToken(createToken(shopMember));
    }

    /**
     * 获取验证码
     */
    public void handleSendLoginVerificationCode(SendLoginVerificationCodeResponseBody responseBody, SendLoginVerificationCodeRequestBody requestBody) throws Exception {
        //1. 校验数据是否正确
        this.checkSendLoginVerificationCode(requestBody);
        //2. 处理返回数据
        this.setSendLoginVerificationCodeResponseBody(responseBody,requestBody);
    }

    public void checkSendLoginVerificationCode(SendLoginVerificationCodeRequestBody requestBody) {
        if(StringUtils.isEmpty(requestBody.getPhone())){
            throw new ApiException(ApiErrorCode.CODE_02.getCode(),"请输入手机号码");
        }
    }

    public void setSendLoginVerificationCodeResponseBody(SendLoginVerificationCodeResponseBody responseBody, SendLoginVerificationCodeRequestBody requestBody) {
        String phone = requestBody.getPhone();
        ShopMember shopMember = shopMemberService.login(requestBody.getPhone(),requestBody.getAreaCode());
        if(requestBody.getType().equals(SendSmsCodeType.REGISTER.getCode())){
            if(shopMember != null) {
                throw new ApiException(ApiErrorCode.CODE_02.getCode(),"该手机号码已注册");
            }
        }else{
            if(shopMember == null){
                throw new ApiException(ApiErrorCode.CODE_02.getCode(),"该手机号码未注册");
            }
        }

        //3.通过手机号获取缓存信息验证是否超过时间间隔发送短信验证码
        try {
            SmsCodeModel smsCodeModel = systemCacheManager.getCacheObject(phone);
            if (smsCodeModel != null) {
                String time = sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.SMS_CODE_RE_OBTAIN_TIME_INTERVAL);
                if (StringUtils.isEmpty(time)) {
                    time = "60";
                }
                if (DateUtils.addSeconds(smsCodeModel.getSendTime(), Integer.parseInt(time)).compareTo(new Date()) > 0) {
                    throw new ApiException(ApiErrorCode.CODE_02.getCode(),"短信验证码时间间隔为" + time + "s");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        //4.发送短信验证码
        boolean isSuccess = sendMessage(requestBody,phone);
        if(!isSuccess){
            throw new ApiException(ApiErrorCode.CODE_02.getCode(),"发送短信验证码失败");
        }
    }

    private boolean sendMessage(SendLoginVerificationCodeRequestBody requestBody,String phone) {
        String areaCode = requestBody.getAreaCode();
        boolean isSendSms = Boolean.parseBoolean(sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.SMS_IS_SEND_SMS));
        boolean isSuccess = true;
        // 生成短信码
        String smsCode = isSendSms ? RandomStringUtils.randomNumeric(6) : "123456";
        //讲验证码放进缓存
        SmsCodeModel smsCodeModel = new SmsCodeModel();
        smsCodeModel.setSmsCode(smsCode);
        smsCodeModel.setSendTime(new Date());
        smsCodeModel.setType(requestBody.getType());
        systemCacheManager.setCacheObject(areaCode + phone,smsCodeModel);
        logger.info("--------------------- smsCode:   " + smsCode);

        // 用sys_config设置的短信模板组装短信内容
        String SMS_URL = sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.SMS_URL_KEY);
        String SMS_MERID = sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.SMS_MERID_KEY);
        String SMS_SECRETKEY = sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.SMS_SECRETKEY_KEY);
        String SMS_MESSAGE = sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.SMS_MESSAGE_TEMPLATE_ZH_KEY);
        String messageContent;
        messageContent = MessageFormat.format(SMS_MESSAGE, smsCode);
        if (isSendSms) {
            isSuccess = SendSmsUtils.sendVerifyCode(areaCode + "-" + phone,messageContent,SMS_URL,SMS_MERID,SMS_SECRETKEY);
        }
        return isSuccess;
    }

    /**
     * 用户注册
     */
    @Transactional(rollbackFor = Exception.class)
    public void handleRegister(RegisterResponseBody responseBody, RegisterRequestBody requestBody) throws Exception {
        //1. 校验数据是否正确
        this.checkRegister(requestBody);
        //2. 处理返回数据
        this.setRegisterResponseBody(responseBody,requestBody);
    }

    public void checkRegister(RegisterRequestBody requestBody) {
        //2.验证手机号是否已经被注册
        if(shopMemberService.checkExistByPhone(requestBody.getPhone())){
            throw new ApiException(ApiErrorCode.CODE_02.getCode(),"手机号已被注册");
        }
    }

    public void setRegisterResponseBody(RegisterResponseBody responseBody, RegisterRequestBody requestBody){
        //3.验证验证码是否正确
        SmsCodeModel smsCodeModel = systemCacheManager.getCacheObject(requestBody.getAreaCode() + requestBody.getPhone());
        if(smsCodeModel ==null){
            throw new ApiException(ApiErrorCode.CODE_02.getCode(),"验证码已过期，请重新点击发送");
        }
        if(!smsCodeModel.getSmsCode().equals(requestBody.getSmsCode())){
            throw new ApiException(ApiErrorCode.CODE_02.getCode(),"验证码不正确");
        }
        //4.验证验证码是否过期
        Date sendTime = smsCodeModel.getSendTime();
        int validateMin = 30;
        String validateMinStr = sysConfigService.selectConfigByKey(SystemConfigConstant.SMS_CODE_VALIDATE_TIME);
        if(StringUtils.isNotEmpty(validateMinStr)){
            validateMin = Integer.parseInt(validateMinStr);
        }
        if(DateUtils.addSeconds(sendTime,validateMin).compareTo(new Date()) < 0){
            throw new ApiException(ApiErrorCode.CODE_02.getCode(),"验证码已过期，请重新点击发送");
        }

        String isOpenQrcodeStr = sysConfigService.selectSysConfigByKey(SystemConfigConstant.IS_OPEN_LOGIN_QRCODE).getConfigValue();
        boolean isOpenImageCode = StringUtils.isBlank(isOpenQrcodeStr) || Boolean.parseBoolean(isOpenQrcodeStr);
        if(isOpenImageCode) {
            String verifyKey = Constants.CAPTCHA_CODE_KEY + requestBody.getUuid();
            String captcha = systemCacheManager.getCacheObject(verifyKey);
            systemCacheManager.deleteObject(verifyKey);

            if (captcha == null) {
                throw new ApiException(ApiErrorCode.CODE_02.getCode(), "图形验证码已过期");
            }

            if (!captcha.equalsIgnoreCase(requestBody.getImageCode())) {
                throw new ApiException(ApiErrorCode.CODE_02.getCode(), "图形验证码不正确");
            }
        }

        requestBody.setPassword(SecurityUtils.encryptPassword(requestBody.getPassword()));
        if(StringUtils.isNotEmpty(requestBody.getTakeDeliveryPassword())){
            requestBody.setTakeDeliveryPassword(SecurityUtils.encryptPassword(requestBody.getTakeDeliveryPassword()));
        }
        //6.保存数据到数据库
        shopMemberService.register(requestBody.getUsername(), requestBody.getPhone(), requestBody.getPassword(),requestBody.getInvitationCode(),requestBody.getAreaCode(),requestBody.getTakeDeliveryPassword(), true);

        //7.调用中心服务器的同步方法
        if(!Objects.equals(this.platformType, Constants.CENTER_ABBREVIATION)){
            handleRegister(requestBody);
        } else {//如果是中心注册，直接添加到sync_data表
            ShopMember member = this.shopMemberService.login(requestBody.getPhone(), requestBody.getAreaCode());
            List<ErpPlatform> list = erpPlatformService.list();
            for(int i = 0; i <= list.size() - 1; i++){
                ErpPlatform platform = list.get(i);
                if(!platform.getAbbreviation().equals(Constants.CENTER_ABBREVIATION)){
                    ErpSyncData erpSyncData = new ErpSyncData();
                    erpSyncData.setChangeTime(new Date());
                    erpSyncData.setSyncType(ForeignSyncTypeEnum.REGISTER_MEMBER.getCode());
                    erpSyncData.setPlatformId(platform.getId());
                    erpSyncData.setStatus(0);
                    erpSyncData.setSyncDataId(member.getId());
                    erpSyncDataService.save(erpSyncData);
                }
            }
        }
    }

    private void handleRegister(RegisterRequestBody requestBody){
        ErpPlatform platformCenter = erpPlatformService.getByTips(Constants.CENTER_ABBREVIATION);
        ErpPlatform currentPlatform = erpPlatformService.getByTips(platformType);
        ForeignRegisterRequestBody body = new ForeignRegisterRequestBody();
        body.setPassword(requestBody.getPassword());
        body.setTakeDeliveryPassword(requestBody.getTakeDeliveryPassword());
        body.setAreaCode(requestBody.getAreaCode());
        body.setPhone(requestBody.getPhone());
        body.setUsername(requestBody.getUsername());
        body.setInvitationCode(requestBody.getInvitationCode());
        String resp = foreignPostTools.postToCenter(platformCenter.getApiUrl()+"/shop-foreign/member/register", currentPlatform.getId(), platformCenter.getApiKey(), body);
        ApiResponse<ForeignResponseBody> apiResponse = JSON.parseObject(resp, new TypeReference<ApiResponse<ForeignResponseBody>>(){});
        if(!apiResponse.getHead().getCode().equals(ApiErrorCode.CODE_00.getCode())){
            throw new ApiException(ApiErrorCode.CODE_01.getCode(), "中心服务器处理数据失败");
        }
    }

    /**
     * 忘记密码
     */
    @Transactional(rollbackFor = Exception.class)
    public void handleForgetPassword(ForgetPasswordResponseBody responseBody, ForgetPasswordRequestBody requestBody) throws Exception {
        //1. 校验数据是否正确
        this.checkForgetPassword(requestBody);
        //2. 处理返回数据
        this.setForgetPasswordResponseBody(responseBody,requestBody);
    }

    public void checkForgetPassword(ForgetPasswordRequestBody requestBody) {
        //2.验证手机号是否为空
        if(StringUtils.isEmpty(requestBody.getPhone())){
            throw new ApiException(ApiErrorCode.CODE_02.getCode(),"请输入手机号码");
        }
    }

    public void setForgetPasswordResponseBody(ForgetPasswordResponseBody responseBody, ForgetPasswordRequestBody requestBody) {
        //2.验证手机号是否为空
        String phone = requestBody.getPhone();
        if(StringUtils.isEmpty(requestBody.getPassword())){
            throw new ApiException(ApiErrorCode.CODE_02.getCode(),"请输入密码");
        }
        //3.验证该手机号是否已被注册
        ShopMember shopMember = shopMemberService.login(phone,requestBody.getAreaCode());
        if(shopMember == null){
            throw new ApiException(ApiErrorCode.CODE_02.getCode(),"该手机号未注册");
        }
        //4.验证验证码是否正确
        SmsCodeModel smsCodeModel = systemCacheManager.getCacheObject(requestBody.getAreaCode() + requestBody.getPhone());
        if(smsCodeModel ==null){
            throw new ApiException(ApiErrorCode.CODE_02.getCode(),"验证码已过期，请重新点击发送");
        }
        if(!smsCodeModel.getSmsCode().equals(requestBody.getSmsCode())){
            throw new ApiException(ApiErrorCode.CODE_02.getCode(),"验证码不正确");
        }
        if(!smsCodeModel.getType().equals(SendSmsCodeType.FORGET_PASSWORD.getCode())){
            throw new ApiException(ApiErrorCode.CODE_02.getCode(),"验证码已过期");
        }
        //5.验证验证码是否过期
        Date sendTime = smsCodeModel.getSendTime();
        Integer validateMin = 30;
        String validateMinStr = sysConfigService.selectConfigByKey(SystemConfigConstant.SMS_CODE_VALIDATE_TIME);
        if(StringUtils.isNotEmpty(validateMinStr)){
            validateMin = Integer.parseInt(validateMinStr);
        }
        if(DateUtils.addSeconds(sendTime,validateMin).compareTo(new Date()) < 0){
            throw new ApiException(ApiErrorCode.CODE_02.getCode(),"验证码已过期，请重新点击发送");
        }
        //7.验证新密码是否与旧密码相同
        String password = requestBody.getPassword();
        if(SecurityUtils.matchesPassword(password,shopMember.getPassword())){
            throw new ApiException(ApiErrorCode.CODE_02.getCode(),"新密码不能和原密码相同");
        }
        //6.保存密码
        boolean re = shopMemberService.forgetPassword(shopMember,SecurityUtils.encryptPassword(password));
        if(!re){
            throw new ApiException(ApiErrorCode.CODE_02.getCode(),"提交失败，请重新提交");
        }
        //调用中心服务器的同步方法
        doCallSyncFunction(shopMember);
    }

    /**
     * 修改密码
     */
    @Transactional(rollbackFor = Exception.class)
    public void handleForgetPassword(ModifyPasswordResponseBody responseBody, ModifyPasswordRequestBody requestBody,HttpServletRequest request) throws Exception {
        // 1. 检查用户是否登录
        ShopMemberModel memberModel = super.getLoginUser(request);
        //2. 校验数据是否正确
        this.checkForgetPassword(requestBody);
        //3. 处理返回数据
        this.setForgetPasswordResponseBody(responseBody,requestBody, memberModel);
    }

    public void checkForgetPassword(ModifyPasswordRequestBody requestBody) {

    }

    public void setForgetPasswordResponseBody(ModifyPasswordResponseBody responseBody, ModifyPasswordRequestBody requestBody, ShopMemberModel shopMemberModel) {
        //3.判断旧密码是否输入正确
        ShopMember shopMember = shopMemberService.getById(shopMemberModel.getId());
        if(shopMember.getPassword() != null && (!SecurityUtils.matchesPassword(requestBody.getOldPassword(),shopMember.getPassword()))){
            throw new ApiException(ApiErrorCode.CODE_02.getCode(),"旧密码错误，请重新输入");
        }
        //4.将新密码更新到数据库
        shopMember.setPassword(SecurityUtils.encryptPassword(requestBody.getNewPassword()));
        shopMemberService.updateById(shopMember);
        //5.调用中心服务器的同步方法
        doCallSyncFunction(shopMember);
    }

    /**
     * 修改提货密码选项
     */
    @Transactional(rollbackFor = Exception.class)
    public void handleModifyTakePasswordSelect(ModifyTakePasswordSelectResponseBody responseBody, ModifyTakePasswordSelectRequestBody requestBody,HttpServletRequest request) throws Exception {
        // 1. 检查用户是否登录
        ShopMemberModel memberModel = super.getLoginUser(request);
        //2. 校验数据是否正确
        this.checkModifyTakePasswordSelect(requestBody);
        //3. 处理返回数据
        this.setModifyTakePasswordSelectResponseBody(responseBody,requestBody, memberModel);
    }

    public void checkModifyTakePasswordSelect(ModifyTakePasswordSelectRequestBody requestBody) {

    }

    public void setModifyTakePasswordSelectResponseBody(ModifyTakePasswordSelectResponseBody responseBody, ModifyTakePasswordSelectRequestBody requestBody, ShopMemberModel shopMemberModel) {
        ShopMember shopMember = shopMemberService.getById(shopMemberModel.getId());

        shopMember.setIsTakePasswordByDelivery(requestBody.getIsTakePasswordByDelivery());
        shopMember.setIsTakePasswordByQrcode(requestBody.getIsTakePasswordByQrcode());
        shopMemberService.updateById(shopMember);
        ////调用中心服务器的同步方法
        doCallSyncFunction(shopMember);
    }

    /**
     * 忘记密码
     */
    @Transactional(rollbackFor = Exception.class)
    public void handleUpdateTakeDeliveryPassword(UpdateTakeDeliveryPasswordResponseBody responseBody, UpdateTakeDeliveryPasswordRequestBody requestBody) throws Exception {
        //1. 校验数据是否正确
        this.checkUpdateTakeDeliveryPassword(requestBody);
        //2. 处理返回数据
        this.setUpdateTakeDeliveryPasswordResponseBody(responseBody,requestBody);
    }

    public void checkUpdateTakeDeliveryPassword(UpdateTakeDeliveryPasswordRequestBody requestBody) {
        if(StringUtils.isEmpty(requestBody.getPhone())){
            throw new ApiException(ApiErrorCode.CODE_02.getCode(),"请输入手机号码");
        }
        if(StringUtils.isEmpty(requestBody.getPassword())){
            throw new ApiException(ApiErrorCode.CODE_02.getCode(),"请输入密码");
        }
    }

    public void setUpdateTakeDeliveryPasswordResponseBody(UpdateTakeDeliveryPasswordResponseBody responseBody, UpdateTakeDeliveryPasswordRequestBody requestBody) {
        String phone = requestBody.getPhone();
        //3.验证该手机号是否已被注册
        ShopMember shopMember = shopMemberService.login(phone,requestBody.getAreaCode());
        if(shopMember == null){
            throw new ApiException(ApiErrorCode.CODE_02.getCode(),"该手机号未注册");
        }
        //4.验证验证码是否正确
        SmsCodeModel smsCodeModel = systemCacheManager.getCacheObject(requestBody.getAreaCode() + requestBody.getPhone());
        if(smsCodeModel ==null){
            throw new ApiException(ApiErrorCode.CODE_02.getCode(),"验证码已过期，请重新点击发送");
        }
        if(!smsCodeModel.getSmsCode().equals(requestBody.getSmsCode())){
            throw new ApiException(ApiErrorCode.CODE_02.getCode(),"验证码不正确");
        }
        //5.验证验证码是否过期
        Date sendTime = smsCodeModel.getSendTime();
        Integer validateMin = 30;
        String validateMinStr = sysConfigService.selectConfigByKey(SystemConfigConstant.SMS_CODE_VALIDATE_TIME);
        if(StringUtils.isNotEmpty(validateMinStr)){
            validateMin = Integer.parseInt(validateMinStr);
        }
        if(DateUtils.addSeconds(sendTime,validateMin).compareTo(new Date()) < 0){
            throw new ApiException(ApiErrorCode.CODE_02.getCode(),"验证码已过期，请重新点击发送");
        }
        //6.验证旧密码是否正确
            /*if(StringUtils.isNotEmpty(shopMember.getTakeDeliveryPassword())){
                if(!SecurityUtils.matchesPassword(requestBody.getOldPassword(),shopMember.getTakeDeliveryPassword())){
                    apiResponse.setHead(Head.buildVerifyFailResponseHead(apiRequest.getHead().getRequestId(),"旧密码不正确"));
                    apiResponse.setBody(body);
                    return apiResponse;
                }
            }*/
        //7.验证新密码是否与旧密码相同
        String password = requestBody.getPassword();
            /*if(SecurityUtils.matchesPassword(password,shopMember.getTakeDeliveryPassword())){
                apiResponse.setHead(Head.buildVerifyFailResponseHead(apiRequest.getHead().getRequestId(),"新密码不能和原密码相同"));
                apiResponse.setBody(body);
                return apiResponse;
            }*/
        //6.保存密码
        if(StringUtils.isEmpty(shopMember.getTakeDeliveryPassword())){
            shopMember.setIsTakePasswordByDelivery(requestBody.getIsTakePasswordByDelivery());
            shopMember.setIsTakePasswordByQrcode(requestBody.getIsTakePasswordByQrcode());
        }
        shopMember.setTakeDeliveryPassword(SecurityUtils.encryptPassword(password));
        boolean re = shopMemberService.updateById(shopMember);
        if(!re){
            throw new ApiException(ApiErrorCode.CODE_02.getCode(),"提交失败，请重新提交");
        }

        //调用中心服务器的同步方法
        doCallSyncFunction(shopMember);
    }

    /**
     * 调用中心服务器的同步方法
     * @param member
     */
    private void doCallSyncFunction(ShopMember member){
        //如果是中心，直接插入数据库表sync_data
        if(Objects.equals(this.platformType, Constants.CENTER_ABBREVIATION)){
            List<ErpPlatform> list = erpPlatformService.list();
            for(int i = 0; i <= list.size() - 1; i++){
                ErpPlatform platform = list.get(i);
                if(!platform.getAbbreviation().equals(Constants.CENTER_ABBREVIATION)){
                    ErpSyncData erpSyncData = new ErpSyncData();
                    erpSyncData.setChangeTime(new Date());
                    erpSyncData.setSyncType(ForeignSyncTypeEnum.EDIT_MEMBER.getCode());
                    erpSyncData.setPlatformId(platform.getId());
                    erpSyncData.setStatus(0);
                    erpSyncData.setSyncDataId(member.getId());
                    erpSyncDataService.save(erpSyncData);
                }
            }
        } else {
            ErpPlatform platformCenter = erpPlatformService.getByTips(Constants.CENTER_ABBREVIATION);
            ErpPlatform currentPlatform = erpPlatformService.getByTips(platformType);
            ForeignModifyMemberRequestBody body = new ForeignModifyMemberRequestBody();
            body.setPassword(member.getPassword());
            body.setIsTakePasswordByDelivery(member.getIsTakePasswordByDelivery());
            body.setIsTakePasswordByQrcode(member.getIsTakePasswordByQrcode());
            body.setTakePassword(member.getTakeDeliveryPassword());
            body.setUsername(member.getUsername());
            body.setGender(member.getGender());
            if(member.getBirthday() != null){
                body.setBirthday(DateFormatUtils.format(member.getBirthday(), "yyyy-MM-dd"));
            }
//            body.setIcon(member.getIcon());
            body.setPhone(member.getPhone());
            body.setAreaCode(member.getAreaCode());
            String resp = foreignPostTools.postToCenter(platformCenter.getApiUrl()+"/shop-foreign/member/modify",currentPlatform.getId(), platformCenter.getApiKey(), body);
            ApiResponse<ForeignResponseBody> apiResponse = JSON.parseObject(resp, new TypeReference<ApiResponse<ForeignResponseBody>>(){});
            if(!apiResponse.getHead().getCode().equals(ApiErrorCode.CODE_00.getCode())){
                throw new ApiException(ApiErrorCode.CODE_01.getCode(), "中心服务器处理数据失败");
            }
        }
    }
}
