package com.ruoyi.smc.api.tools;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.config.RuoYiConfig;
import com.ruoyi.common.constant.Constants;
import com.ruoyi.common.constant.SystemConfigConstant;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.core.domain.model.SmcUserModel;
import com.ruoyi.common.enums.CommonStatus;
import com.ruoyi.common.enums.DistributorStatus;
import com.ruoyi.common.enums.ForeignSyncTypeEnum;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.common.utils.bean.BeanUtils;
import com.ruoyi.common.utils.file.FileUploadUtils;
import com.ruoyi.common.utils.sms.SendSmsUtils;
import com.ruoyi.erp.service.IErpPlatformService;
import com.ruoyi.erp.service.IErpSyncDataService;
import com.ruoyi.erp.tools.ForeignPostTools;
import com.ruoyi.model.api.v1.request.body.foreign.ForeignModifyMemberRequestBody;
import com.ruoyi.model.api.v1.request.body.foreign.ForeignSyncDeviceTokenRequestBody;
import com.ruoyi.model.api.v1.response.ApiResponse;
import com.ruoyi.model.api.v1.response.body.foreign.ForeignResponseBody;
import com.ruoyi.model.domain.ErpPlatform;
import com.ruoyi.model.domain.ErpSyncData;
import com.ruoyi.model.exception.ApiErrorCode;
import com.ruoyi.model.exception.ApiException;
import com.ruoyi.shop.common.enums.DeleteStatus;
import com.ruoyi.shop.common.enums.FranchiseeAuditStatusEnum;
import com.ruoyi.shop.common.enums.SendSmsCodeType;
import com.ruoyi.shop.domain.*;
import com.ruoyi.shop.model.api.response.body.ModifyIconResponseBody;
import com.ruoyi.shop.model.common.SmsCodeModel;
import com.ruoyi.smc.api.utils.AESUtils;
import com.ruoyi.smc.model.SmcCommissionModel;
import com.ruoyi.smc.model.SmcRecommendCodeModel;
import com.ruoyi.smc.model.SmcSuperiorModel;
import com.ruoyi.smc.model.request.*;
import com.ruoyi.smc.model.response.ApplyJoinResponseBody;
import com.ruoyi.smc.model.response.ForgetPasswordResponseBody;
import com.ruoyi.smc.model.response.LoginResponseBody;
import com.ruoyi.smc.model.response.SendLoginVerificationCodeResponseBody;
import com.ruoyi.smc.service.ISmcDistributeApplyService;
import com.ruoyi.smc.service.ISmcUserService;
import org.apache.commons.lang3.RandomStringUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import java.text.MessageFormat;
import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.Objects;

@Component
public class SmcUserApiTools extends SmcBaseTools {


    @Value("${common.platformType:HK}")
    private String platformType;

    @Autowired
    private ISmcUserService userService;
    @Autowired
    private SmcCommissionApiTools commissionApiTools;

