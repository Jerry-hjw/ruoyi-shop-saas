package com.ruoyi.shop.api.tools;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.config.RuoYiConfig;
import com.ruoyi.common.constant.Constants;
import com.ruoyi.common.constant.SystemConfigConstant;
import com.ruoyi.common.core.domain.model.ShopMemberModel;
import com.ruoyi.common.enums.DeleteStatus;
import com.ruoyi.common.enums.ForeignSyncTypeEnum;
import com.ruoyi.common.utils.bean.BeanUtils;
import com.ruoyi.common.utils.file.FileUploadUtils;
import com.ruoyi.erp.service.IErpPlatformService;
import com.ruoyi.erp.service.IErpSyncDataService;
import com.ruoyi.erp.tools.ForeignPostTools;
import com.ruoyi.model.api.v1.request.body.foreign.ForeignModifyMemberRequestBody;
import com.ruoyi.model.api.v1.response.ApiResponse;
import com.ruoyi.model.api.v1.response.body.foreign.ForeignResponseBody;
import com.ruoyi.model.domain.ErpPlatform;
import com.ruoyi.model.domain.ErpSyncData;
import com.ruoyi.model.exception.ApiErrorCode;
import com.ruoyi.model.exception.ApiException;
import com.ruoyi.shop.common.enums.CouponUseStatus;
import com.ruoyi.shop.domain.ShopDistributor;
import com.ruoyi.shop.domain.ShopFranchisee;
import com.ruoyi.shop.domain.ShopMember;
import com.ruoyi.shop.model.api.request.body.GetMemberInfoRequestBody;
import com.ruoyi.shop.model.api.request.body.MemberProfileRequestBody;
import com.ruoyi.shop.model.api.request.body.ModifyMemberRequestBody;
import com.ruoyi.shop.model.api.response.body.*;
import com.ruoyi.shop.model.common.SmsCodeModel;
import com.ruoyi.shop.service.IShopCouponHistoryService;
import com.ruoyi.shop.service.IShopFranchiseeService;
import com.ruoyi.shop.service.IShopMemberCollectionService;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import java.util.Date;
import java.util.List;
import java.util.Objects;

@Component
public class ShopMemberDetailTools extends ShopBaseTools {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Value("${common.platformType:HK}")
    private String platformType;
    @Autowired
    private IShopCouponHistoryService shopCouponHistoryService;
    @Autowired
    private IShopMemberCollectionService shopMemberCollectionService;
    @Autowired
    private IShopFranchiseeService shopFranchiseeService;
    @Autowired
    private IErpPlatformService erpPlatformService;
    @Autowired
    private IErpSyncDataService erpSyncDataService;
    @Autowired
    private ForeignPostTools foreignPostTools;
    /**
     * 获取会员简介
     */
    public void handleMemberProfile(MemberProfileResponseBody responseBody, MemberProfileRequestBody requestBody, HttpServletRequest request) throws Exception {
        // 1. 检查用户是否登录
        ShopMemberModel memberModel = super.getLoginUser(request);
        //2. 校验数据是否正确
        this.checkMemberProfile(requestBody);
        //3. 处理返回数据
        this.setMemberProfileResponseBody(responseBody,requestBody, memberModel);
    }

    public void checkMemberProfile(MemberProfileRequestBody requestBody) {

    }

