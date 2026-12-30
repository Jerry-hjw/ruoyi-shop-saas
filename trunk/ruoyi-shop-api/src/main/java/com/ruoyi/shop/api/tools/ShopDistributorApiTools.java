package com.ruoyi.shop.api.tools;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.constant.Constants;
import com.ruoyi.common.enums.ActivityAuditStatusEnums;
import com.ruoyi.common.enums.CommonStatus;
import com.ruoyi.common.enums.DistributorStatus;
import com.ruoyi.common.enums.ForeignSyncTypeEnum;
import com.ruoyi.erp.tools.ForeignPostTools;
import com.ruoyi.model.domain.ErpPlatform;
import com.ruoyi.model.domain.ErpSyncData;
import com.ruoyi.erp.service.IErpPlatformService;
import com.ruoyi.erp.service.IErpSyncDataService;
import com.ruoyi.model.api.v1.request.body.foreign.ForeignSaveDistributorRequestBody;
import com.ruoyi.model.api.v1.response.ApiResponse;
import com.ruoyi.model.api.v1.response.body.foreign.ForeignResponseBody;
import com.ruoyi.model.exception.ApiErrorCode;
import com.ruoyi.model.exception.ApiException;
import com.ruoyi.shop.domain.ShopBankAccount;
import com.ruoyi.shop.domain.ShopDistributor;
import com.ruoyi.shop.domain.ShopMember;
import com.ruoyi.shop.model.api.request.body.SaveDistributorRequestBody;
import com.ruoyi.shop.model.api.response.body.SaveDistributorResponseBody;
import com.ruoyi.shop.service.*;
import com.ruoyi.shop.tools.SendEmailTools;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.Objects;

@Component
public class ShopDistributorApiTools extends ShopBaseTools {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Value("${common.platformType:HK}")
    private String platformType;

    @Autowired
    private IShopDistributorService iShopDistributorService;

    @Autowired
    private SendEmailTools sendEmailTools;

    @Autowired
    private IShopBankAccountService iShopBankAccountService;
    
    @Autowired
    private IErpPlatformService erpPlatformService;

