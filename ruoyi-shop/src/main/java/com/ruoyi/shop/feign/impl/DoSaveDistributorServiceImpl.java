package com.ruoyi.shop.feign.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.ruoyi.common.enums.ActivityAuditStatusEnums;
import com.ruoyi.common.enums.DistributorStatus;
import com.ruoyi.erp.common.enums.ErpSyncDataStatusEnums;
import com.ruoyi.erp.service.IErpPlatformService;
import com.ruoyi.erp.tools.ForeignPostTools;
import com.ruoyi.model.ErpSyncDataModel;
import com.ruoyi.erp.service.IErpSyncDataService;
import com.ruoyi.model.api.v1.request.body.foreign.ForeignSaveDistributorRequestBody;
import com.ruoyi.model.api.v1.response.ApiResponse;
import com.ruoyi.model.api.v1.response.body.foreign.ForeignResponseBody;
import com.ruoyi.model.domain.ErpPlatform;
import com.ruoyi.model.exception.ApiErrorCode;
import com.ruoyi.shop.domain.ShopBankAccount;
import com.ruoyi.shop.domain.ShopDistributor;
import com.ruoyi.shop.domain.ShopMember;
import com.ruoyi.shop.feign.DoSendRequestService;
import com.ruoyi.shop.service.IShopBankAccountService;
import com.ruoyi.shop.service.IShopDistributorService;
import com.ruoyi.shop.service.IShopMemberService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * @description: 新增分销商
 * @author: genlin.Li
 * @create: 2023-04-27 15:50
 **/
@Service("3")
@Slf4j
public class DoSaveDistributorServiceImpl implements DoSendRequestService {
    @Value("${common.platformType:HK}")
    private String platformType;
    @Autowired
    private IShopDistributorService iShopDistributorService;
    @Autowired
    private IErpSyncDataService iErpSyncDataService;
    @Autowired
    private ForeignPostTools foreignPostTools;
    @Autowired
    private IErpPlatformService erpPlatformService;
    @Autowired
    private IShopBankAccountService iShopBankAccountService;
    @Autowired
    private IShopMemberService memberService;

    private static final String urlSuffix = "/shop-foreign/distributor/save";

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void doSendRequest(ErpSyncDataModel data) {

        //更新同步记录
        iErpSyncDataService.updateErpSyncData(data.getId(), ErpSyncDataStatusEnums.SYNC_ING.getCode());

        //构建请求对象
        ShopDistributor shopDistributor = iShopDistributorService.getById(data.getSyncDataId());
        ShopMember shopMember = memberService.lambdaQuery()
                .eq(ShopMember::getId, shopDistributor.getMemberId())
                .one();

        ForeignSaveDistributorRequestBody body = new ForeignSaveDistributorRequestBody();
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
        body.setAreaCode(shopMember.getAreaCode());
        body.setPhone(shopMember.getPhone());
        body.setAuditStatus(shopDistributor.getAuditStatus());
        if(!shopDistributor.getAuditStatus().equals(DistributorStatus.REJECTED.getCode())){
            ShopBankAccount shopBankAccount = iShopBankAccountService.lambdaQuery()
                    .eq(ShopBankAccount::getDistributorId, shopDistributor.getId())
                    .one();
            body.setBankName(shopBankAccount.getBankName());
            body.setAccountNo(shopBankAccount.getAccountNo());
            body.setAccountName(shopBankAccount.getAccountName());
        }

        ErpPlatform currentPlatform = erpPlatformService.getByTips(platformType);
        //远程调用api
        String responseBody = foreignPostTools.postToCenter(data.getApiUrl() + urlSuffix, currentPlatform.getId(), data.getApiKey(), body);
        log.info("responseBody:{}",responseBody);
        //解析返回信息
        ApiResponse<ForeignResponseBody> apiResponse = JSON.parseObject(responseBody, new TypeReference<ApiResponse<ForeignResponseBody>>() {
        });
        log.info("code：{}",apiResponse.getHead().getCode());
        boolean result = apiResponse.getHead().getCode().equals(ApiErrorCode.CODE_00.getCode());
        Integer statusCode = result ? ErpSyncDataStatusEnums.SYNC_FINISH.getCode() : ErpSyncDataStatusEnums.NOT_SYNC.getCode();
        iErpSyncDataService.updateErpSyncData(data.getId(), statusCode);


    }
}