    public void setMemberProfileResponseBody(MemberProfileResponseBody responseBody, MemberProfileRequestBody requestBody, ShopMemberModel shopMemberModel) {

        ShopMember member = this.shopMemberService.getById(shopMemberModel.getId());
        responseBody.setMemberId(member.getId());
        responseBody.setUsername(member.getUsername());
        responseBody.setPhone(member.getPhone());
        responseBody.setIntegration(member.getIntegration());
        responseBody.setCollectionNumber(this.shopMemberCollectionService.countMemberCollection(member.getId()));
        responseBody.setCouponNumber(this.shopCouponHistoryService.countMemberCoupon(member.getId(), CouponUseStatus.UNUSED.getCode()));
        responseBody.setGender(member.getGender());
        responseBody.setBirthday(member.getBirthday());
        responseBody.setHeadIcon(member.getIcon());
        responseBody.setFranchiseeId(member.getFranchiseeId());
        responseBody.setHeadIcon(member.getIcon() == null ? "" : member.getIcon());
        responseBody.setNickname(member.getNickname());
        responseBody.setRealName(member.getRealName());
        responseBody.setCardNumber(member.getCardNumber());
        responseBody.setCardType(member.getCardType());
        responseBody.setIsTakePasswordByDelivery(member.getIsTakePasswordByDelivery());
        responseBody.setIsTakePasswordByQrcode(member.getIsTakePasswordByQrcode());
        ShopDistributor shopDistributor = shopDistributorService.getByMemberAndNotRejected(member.getId());
        if (shopDistributor != null) {
            responseBody.setDistributorId(shopDistributor.getId());
            responseBody.setAuditStatus(shopDistributor.getAuditStatus());
            responseBody.setStatus(shopDistributor.getStatus());
        }
        ShopFranchisee shopFranchisee = shopFranchiseeService.getOne(new LambdaQueryWrapper<ShopFranchisee>()
                .eq(ShopFranchisee::getDeleteStatus, DeleteStatus.NOT_DELETE.getCode())
                .eq(ShopFranchisee::getMemberId, member.getId()));
        if (shopFranchisee != null) {
            responseBody.setFranchiseeAuditStatus(shopFranchisee.getAuditStatus());
            responseBody.setFranchiseeStatus(shopFranchisee.getStatus());
        }
    }

    /**
     * 修改用户信息
     */
    @Transactional(rollbackFor = Exception.class)
    public void handleModifyMember(ModifyMemberResponseBody responseBody, ModifyMemberRequestBody requestBody, HttpServletRequest request) throws Exception {
        // 1. 检查用户是否登录
        ShopMemberModel memberModel = super.getLoginUser(request);
        //2. 校验数据是否正确
        this.checkModifyMember(requestBody);
        //3. 处理返回数据
        this.setModifyMemberResponseBody(responseBody,requestBody, memberModel);
    }

    public void checkModifyMember(ModifyMemberRequestBody requestBody) {

    }