    @Autowired
    private IErpSyncDataService erpSyncDataService;
    @Autowired
    private ForeignPostTools foreignPostTools;
    /**
     * 处理保存数据
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    public void handleSaveDistributor(SaveDistributorResponseBody responseBody, SaveDistributorRequestBody requestBody, ShopMember member){
        ShopDistributor shopDistributor = new ShopDistributor();
        shopDistributor.setName(requestBody.getName());
        shopDistributor.setDistributorType(requestBody.getDistributorType());
        shopDistributor.setCompanyType(requestBody.getCompanyType());
        shopDistributor.setCertificatesType(requestBody.getCertificatesType());
        shopDistributor.setCertificatesNo(requestBody.getCertificatesNo());
        shopDistributor.setCertificatesPic(requestBody.getCertificatesPic());
        shopDistributor.setIdentityPicPositive(requestBody.getIdentityPicPositive());
        shopDistributor.setIdentityPicNegative(requestBody.getIdentityPicNegative());
        shopDistributor.setContactsPerson(requestBody.getContactsPerson());
        shopDistributor.setContactsPhone(requestBody.getContactsPhone());
        shopDistributor.setEmail(requestBody.getEmail());
        shopDistributor.setCreateTime(new Date());
        shopDistributor.setMemberId(member.getId());
        shopDistributor.setAuditStatus(DistributorStatus.PENDING.getCode());
        boolean b = iShopDistributorService.save(shopDistributor);
        if (b){
            ShopBankAccount shopBankAccount = new ShopBankAccount();
            List<ShopBankAccount> shopBankAccountList = iShopBankAccountService.list(new LambdaQueryWrapper<ShopBankAccount>()
                    .eq(ShopBankAccount::getMemberId, member.getId())
                    .eq(ShopBankAccount::getIsDefault, CommonStatus.OK.getCode()));
            if (shopBankAccountList != null && shopBankAccountList.size() > 0) {
                shopBankAccount.setIsDefault(CommonStatus.DISABLE.getCode());
            }else {
                shopBankAccount.setIsDefault(CommonStatus.OK.getCode());
            }
            shopBankAccount.setDistributorId(shopDistributor.getId());
            shopBankAccount.setAccountName(requestBody.getAccountName());
            shopBankAccount.setAccountNo(requestBody.getAccountNo());
            shopBankAccount.setBankName(requestBody.getBankName());
            shopBankAccount.setMemberId(member.getId());
            b = iShopBankAccountService.save(shopBankAccount);
            responseBody.setSuccess(b);

            //发送邮件
            sendEmailTools.sendEmailByDistributorApply(shopDistributor);
            //调用中心服务器的同步方法
            if(!Objects.equals(this.platformType, Constants.CENTER_ABBREVIATION)){
                doCallSyncFunction(shopDistributor, shopBankAccount, member.getPhone(), member.getAreaCode());
            } else {
                //插入中心数据库
                List<ErpPlatform> list = erpPlatformService.list();
                for (int i = 0; i <= list.size() - 1; i++) {
                    ErpPlatform platform = list.get(i);
                    if (!platform.getAbbreviation().equals(Constants.CENTER_ABBREVIATION)) {
                        ErpSyncData erpSyncData = new ErpSyncData();
                        erpSyncData.setChangeTime(new Date());
                        erpSyncData.setSyncType(ForeignSyncTypeEnum.SAVE_DISTRIBUTOR.getCode());
                        erpSyncData.setPlatformId(platform.getId());
                        erpSyncData.setStatus(0);
                        erpSyncData.setSyncDataId(shopDistributor.getId());
                        erpSyncDataService.save(erpSyncData);
                    }
                }
            }
        }
    }

    /**
     * 调用中心服务器的同步方法
     * @param shopDistributor
     * @param shopBankAccount
     */
    private void doCallSyncFunction(ShopDistributor shopDistributor, ShopBankAccount shopBankAccount, String phone, String areaCode){
        ErpPlatform platformCenter = erpPlatformService.getByTips(Constants.CENTER_ABBREVIATION);
        ErpPlatform currentPlatform = erpPlatformService.getByTips(platformType);
        ForeignSaveDistributorRequestBody body = new ForeignSaveDistributorRequestBody();
        body.setPhone(phone);
        body.setAreaCode(areaCode);
        body.setName(shopDistributor.getName());
        body.setDistributorType(shopDistributor.getDistributorType());
        body.setCompanyType(shopDistributor.getCompanyType());
        body.setCertificatesType(shopDistributor.getCertificatesType());
        body.setCertificatesNo(shopDistributor.getCertificatesNo());
        body.setCertificatesPic(shopDistributor.getCertificatesPic());
        body.setContactsPerson(shopDistributor.getContactsPerson());
        body.setContactsPhone(shopDistributor.getContactsPhone());
        body.setEmail(shopDistributor.getEmail());
        body.setIdentityPicPositive(shopDistributor.getIdentityPicPositive());
        body.setIdentityPicNegative(shopDistributor.getIdentityPicNegative());
        body.setCreateTime(shopDistributor.getCreateTime());
        body.setBankName(shopBankAccount.getBankName());
        body.setAccountNo(shopBankAccount.getAccountNo());
        body.setAccountName(shopBankAccount.getAccountName());
        body.setAuditStatus(shopDistributor.getAuditStatus());
        String resp = foreignPostTools.postToCenter(platformCenter.getApiUrl()+"/shop-foreign/distributor/save", currentPlatform.getId(), platformCenter.getApiKey(), body);
        ApiResponse<ForeignResponseBody> apiResponse = JSON.parseObject(resp, new TypeReference<ApiResponse<ForeignResponseBody>>(){});
        if(!apiResponse.getHead().getCode().equals(ApiErrorCode.CODE_00.getCode())){
            throw new ApiException(ApiErrorCode.CODE_01.getCode(), "中心服务器处理数据失败");
        }
    }
}