    @Autowired
    private IErpPlatformService erpPlatformService;
    @Autowired
    private ForeignPostTools foreignPostTools;
    @Autowired
    private IErpSyncDataService erpSyncDataService;
    @Autowired
    private ISmcDistributeApplyService distributeApplyService;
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
        if(requestBody.getAreaCode() == null){
            throw new ApiException(ApiErrorCode.CODE_02.getCode(),"区号不能为空");
        }
        if(requestBody.getPhone() == null){
            throw new ApiException(ApiErrorCode.CODE_02.getCode(),"手机号码不能为空");
        }
        if(requestBody.getPassword() == null){
            throw new ApiException(ApiErrorCode.CODE_02.getCode(),"密码不能为空");
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public void setLoginResponseBody(LoginResponseBody responseBody, LoginRequestBody requestBody) {
        //2.验证数据库是否存在该商户
        ShopMember shopMember = smcMemberService.getMember(requestBody.getAreaCode(), requestBody.getPhone());
        if(shopMember == null){
            throw new ApiException(ApiErrorCode.CODE_02.getCode(),"手机号码或密码错误");
        }
        if (shopMember.getStatus().equals(CommonStatus.DISABLE.getCode())) {
            throw new ApiException(ApiErrorCode.CODE_02.getCode(),"会员已被禁用，请联系管理员");
        }
        String key = sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.SMC_ENCRYPT_KEY);
        String password = "";
        if (StringUtils.isNotEmpty(requestBody.getPassword())) {
            try {
                password = AESUtils.aesDecodeStr(requestBody.getPassword(), key);
            } catch (Exception e) {
                throw new ApiException(ApiErrorCode.CODE_02.getCode(),"手机号码或密码错误");
            }
        }
        if(!SecurityUtils.matchesPassword(password,shopMember.getPassword())){
            throw new ApiException(ApiErrorCode.CODE_02.getCode(),"手机号码或密码错误");
        }
        ShopPromoter promoter = null;
        boolean result = getFranchiseeAndDistributor(shopMember.getDistributorId(), responseBody);
        if(!result && StringUtils.isNotEmpty(shopMember.getPromoterId())){//不是分销商和加盟商时，再检查是否为销售员
            promoter = smcPromoterService.getById(shopMember.getPromoterId());
            if(promoter != null && promoter.getStatus().equals(1)){
                responseBody.setPromoterId(promoter.getId());
                result = getFranchiseeAndDistributor(promoter.getDistributorId(), responseBody);
            }
        }
        if(!result){
            throw new ApiException(ApiErrorCode.CODE_02.getCode(),"只有加盟商/分销商/销售员身份才可以登录");
        }

        shopMember.setDeviceToken(requestBody.getDeviceToken());
        shopMember.setDeviceType(requestBody.getDeviceType());
        shopMember.setIsGooglePlay(requestBody.getIsGooglePlay());
        boolean updateResult = smcMemberService.updateById(shopMember);
        if (!updateResult){
            throw new ApiException(ApiErrorCode.CODE_02.getCode(),"更新会员信息失败");
        }

        SmcRecommendCodeModel codeModel = getRecommendCode(responseBody.getDistributorId(), responseBody.getPromoterId());
        responseBody.setRecommendCode(codeModel.getRecommendCode());
        responseBody.setOverseasRecommendCode(codeModel.getOverseasRecommendCode());

        SmcSuperiorModel superiorModel = getSuperiorName(promoter, shopMember.getReferralCode());
        if (superiorModel != null) {
            responseBody.setSuperiorName(superiorModel.getName());
            responseBody.setSuperiorType(superiorModel.getType());
        }

        responseBody.setMemberId(shopMember.getId());
        responseBody.setAreaCode(shopMember.getAreaCode());
        responseBody.setPhone(shopMember.getPhone());
        responseBody.setPhoto(shopMember.getIcon());
        responseBody.setAreaCode(shopMember.getAreaCode());
        responseBody.setUserName(shopMember.getUsername());
        if(shopMember.getBirthday() != null){
            responseBody.setBirthday(DateFormatUtils.format(shopMember.getBirthday(), "yyyy-MM-dd"));
        }
        responseBody.setGender(shopMember.getGender());
        Collection<String> tokenKeys = systemCacheManager.keys(Constants.SMC_LOGIN_TOKEN_KEY+requestBody.getAreaCode()+requestBody.getPhone());
        if (tokenKeys.size() > 0) {
            for (String tokenKey : tokenKeys) {
                tokenService.delLoginSmc(systemCacheManager.getCacheObject(tokenKey));
            }
        }
        responseBody.setToken(createToken(shopMember));

        SmcCommissionModel commission = commissionApiTools.getCommission(shopMember.getId());
        if (commission != null){
            responseBody.setFrozenBalance(commission.getFrozenBalance());
            responseBody.setAvailableBalance(commission.getAvailableBalance());
        }

        //调用中心服务器的同步方法，修改Token信息
        handleModifyDeviceToken(shopMember);
    }