    public void setModifyMemberResponseBody(ModifyMemberResponseBody responseBody, ModifyMemberRequestBody requestBody, ShopMemberModel shopMemberModel) throws Exception {
        ShopMember shopMember = shopMemberService.getById(shopMemberModel.getId());

        //保存电话
        if(!StringUtils.isEmpty(requestBody.getPhone())) {
            if (StringUtils.isEmpty(requestBody.getSmsCode())) {
                throw new ApiException(ApiErrorCode.CODE_02.getCode(),"验证码为空，请重新输入");
            }

            //验证验证码是否正确
            SmsCodeModel smsCodeModel = systemCacheManager.getCacheObject(requestBody.getAreaCode() + requestBody.getPhone());
            if (smsCodeModel == null) {
                throw new ApiException(ApiErrorCode.CODE_02.getCode(),"验证码已过期，请重新点击发送");
            }
            if (!smsCodeModel.getSmsCode().equals(requestBody.getSmsCode())) {
                throw new ApiException(ApiErrorCode.CODE_02.getCode(),"验证码不正确");
            }
            //验证验证码是否过期
            Date sendTime = smsCodeModel.getSendTime();
            int validateMin = 30;
            String validateMinStr = sysConfigService.selectConfigByKey(SystemConfigConstant.SMS_CODE_VALIDATE_TIME);
            if (StringUtils.isNotEmpty(validateMinStr)) {
                validateMin = Integer.parseInt(validateMinStr);
            }
            if (DateUtils.addSeconds(sendTime, validateMin).compareTo(new Date()) < 0) {
                throw new ApiException(ApiErrorCode.CODE_02.getCode(),"验证码已过期，请重新点击发送");
            }
        }

        //将个人信息更新到数据库
        modelToMember(shopMember,requestBody);
        if (requestBody.getCardType() != null && requestBody.getCardNumber() != null){
            if (requestBody.getCardType() == 3){
                shopMember.setCardNumber( "H" + requestBody.getCardNumber());
            }
            if (requestBody.getCardType() == 12){
                shopMember.setCardNumber( "M" + requestBody.getCardNumber());
            }
        }
        shopMemberService.updateById(shopMember);

        ////调用中心服务器的同步方法
        if(!Objects.equals(this.platformType, Constants.CENTER_ABBREVIATION)){
            handleModifyMemberInfo(shopMember);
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

    private void handleModifyMemberInfo(ShopMember shopMember){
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
    }

    public void modelToMember(ShopMember shopMember,ModifyMemberRequestBody body) throws Exception {
        if(StringUtils.isNotEmpty(body.getBirthday())){
            shopMember.setBirthday(DateUtils.parseDate(body.getBirthday(),"yyyy-MM-dd"));
        }
        if(StringUtils.isNotEmpty(body.getGender())){
            shopMember.setGender(Integer.parseInt(body.getGender()));
        }
        if(StringUtils.isNotEmpty(body.getUsername())){
            shopMember.setUsername(body.getUsername());
        }
        if(StringUtils.isNotEmpty(body.getPhone())){
            shopMember.setPhone(body.getPhone());
        }
        if (StringUtils.isNotEmpty(body.getIcon())) {
            shopMember.setIcon(body.getIcon());
        }
        if (StringUtils.isNotEmpty(body.getRealName())){
            shopMember.setRealName(body.getRealName());
        }
        if (StringUtils.isNotEmpty(body.getCardNumber())){
            shopMember.setCardNumber(body.getCardNumber());
        }
        if (body.getCardType() != null){
            shopMember.setCardType(body.getCardType());
        }
    }

    /**
     * 修改实名认证
     */
    public void handleModifyVerified(ModifyVerifiedResponseBody responseBody, ModifyMemberRequestBody requestBody, HttpServletRequest request) throws Exception {
        // 1. 检查用户是否登录
        ShopMemberModel memberModel = super.getLoginUser(request);
        //2. 校验数据是否正确
        this.checkModifyVerified(requestBody);
        //3. 处理返回数据
        this.setModifyVerifiedResponseBody(responseBody,requestBody, memberModel);
    }

    public void checkModifyVerified(ModifyMemberRequestBody requestBody) {

    }

    public void setModifyVerifiedResponseBody(ModifyVerifiedResponseBody responseBody, ModifyMemberRequestBody requestBody, ShopMemberModel shopMemberModel) throws Exception {
        ShopMember shopMember = shopMemberService.getById(shopMemberModel.getId());
        //查看该会员是否有保税仓待支付订单，如果有则将订单中的username改为实名信息的姓名
//            if(!shopMember.getRealName().equals(apiRequest.getBody().getRealName())){
//                List<ShopOrder> shopOrderList = shopOrderService.getOrderByMemberId(shopMember.getId(), OrderStatusEnum.PENDING_PAYMENT.getCode(), WarehouseTypeEnum.BONDED.getCode());
//                if(shopOrderList.size()>0){
//                    for(ShopOrder shopOrder:shopOrderList){
//                        shopOrder.setUserName(apiRequest.getBody().getRealName());
//                    }
//                    shopOrderService.updateBatchById(shopOrderList);
//                }
//            }
        //将个人信息更新到数据库
        modelToMember(shopMember,requestBody);
        if (requestBody.getCardType() != null && requestBody.getCardNumber() != null){
            if (requestBody.getCardType() == 3){
                shopMember.setCardNumber( "H" + requestBody.getCardNumber());
            }
            if (requestBody.getCardType() == 12){
                shopMember.setCardNumber( "M" + requestBody.getCardNumber());
            }
        }
        shopMemberService.updateById(shopMember);
        //异步更新银行卡信息
        asyncHandler.updateRealNameByMemberId(shopMember.getId());
    }

    /**
     * 修改头像
     */
    public void handleModifyIcon(ModifyIconResponseBody responseBody,MultipartFile file, HttpServletRequest request) throws Exception {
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
            /*shopMember.setIcon(fileNew);
            shopMemberService.updateById(shopMember);*/
        responseBody.setPic(fileNew);
    }

    /**
     * 获得用户信息
     */
    public void handleGetMemberInfo(GetMemberInfoResponseBody responseBody, GetMemberInfoRequestBody requestBody, HttpServletRequest request) throws Exception {
        // 1. 检查用户是否登录
        ShopMemberModel memberModel = super.getLoginUser(request);
        //2. 校验数据是否正确
        this.checkGetMemberInfo(requestBody);
        //3. 处理返回数据
        this.setGetMemberInfoResponseBody(responseBody,requestBody, memberModel);
    }

    public void checkGetMemberInfo(GetMemberInfoRequestBody requestBody) {

    }

    public void setGetMemberInfoResponseBody(GetMemberInfoResponseBody responseBody, GetMemberInfoRequestBody requestBody, ShopMemberModel shopMemberModel) throws Exception {
        ShopMember shopMember = shopMemberService.getById(shopMemberModel.getId());
        BeanUtils.copyProperties(shopMember,responseBody);
    }


}
