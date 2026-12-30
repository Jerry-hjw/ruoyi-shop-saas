package com.ruoyi.shop.feign.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.ruoyi.common.enums.DistributorStatus;
import com.ruoyi.erp.common.enums.ErpSyncDataStatusEnums;
import com.ruoyi.erp.service.IErpPlatformService;
import com.ruoyi.erp.service.IErpSyncDataService;
import com.ruoyi.erp.tools.ForeignPostTools;
import com.ruoyi.model.ErpSyncDataModel;
import com.ruoyi.model.api.v1.request.body.foreign.ForeignSaveDistributorRequestBody;
import com.ruoyi.model.api.v1.request.body.foreign.ForeignSavePromoterRequestBody;
import com.ruoyi.model.api.v1.response.ApiResponse;
import com.ruoyi.model.api.v1.response.body.foreign.ForeignResponseBody;
import com.ruoyi.model.domain.ErpPlatform;
import com.ruoyi.model.exception.ApiErrorCode;
import com.ruoyi.shop.domain.*;
import com.ruoyi.shop.feign.DoSendRequestService;
import com.ruoyi.shop.service.IShopBankAccountService;
import com.ruoyi.shop.service.IShopDistributorService;
import com.ruoyi.shop.service.IShopMemberService;
import com.ruoyi.shop.service.IShopPromoterService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * @description: 新增销售员
 * @author: genlin.Li
 * @create: 2023-04-27 15:50
 **/
@Service("11")
@Slf4j
public class DoSavePromoterServiceImpl implements DoSendRequestService {
    @Value("${common.platformType:HK}")
    private String platformType;
    @Autowired
    private IShopPromoterService promoterService;
    @Autowired
    private IErpSyncDataService iErpSyncDataService;
    @Autowired
    private ForeignPostTools foreignPostTools;
    @Autowired
    private IErpPlatformService erpPlatformService;
    @Autowired
    private IShopMemberService memberService;
    @Autowired
    private IShopDistributorService distributorService;

    private static final String urlSuffix = "/shop-foreign/promoter/save";

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void doSendRequest(ErpSyncDataModel data) {

        //更新同步记录
        iErpSyncDataService.updateErpSyncData(data.getId(), ErpSyncDataStatusEnums.SYNC_ING.getCode());

        //构建请求对象
        ShopMember shopMember = memberService.getById(data.getSyncDataId());
        ShopPromoter shopPromoter = promoterService.lambdaQuery()
                .eq(ShopPromoter::getId, shopMember.getPromoterId())
                .one();
        ShopDistributor distributor = distributorService.getById(shopPromoter.getDistributorId());
        ShopMember distributorShopMember = memberService.getById(distributor.getMemberId());

        ForeignSavePromoterRequestBody body = new ForeignSavePromoterRequestBody();
        body.setDistributorAreaCode(distributorShopMember.getAreaCode());
        body.setDistributorPhone(distributorShopMember.getPhone());
        body.setPromoterPhone(shopMember.getPhone());
        body.setPromoterAreaCode(shopMember.getAreaCode());
        body.setUuid(shopPromoter.getId());
        body.setName(shopPromoter.getName());
        body.setPromotionCode(shopPromoter.getPromotionCode());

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