    public SmcSuperiorModel getSuperior(String areaCode, String phone){
        ShopMember shopMember = smcMemberService.getMember(areaCode,phone);
        if(shopMember != null){
            ShopPromoter promoter = smcPromoterService.getById(shopMember.getPromoterId());
            if(promoter != null && promoter.getStatus().equals(1)){
                return getSuperiorName(promoter, shopMember.getReferralCode());
            }else {
                return getSuperiorName(null, shopMember.getReferralCode());
            }
        }
        return null;
    }


    private SmcSuperiorModel getSuperiorName(ShopPromoter promoter, String referralCode){
        //销售员上级分销商、加盟商
        if(promoter != null){
            ShopDistributor shopDistributor = smcDistributorService.getById(promoter.getDistributorId());
            return getSuperiorName(shopDistributor);
        }else if(StringUtils.isNotEmpty(referralCode)){
            //销售员拓展的，上级就是销售员上级
            if(referralCode.length() > 6){
                ShopPromoter rPromoter =  smcPromoterService.getPromoterByCode(referralCode);
                if(rPromoter != null) {
                    ShopDistributor shopDistributor = smcDistributorService.getById(rPromoter.getDistributorId());
                    return getSuperiorName(shopDistributor);
                }
            }else {//分销商拓展的
                ShopDistributor shopDistributor = smcDistributorService.getByCode(referralCode);
                return getSuperiorName(shopDistributor);
            }
        }
        return null;
    }

    private SmcSuperiorModel getSuperiorName(ShopDistributor shopDistributor){
        SmcSuperiorModel model;
        ShopFranchisee shopFranchisee = smcFranchiseeService.getByMemberId(shopDistributor.getMemberId());
        if(shopFranchisee != null && DeleteStatus.N.getCode().equals(shopFranchisee.getDeleteStatus())
                && FranchiseeAuditStatusEnum.EXAMINATION_PASSED.getCode().equals(shopFranchisee.getAuditStatus())
                && shopFranchisee.getStatus().equals(1)) {
            model = new SmcSuperiorModel();
            model.setName(shopFranchisee.getName());
            model.setType(2);
        }else {
            model = new SmcSuperiorModel();
            model.setName(shopDistributor.getName());
            model.setType(1);
        }
        return model;
    }

    private boolean getFranchiseeAndDistributor(Long distributorId, LoginResponseBody responseBody){
        boolean result = false;
        if(distributorId != null){
            ShopDistributor shopDistributor = smcDistributorService.getById(distributorId);
            if(shopDistributor != null){
                if(DistributorStatus.APPROVED.getCode().equals(shopDistributor.getAuditStatus()) ){
                    if(shopDistributor.getStatus().equals("1")){
                        responseBody.setDistributorId(shopDistributor.getId());
                        responseBody.setDistributorName(shopDistributor.getName());
                        result = true;
                    }else {
                        throw new ApiException(ApiErrorCode.CODE_02.getCode(),"分销商已被禁用，请联系管理员");
                    }
                }else {
                    throw new ApiException(ApiErrorCode.CODE_02.getCode(),"分销商未审批，请联系管理员");
                }

                ShopFranchisee shopFranchisee = smcFranchiseeService.getByMemberId(shopDistributor.getMemberId());
                if(shopFranchisee != null && DeleteStatus.N.getCode().equals(shopFranchisee.getDeleteStatus())){
                    if(FranchiseeAuditStatusEnum.EXAMINATION_PASSED.getCode().equals(shopFranchisee.getAuditStatus()) ){
                        if(shopFranchisee.getStatus().equals(1)){
                            responseBody.setFranchiseeId(shopFranchisee.getId());
                            responseBody.setFranchiseeLevel(shopFranchisee.getType());
                            responseBody.setFranchiseeName(shopFranchisee.getName());
                        }
                    }
                }
            }else {
                throw new ApiException(ApiErrorCode.CODE_02.getCode(),"分销商不存在，请联系管理员");
            }
        }

        return result;
    }

