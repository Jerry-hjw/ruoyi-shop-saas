package com.ruoyi.smc.api.tools;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.ruoyi.common.constant.Constants;
import com.ruoyi.common.constant.SystemConfigConstant;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.DistributorStatus;
import com.ruoyi.common.enums.ForeignSyncTypeEnum;
import com.ruoyi.common.utils.VerifyCodeUtils;
import com.ruoyi.common.utils.sms.SendSmsUtils;
import com.ruoyi.common.utils.uuid.IdUtils;
import com.ruoyi.erp.service.IErpPlatformService;
import com.ruoyi.erp.service.IErpSyncDataService;
import com.ruoyi.erp.tools.ForeignPostTools;
import com.ruoyi.model.api.v1.request.body.foreign.ForeignEditPromoterRequestBody;
import com.ruoyi.model.api.v1.request.body.foreign.ForeignSavePromoterRequestBody;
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
import com.ruoyi.shop.domain.ShopDistributor;
import com.ruoyi.shop.domain.ShopFranchisee;
import com.ruoyi.shop.domain.ShopMember;
import com.ruoyi.shop.domain.ShopPromoter;
import com.ruoyi.shop.model.common.SmsCodeModel;
import com.ruoyi.smc.model.SmcRealUserModel;
import com.ruoyi.smc.service.ISmcDistributorService;
import com.ruoyi.smc.service.ISmcPromoterService;
import org.apache.commons.lang3.RandomStringUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.text.MessageFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Objects;

@Component
public class SmcPromoterApiTools extends SmcBaseTools{


    @Value("${common.platformType:HK}")
    private String platformType;
    @Autowired
    private ISmcPromoterService promoterService;
    @Autowired
    private ISmcDistributorService distributorService;

    @Autowired
    private IErpPlatformService erpPlatformService;
    @Autowired
    private ForeignPostTools foreignPostTools;
    @Autowired
    private IErpSyncDataService erpSyncDataService;


    public TableDataInfo getPromoterList(Long distributorId,String searchValue, Integer pageIndex, Integer pageSize){
        return promoterService.getPromoterList(distributorId, searchValue, pageIndex, pageSize);
    }

    public TableDataInfo getStatisticsList(Long distributorId, String startTime, String endTime, String searchValue, Boolean isSortByPriceDesc, Boolean isSortByCommissionDesc, Integer pageIndex, Integer pageSize) throws ParseException {
        Date start = null;
        Date end = null;
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd hh:mm:ss");
        if(StringUtils.isNotEmpty(startTime)){
            start = sdf.parse(startTime + " 00:00:00");
        }
        if(StringUtils.isNotEmpty(endTime)){
            end = sdf.parse(endTime + " 23:59:59");
        }

        return promoterService.getPromoterStatisticsList(distributorId, start, end, searchValue, isSortByPriceDesc, isSortByCommissionDesc, pageIndex, pageSize);
    }

    public void sendVerificationCode(Long distributorId, String areaCode, String phone){
        if(StringUtils.isEmpty(areaCode)){
            throw new ApiException(ApiErrorCode.CODE_02.getCode(),"区号不能为空");
        }
        if(StringUtils.isEmpty(phone)){
            throw new ApiException(ApiErrorCode.CODE_02.getCode(),"请输入手机号码");
        }
        ShopMember shopMember = smcMemberService.getMember(areaCode, phone);
        if(shopMember == null){
            throw new ApiException(ApiErrorCode.CODE_02.getCode(),"该手机号码未注册");
        }
        if(!shopMember.getStatus().equals(1)){
            throw new ApiException(ApiErrorCode.CODE_02.getCode(),"该会员已被禁用");
        }

        //检查身份
        checkIsDistributor(shopMember);
        checkIsExist(shopMember.getId(), distributorId);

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
        boolean isSendSms = Boolean.parseBoolean(sysConfigService.getConfigValueByConfigKey(SystemConfigConstant.SMS_IS_SEND_SMS));
        boolean isSuccess = true;
        // 生成短信码
        String smsCode = isSendSms ? RandomStringUtils.randomNumeric(6) : "123456";
        //讲验证码放进缓存
        SmsCodeModel smsCodeModel = new SmsCodeModel();
        smsCodeModel.setSmsCode(smsCode);
        smsCodeModel.setSendTime(new Date());
        smsCodeModel.setType(SendSmsCodeType.PROMOTER.getCode());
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
        if(!isSuccess){
            throw new ApiException(ApiErrorCode.CODE_02.getCode(),"发送短信验证码失败");
        }
    }