    public String createToken(ShopMember shopMember){
        LoginUser loginUser = new LoginUser();
        SmcUserModel model = new SmcUserModel();
        //保存数据到model
        model.setId(shopMember.getId());
        model.setAreaCode(shopMember.getAreaCode());
        model.setPhone(shopMember.getPhone());
        model.setUserName(shopMember.getUsername());
        model.setPassword(shopMember.getPassword());
        loginUser.setSmcMemberModel(model);
        return tokenService.smcCreateToken(loginUser);
    }

    public SmcRecommendCodeModel getRecommendCode(Long distributorId, String promoterId){
        SmcRecommendCodeModel recommendCodeModel = new SmcRecommendCodeModel();
        if(StringUtils.isNotEmpty(promoterId)){
            ShopPromoter promoter = smcPromoterService.getById(promoterId);
            if(promoter != null && promoter.getStatus().equals(1)) {
                recommendCodeModel.setRecommendCode(promoter.getPromotionCode());
            }
        }else if(distributorId != null){
            ShopDistributor shopDistributor = smcDistributorService.getById(distributorId);
            if(shopDistributor != null && DistributorStatus.APPROVED.getCode().equals(shopDistributor.getAuditStatus()) && shopDistributor.getStatus().equals("1")){
                recommendCodeModel.setRecommendCode(shopDistributor.getDistributorCode());
            }
        }
        return recommendCodeModel;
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
        if(StringUtils.isEmpty(requestBody.getAreaCode())){
            throw new ApiException(ApiErrorCode.CODE_02.getCode(),"请输入区号");
        }
        if(StringUtils.isEmpty(requestBody.getPhone())){
            throw new ApiException(ApiErrorCode.CODE_02.getCode(),"请输入手机号码");
        }
    }

    public void setSendLoginVerificationCodeResponseBody(SendLoginVerificationCodeResponseBody responseBody, SendLoginVerificationCodeRequestBody requestBody) {
        String phone = requestBody.getPhone();
        ShopMember shopMember = smcMemberService.getMember(requestBody.getAreaCode(),requestBody.getPhone());
        if(shopMember == null){
            throw new ApiException(ApiErrorCode.CODE_02.getCode(),"该手机号码未注册");
        }
        boolean result = false;
        if(shopMember.getDistributorId() != null){
            ShopDistributor shopDistributor = smcDistributorService.getById(shopMember.getDistributorId());
            if(shopDistributor != null) {
                if (DistributorStatus.APPROVED.getCode().equals(shopDistributor.getAuditStatus())) {
                    if (shopDistributor.getStatus().equals("1")) {
                        result = true;
                    }
                }
            }
        }
        if(!result && shopMember.getPromoterId() != null) {
            ShopPromoter promoter = smcPromoterService.getById(shopMember.getPromoterId());
            if (promoter != null && promoter.getStatus().equals(1)) {
                result = true;
            }
        }
        if(!result){
            throw new ApiException(ApiErrorCode.CODE_02.getCode(),"该用戶不是加盟商/分销商/销售员，无法发送");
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

    private boolean sendMessage(SendLoginVerificationCodeRequestBody requestBody, String phone) {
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
        if(requestBody.getAreaCode() == null){
            throw new ApiException(ApiErrorCode.CODE_02.getCode(),"区号不能为空");
        }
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
        ShopMember shopMember = smcMemberService.getMember(requestBody.getAreaCode(), phone);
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
        String key = sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.SMC_ENCRYPT_KEY);
        String password = "";
        if (StringUtils.isNotEmpty(requestBody.getPassword())) {
            try {
                password = AESUtils.aesDecodeStr(requestBody.getPassword(), key);
            } catch (Exception e) {
                throw new ApiException(ApiErrorCode.CODE_02.getCode(),"提交失败，请重新提交");
            }
        }

        if(SecurityUtils.matchesPassword(password,shopMember.getPassword())){
            throw new ApiException(ApiErrorCode.CODE_02.getCode(),"新密码不能和原密码相同");
        }
        //6.保存密码
        boolean re = smcMemberService.forgetPassword(shopMember,SecurityUtils.encryptPassword(password));
        if(!re){
            throw new ApiException(ApiErrorCode.CODE_02.getCode(),"提交失败，请重新提交");
        }

        //调用中心方法
        handleModifyMemberInfo(shopMember);
    }

    @Transactional(rollbackFor = Exception.class)
    public void changPassword(String oldPwd, String newPwd, Long memberId){
        //判断旧密码是否输入正确
        ShopMember shopMember = userService.getById(memberId);
        String key = sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.SMC_ENCRYPT_KEY);
        String password = "";
        String newPassword = "";
        if (StringUtils.isNotEmpty(oldPwd)) {
            try {
                password = AESUtils.aesDecodeStr(oldPwd, key);
                newPassword = AESUtils.aesDecodeStr(newPwd, key);
            } catch (Exception e) {
                throw new ApiException(ApiErrorCode.CODE_02.getCode(),"系统错误，无法更新密码，请联系管理员");
            }
        }
        if(shopMember.getPassword() != null && (!SecurityUtils.matchesPassword(password,shopMember.getPassword()))){
            throw new ApiException(ApiErrorCode.CODE_02.getCode(),"旧密码错误，请重新输入");
        }
        //4.将新密码更新到数据库
        shopMember.setPassword(SecurityUtils.encryptPassword(newPassword));
        userService.updateById(shopMember);

        //调用中心方法
        handleModifyMemberInfo(shopMember);
    }

    @Transactional(rollbackFor = Exception.class)
    public void handleSmsLogin(LoginResponseBody responseBody, SmsLoginRequestBody requestBody){
        //1. 检查参数
        if(requestBody.getAreaCode() == null){
            throw new ApiException(ApiErrorCode.CODE_02.getCode(),"区号不能为空");
        }
        if(requestBody.getPhone() == null){
            throw new ApiException(ApiErrorCode.CODE_02.getCode(),"手机号码不能为空");
        }
        if(requestBody.getSmsCode() == null){
            throw new ApiException(ApiErrorCode.CODE_02.getCode(),"验证码不能为空");
        }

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
        ShopMember shopMember = smcMemberService.getMember(requestBody.getAreaCode(), requestBody.getPhone());
        if(shopMember == null){
            throw new ApiException(ApiErrorCode.CODE_02.getCode(),"手机号码未注册");
        }
        if (shopMember.getStatus() == 0){
            throw new ApiException(ApiErrorCode.CODE_02.getCode(),"会员已被禁用，请联系管理员");
        }

        //6.将验证通过的商户信息装进LoginUser,生成token返回给前端
        ShopPromoter promoter = null;
        boolean result = getFranchiseeAndDistributor(shopMember.getDistributorId(), responseBody);
        if(!result && StringUtils.isNotEmpty(shopMember.getPromoterId())){//不是分销商和加盟商时，再检查是否为销售员
            promoter = smcPromoterService.getById(shopMember.getPromoterId());
            if(promoter != null && promoter.getStatus().equals(1)){
                responseBody.setPromoterId(promoter.getId());
                result = getFranchiseeAndDistributor(promoter.getDistributorId(), responseBody);
            }
        }
        if(!result){
            throw new ApiException(ApiErrorCode.CODE_02.getCode(),"只有加盟商/分销商/销售员身份才可以登录");
        }

        shopMember.setDeviceToken(requestBody.getDeviceToken());
        shopMember.setDeviceType(requestBody.getDeviceType());
        shopMember.setIsGooglePlay(requestBody.getIsGooglePlay());
        boolean updateResult = smcMemberService.updateById(shopMember);
        if (!updateResult){
            throw new ApiException(ApiErrorCode.CODE_02.getCode(),"更新会员信息失败");
        }

        SmcRecommendCodeModel codeModel = getRecommendCode(responseBody.getDistributorId(), responseBody.getPromoterId());
        responseBody.setRecommendCode(codeModel.getRecommendCode());
        responseBody.setOverseasRecommendCode(codeModel.getOverseasRecommendCode());
        responseBody.setMemberId(shopMember.getId());
        responseBody.setAreaCode(shopMember.getAreaCode());
        responseBody.setPhone(shopMember.getPhone());
        responseBody.setPhoto(shopMember.getIcon());
        if(shopMember.getBirthday() != null){
            responseBody.setBirthday(DateFormatUtils.format(shopMember.getBirthday(), "yyyy-MM-dd"));
        }
        responseBody.setGender(shopMember.getGender());
        responseBody.setAreaCode(shopMember.getAreaCode());
        responseBody.setUserName(shopMember.getUsername());

        Collection<String> tokenKeys = systemCacheManager.keys(Constants.SMC_LOGIN_TOKEN_KEY+requestBody.getAreaCode()+requestBody.getPhone());
        if (tokenKeys.size() > 0) {
            for (String tokenKey : tokenKeys) {
                tokenService.delLoginSmc(systemCacheManager.getCacheObject(tokenKey));
            }
        }
        responseBody.setToken(createToken(shopMember));

        SmcCommissionModel commission = commissionApiTools.getCommission(shopMember.getId());
        if (commission != null){
            responseBody.setFrozenBalance(commission.getFrozenBalance());
            responseBody.setAvailableBalance(commission.getAvailableBalance());
        }

        SmcSuperiorModel superiorModel = getSuperiorName(promoter, shopMember.getReferralCode());
        if (superiorModel != null) {
            responseBody.setSuperiorName(superiorModel.getName());
            responseBody.setSuperiorType(superiorModel.getType());
        }

        //调用中心服务器的同步方法，修改Token信息
        handleModifyDeviceToken(shopMember);
    }