    private void checkIsDistributor(ShopMember shopMember){
        if(shopMember.getFranchiseeId() != null) {
            ShopFranchisee shopFranchisee = smcFranchiseeService.getById(shopMember.getFranchiseeId());
            if(shopFranchisee != null && DeleteStatus.N.getCode().equals(shopFranchisee.getDeleteStatus())) {
                if(FranchiseeAuditStatusEnum.EXAMINATION_PASSED.getCode().equals(shopFranchisee.getAuditStatus()) ){
                    if (shopFranchisee.getStatus().equals(1)) {
                        throw new ApiException(ApiErrorCode.CODE_02.getCode(),"该会员为加盟商，无法添加为销售员");
                    }
                }
            }
        }

        if(shopMember.getDistributorId() != null){
            ShopDistributor shopDistributor = smcDistributorService.getById(shopMember.getDistributorId());
            if(shopDistributor != null) {
                if (DistributorStatus.APPROVED.getCode().equals(shopDistributor.getAuditStatus())) {
                    if (shopDistributor.getStatus().equals("1")) {
                        throw new ApiException(ApiErrorCode.CODE_02.getCode(),"该会员为分销商，无法添加为销售员");
                    }
                }
            }
        }
    }

    private void checkIsExist(Long memberId, Long distributorId){
        ShopPromoter promoter = promoterService.getPromoter(memberId, distributorId);
        if(promoter != null) {
            throw new ApiException(ApiErrorCode.CODE_02.getCode(),"你已添加过该销售员");
        }

        promoter = promoterService.getEnablePromoter(memberId);
        if(promoter != null){
            throw new ApiException(ApiErrorCode.CODE_02.getCode(),"该会员已成为其他分销商的销售员");
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public void addPromoter(String areaCode, String phone, String smsCode, String name, SmcRealUserModel user){
        if(StringUtils.isEmpty(areaCode)){
            throw new ApiException(ApiErrorCode.CODE_02.getCode(),"区号不能为空");
        }
        if(StringUtils.isEmpty(phone)){
            throw new ApiException(ApiErrorCode.CODE_02.getCode(),"请输入手机号码");
        }
        if(StringUtils.isEmpty(smsCode)){
            throw new ApiException(ApiErrorCode.CODE_02.getCode(),"请输入验证码");
        }
        if(StringUtils.isEmpty(name)){
            throw new ApiException(ApiErrorCode.CODE_02.getCode(),"请输入姓名");
        }

        ShopMember shopMember = smcMemberService.getMember(areaCode, phone);
        if(shopMember == null){
            throw new ApiException(ApiErrorCode.CODE_02.getCode(),"该手机号码未注册");
        }
        if(!shopMember.getStatus().equals(1)){
            throw new ApiException(ApiErrorCode.CODE_02.getCode(),"该会员已被禁用");
        }

        //检查身份
        checkIsDistributor(shopMember);
        checkIsExist(shopMember.getId(), user.getDistributorId());

        if(StringUtils.isNotEmpty(shopMember.getReferralCode())){
            if(shopMember.getReferralCode().length() <= 6) {
                ShopDistributor distributor = distributorService.getById(user.getDistributorId());
                if (!shopMember.getReferralCode().equals(distributor.getDistributorCode())) {
                    throw new ApiException(ApiErrorCode.CODE_02.getCode(),"该会员已被其他分销商绑定，请联系管理员解绑分销商或注册新会员再进行绑定");
                }
            }else{
                boolean isExist = promoterService.checkIsInDistributor(user.getDistributorId(), shopMember.getReferralCode());
                if(!isExist){
                    throw new ApiException(ApiErrorCode.CODE_02.getCode(),"该会员已被其他分销商绑定，请联系管理员解绑分销商或注册新会员再进行绑定");
                }
            }
        }

        //4.验证验证码是否正确
        SmsCodeModel smsCodeModel = systemCacheManager.getCacheObject(areaCode + phone);
        if(smsCodeModel ==null){
            throw new ApiException(ApiErrorCode.CODE_02.getCode(),"验证码已过期，请重新点击发送");
        }
        if(!smsCodeModel.getSmsCode().equals(smsCode)){
            throw new ApiException(ApiErrorCode.CODE_02.getCode(),"验证码不正确");
        }
        if(!smsCodeModel.getType().equals(SendSmsCodeType.PROMOTER.getCode())){
            throw new ApiException(ApiErrorCode.CODE_02.getCode(),"验证码已过期");
        }
        //5.验证验证码是否过期
        Date sendTime = smsCodeModel.getSendTime();
        int validateMin = 30;
        String validateMinStr = sysConfigService.selectConfigByKey(SystemConfigConstant.SMS_CODE_VALIDATE_TIME);
        if(StringUtils.isNotEmpty(validateMinStr)){
            validateMin = Integer.parseInt(validateMinStr);
        }
        if(DateUtils.addSeconds(sendTime,validateMin).compareTo(new Date()) < 0){
            throw new ApiException(ApiErrorCode.CODE_02.getCode(),"验证码已过期，请重新点击发送");
        }

        String uuid = IdUtils.fastSimpleUUID();
        String promotionCode = "A"+VerifyCodeUtils.generateVerifyCode(6);
        if(!promoterService.insertPromoter(uuid, shopMember.getId(), user.getDistributorId(),promotionCode, name)){
            throw new ApiException(ApiErrorCode.CODE_02.getCode(),"添加销售员失败");
        }
        shopMember.setPromoterId(uuid);
        shopMember.setReferralCode(user.getDistributorCode());
        shopMember.setBelongPromoterId("");
        if(!smcMemberService.updateById(shopMember)){
            throw new ApiException(ApiErrorCode.CODE_02.getCode(),"会员信息更新失败");
        }

        //调用中心服务器的同步方法，保存销售员
        handleSavePromoter(shopMember.getId(), uuid, name, shopMember.getPhone(), shopMember.getAreaCode(),  promotionCode, user);
    }

    @Transactional(rollbackFor = Exception.class)
    public void changePromoterStatus(Long distributorId,String distributorCode, String promoterId, Integer status){
        ShopPromoter promoter = promoterService.getById(promoterId);
        if(promoter == null){
            throw new ApiException(ApiErrorCode.CODE_02.getCode(),"不存在该销售员");
        }
        ShopMember shopMember = smcMemberService.getById(promoter.getMemberId());
        if(shopMember == null){
            throw new ApiException(ApiErrorCode.CODE_02.getCode(),"不存在该用户");
        }
        if(!shopMember.getStatus().equals(1)){
            throw new ApiException(ApiErrorCode.CODE_02.getCode(),"该会员已被禁用");
        }
        //同时只能存在一个启用状态的促销员
        if (status.equals(1)){
            checkIsDistributor(shopMember);

            ShopPromoter otherPromoter = promoterService.getEnablePromoter(promoter.getMemberId());
            if(otherPromoter != null && !otherPromoter.getDistributorId().equals(distributorId)){
                throw new ApiException(ApiErrorCode.CODE_02.getCode(),"该会员已成为其他分销商的销售员, 无法启用");
            }

            if(StringUtils.isNotEmpty(shopMember.getReferralCode())){
                if(shopMember.getReferralCode().length() <= 6) {
                    ShopDistributor distributor = distributorService.getById(distributorId);
                    if (!shopMember.getReferralCode().equals(distributor.getDistributorCode())) {
                        throw new ApiException(ApiErrorCode.CODE_02.getCode(),"该会员已被其他分销商绑定，请联系管理员解绑分销商或注册新会员再进行绑定");
                    }
                }
            }
        }

        if (!promoterService.updateById(promoterId, status)){
            throw new ApiException(ApiErrorCode.CODE_02.getCode(),"更改销售员状态失败");
        }

        if(status.equals(1)){
            shopMember.setPromoterId(promoterId);
            shopMember.setReferralCode(distributorCode);
            shopMember.setBelongPromoterId("");
            if(!smcMemberService.updateById(shopMember)){
                throw new ApiException(ApiErrorCode.CODE_02.getCode(),"会员信息更新失败");
            }
        }

        ////调用中心服务器的同步方法，修改销售员状态
        handleChangePromoterStatus(shopMember, promoter.getId(), status);
    }


    ////调用中心服务器的同步方法，保存销售员
    private void handleSavePromoter(Long promoterMemberId, String uuid, String name, String promoterPhone, String promoterAreaCode, String promotionCode, SmcRealUserModel user){
        if(!Objects.equals(this.platformType, Constants.CENTER_ABBREVIATION)){
            ShopMember distributorMember = smcMemberService.getById(user.getId());
            ErpPlatform platformCenter = erpPlatformService.getByTips(Constants.CENTER_ABBREVIATION);
            ErpPlatform currentPlatform = erpPlatformService.getByTips(platformType);
            ForeignSavePromoterRequestBody body = new ForeignSavePromoterRequestBody();
            body.setPromoterPhone(promoterPhone);
            body.setPromoterAreaCode(promoterAreaCode);
            body.setDistributorPhone(distributorMember.getPhone());
            body.setDistributorAreaCode(distributorMember.getAreaCode());
            body.setUuid(uuid);
            body.setName(name);
            body.setPromotionCode(promotionCode);
            String resp = foreignPostTools.postToCenter(platformCenter.getApiUrl()+"/shop-foreign/promoter/save", currentPlatform.getId(), platformCenter.getApiKey(), body);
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
                    erpSyncData.setSyncType(ForeignSyncTypeEnum.SAVE_PROMOTER.getCode());
                    erpSyncData.setPlatformId(platform.getId());
                    erpSyncData.setStatus(0);
                    erpSyncData.setSyncDataId(promoterMemberId);
                    erpSyncDataService.save(erpSyncData);
                }
            }
        }
    }