    /**
     * 修改头像
     */
    public void handleModifyIcon(ModifyIconResponseBody responseBody, MultipartFile file, HttpServletRequest request) throws Exception {
        // 1. 检查用户是否登录
        super.getLoginUser(request);
        //2. 校验数据是否正确
        this.checkModifyIcon(file);
        //3. 处理返回数据
        this.setModifyIconResponseBody(responseBody,file);
    }

    public void checkModifyIcon(MultipartFile file) {
        if(file == null){
            throw new ApiException(ApiErrorCode.CODE_02.getCode(),"上传文件不能为空");
        }
    }

    public void setModifyIconResponseBody(ModifyIconResponseBody responseBody, MultipartFile file) throws Exception {
        //4.将文件上传到服务器，再将相对路径存进数据库
        String fileNew = FileUploadUtils.upload(RuoYiConfig.getProfile(), file).replace("//","/");
        responseBody.setPic(fileNew);
    }


    /**
     * 修改用户信息
     */
    @Transactional(rollbackFor = Exception.class)
    public void handleModifyMember(SmcModifyProfileRequestBody requestBody, HttpServletRequest request, Long memberId) throws Exception {
        // 1. 检查用户是否登录
        super.getLoginUser(request);
        //3. 处理返回数据
        this.setModifyMemberResponseBody(requestBody, memberId);
    }

    public void setModifyMemberResponseBody(SmcModifyProfileRequestBody requestBody, Long memberId) throws Exception {
        ShopMember shopMember = smcMemberService.getById(memberId);

        if(StringUtils.isNotEmpty(requestBody.getBirthday())){
            shopMember.setBirthday(DateUtils.parseDate(requestBody.getBirthday(),"yyyy-MM-dd"));
        }
        if(requestBody.getGender() != null){
            shopMember.setGender(requestBody.getGender());
        }
        if(StringUtils.isNotEmpty(requestBody.getUsername())){
            shopMember.setUsername(requestBody.getUsername());
        }
        if (StringUtils.isNotEmpty(requestBody.getIcon())) {
            shopMember.setIcon(requestBody.getIcon());
        }
        smcMemberService.updateById(shopMember);

        //调用中心方法
        handleModifyMemberInfo(shopMember);
    }

    public void logout(String areaCode, String phone){
        Collection<String> tokenKeys = systemCacheManager.keys(Constants.SMC_LOGIN_TOKEN_KEY+areaCode+phone);
        if (tokenKeys.size() > 0) {
            for (String tokenKey : tokenKeys) {
                tokenService.delLoginSmc(systemCacheManager.getCacheObject(tokenKey));
            }
        }
        ShopMember shopMember = smcMemberService.getMember(areaCode, phone);
        if(shopMember == null){
            throw new ApiException(ApiErrorCode.CODE_02.getCode(),"会员不存在");
        }
        shopMember.setDeviceToken("");
        boolean updateResult = smcMemberService.updateById(shopMember);
        if (!updateResult){
            throw new ApiException(ApiErrorCode.CODE_02.getCode(),"更新会员信息失败");
        }
    }

    ////调用中心服务器的同步方法，修改用户信息
    private void handleModifyMemberInfo(ShopMember shopMember){
        if(!Objects.equals(this.platformType, Constants.CENTER_ABBREVIATION)){
            ErpPlatform platformCenter = erpPlatformService.getByTips(Constants.CENTER_ABBREVIATION);
            ErpPlatform currentPlatform = erpPlatformService.getByTips(platformType);
            ForeignModifyMemberRequestBody body = new ForeignModifyMemberRequestBody();
            BeanUtils.copyProperties(shopMember,body);
            if(shopMember.getBirthday() != null) {
                body.setBirthday(DateFormatUtils.format(shopMember.getBirthday(), "yyyy-MM-dd"));
            }
            String resp = foreignPostTools.postToCenter(platformCenter.getApiUrl()+"/shop-foreign/member/modify", currentPlatform.getId(), platformCenter.getApiKey(), body);
            ApiResponse<ForeignResponseBody> apiResponse = JSON.parseObject(resp, new TypeReference<ApiResponse<ForeignResponseBody>>(){});
            if(!apiResponse.getHead().getCode().equals(ApiErrorCode.CODE_00.getCode())){
                throw new ApiException(ApiErrorCode.CODE_01.getCode(), "中心服务器处理数据失败");
            }
        } else {
            //如果是中心，直接插入中心数据库
            List<ErpPlatform> list = erpPlatformService.list();
            for(int i = 0; i <= list.size() - 1; i++){
                ErpPlatform platform = list.get(i);
                if(!platform.getAbbreviation().equals(Constants.CENTER_ABBREVIATION)){
                    ErpSyncData erpSyncData = new ErpSyncData();
                    erpSyncData.setChangeTime(new Date());
                    erpSyncData.setSyncType(ForeignSyncTypeEnum.EDIT_MEMBER.getCode());
                    erpSyncData.setPlatformId(platform.getId());
                    erpSyncData.setStatus(0);
                    erpSyncData.setSyncDataId(shopMember.getId());
                    erpSyncDataService.save(erpSyncData);
                }
            }
        }
    }

    ////调用中心服务器的同步方法，修改Token信息
    private void handleModifyDeviceToken(ShopMember shopMember){
        if(!Objects.equals(this.platformType, Constants.CENTER_ABBREVIATION)){
            ErpPlatform platformCenter = erpPlatformService.getByTips(Constants.CENTER_ABBREVIATION);
            ErpPlatform currentPlatform = erpPlatformService.getByTips(platformType);
            ForeignSyncDeviceTokenRequestBody body = new ForeignSyncDeviceTokenRequestBody();
            body.setPhone(shopMember.getPhone());
            body.setAreaCode(shopMember.getAreaCode());
            body.setDeviceToken(shopMember.getDeviceToken());
            body.setIsGooglePlay(shopMember.getIsGooglePlay());
            String resp = foreignPostTools.postToCenter(platformCenter.getApiUrl()+"/shop-foreign/member/syncDeviceToken", currentPlatform.getId(), platformCenter.getApiKey(), body);
            ApiResponse<ForeignResponseBody> apiResponse = JSON.parseObject(resp, new TypeReference<ApiResponse<ForeignResponseBody>>(){});
            if(!apiResponse.getHead().getCode().equals(ApiErrorCode.CODE_00.getCode())){
                throw new ApiException(ApiErrorCode.CODE_01.getCode(), "中心服务器处理数据失败");
            }
        } else {
            //如果是中心，直接插入中心数据库
            List<ErpPlatform> list = erpPlatformService.list();
            for(int i = 0; i <= list.size() - 1; i++){
                ErpPlatform platform = list.get(i);
                if(!platform.getAbbreviation().equals(Constants.CENTER_ABBREVIATION)){
                    ErpSyncData erpSyncData = new ErpSyncData();
                    erpSyncData.setChangeTime(new Date());
                    erpSyncData.setSyncType(ForeignSyncTypeEnum.MODIFY_DEVICE_TOKEN.getCode());
                    erpSyncData.setPlatformId(platform.getId());
                    erpSyncData.setStatus(0);
                    erpSyncData.setSyncDataId(shopMember.getId());
                    erpSyncDataService.save(erpSyncData);
                }
            }
        }
    }