    ////调用中心服务器的同步方法，修改销售员状态
    private void handleChangePromoterStatus(ShopMember shopMember, String uuid, Integer status){
        if(!Objects.equals(this.platformType, Constants.CENTER_ABBREVIATION)){
            ErpPlatform platformCenter = erpPlatformService.getByTips(Constants.CENTER_ABBREVIATION);
            ErpPlatform currentPlatform = erpPlatformService.getByTips(platformType);
            ForeignEditPromoterRequestBody body = new ForeignEditPromoterRequestBody();
            body.setUuid(uuid);
            body.setStatus(status);
            String resp = foreignPostTools.postToCenter(platformCenter.getApiUrl()+"/shop-foreign/promoter/changeStatus", currentPlatform.getId(), platformCenter.getApiKey(), body);
            ApiResponse<ForeignResponseBody> apiResponse = JSON.parseObject(resp, new TypeReference<ApiResponse<ForeignResponseBody>>(){});
            if(!apiResponse.getHead().getCode().equals(ApiErrorCode.CODE_00.getCode())){
                throw new ApiException(ApiErrorCode.CODE_01.getCode(), "中心服务器修改数据失败");
            }
        } else {
            //如果是中心，直接插入中心数据库
            List<ErpPlatform> list = erpPlatformService.list();
            for(int i = 0; i <= list.size() - 1; i++){
                ErpPlatform platform = list.get(i);
                if(!platform.getAbbreviation().equals(Constants.CENTER_ABBREVIATION)){
                    ErpSyncData erpSyncData = new ErpSyncData();
                    erpSyncData.setChangeTime(new Date());
                    erpSyncData.setSyncType(ForeignSyncTypeEnum.CHANGE_PROMOTER_STATUS.getCode());
                    erpSyncData.setPlatformId(platform.getId());
                    erpSyncData.setStatus(0);
                    erpSyncData.setSyncDataId(shopMember.getId());
                    erpSyncDataService.save(erpSyncData);
                }
            }
        }
    }
}