    public void logoff(String areaCode, String phone){
        Collection<String> tokenKeys = systemCacheManager.keys(Constants.SMC_LOGIN_TOKEN_KEY+areaCode+phone);
        if (tokenKeys.size() > 0) {
            for (String tokenKey : tokenKeys) {
                tokenService.delLoginSmc(systemCacheManager.getCacheObject(tokenKey));
            }
        }
        ShopMember shopMember = smcMemberService.getMember(areaCode, phone);
        if(shopMember == null){
            throw new ApiException(ApiErrorCode.CODE_02.getCode(),"会员不存在");
        }
        shopMember.setDeviceToken("");
        shopMember.setStatus(0);
        boolean updateResult = smcMemberService.updateById(shopMember);
        if (!updateResult){
            throw new ApiException(ApiErrorCode.CODE_02.getCode(),"注销失败");
        }
    }


    /**
     * iOS申请加入
     */
    public void handleApplyJoin(ApplyJoinResponseBody responseBody, ApplyJoinRequestBody requestBody) throws Exception {
        //1. 校验数据是否正确
        this.checkApplyJoin(requestBody);
        //2. 处理返回数据
        this.setApplyJoinResponseBody(responseBody,requestBody);
    }

    private void checkApplyJoin(ApplyJoinRequestBody requestBody) {
        if(requestBody.getName() == null){
            throw new ApiException(ApiErrorCode.CODE_02.getCode(),"单位名称不能为空");
        }
        if(requestBody.getContactsPerson() == null){
            throw new ApiException(ApiErrorCode.CODE_02.getCode(),"联系人不能为空");
        }
        if(requestBody.getContactsPhone() == null){
            throw new ApiException(ApiErrorCode.CODE_02.getCode(),"联系电话不能为空");
        }
    }

    private synchronized void setApplyJoinResponseBody(ApplyJoinResponseBody responseBody, ApplyJoinRequestBody requestBody) {
        LambdaQueryWrapper<ShopDistributorApply> lqw = new LambdaQueryWrapper<>();
        lqw.eq(ShopDistributorApply::getContactsPhone, requestBody.getContactsPhone());

        //验证数据库是否存在
        ShopDistributorApply shopDistributorApply = distributeApplyService.getOne(lqw);
        if(shopDistributorApply != null){
            responseBody.setAuditStatus(shopDistributorApply.getAuditStatus());
        } else {
            ShopDistributorApply distributorApply = new ShopDistributorApply();
            distributorApply.setDistributorType(requestBody.getDistributeType());
            distributorApply.setName(requestBody.getName());
            distributorApply.setContactsPerson(requestBody.getContactsPerson());
            distributorApply.setContactsPhone(requestBody.getContactsPhone());
            distributorApply.setEmail(requestBody.getEmail());
            distributorApply.setCreateTime(new Date());
            distributorApply.setAuditStatus(0);

            distributeApplyService.save(distributorApply);
            responseBody.setAuditStatus(0);
        }
    }
}
