package com.ruoyi.shop.feign.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.ruoyi.erp.common.enums.ErpSyncDataStatusEnums;
import com.ruoyi.erp.service.IErpPlatformService;
import com.ruoyi.erp.service.IErpSyncDataService;
import com.ruoyi.erp.tools.ForeignPostTools;
import com.ruoyi.model.ErpSyncDataModel;
import com.ruoyi.model.api.v1.request.body.foreign.ForeignEditDistributorRequestBody;
import com.ruoyi.model.api.v1.request.body.foreign.ForeignEditPromoterRequestBody;
import com.ruoyi.model.api.v1.response.ApiResponse;
import com.ruoyi.model.api.v1.response.body.foreign.ForeignResponseBody;
import com.ruoyi.model.domain.ErpPlatform;
import com.ruoyi.model.exception.ApiErrorCode;
import com.ruoyi.shop.domain.ShopDistributor;
import com.ruoyi.shop.domain.ShopMember;
import com.ruoyi.shop.domain.ShopPromoter;
import com.ruoyi.shop.feign.DoSendRequestService;
import com.ruoyi.shop.service.IShopDistributorService;
import com.ruoyi.shop.service.IShopMemberService;
import com.ruoyi.shop.service.IShopPromoterService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * @description: 修改销售员状态
 * @author: genlin.Li
 * @create: 2023-05-04 11:41
 **/
@Service("12")
@Slf4j
public class DoEditPromoterServiceImpl implements DoSendRequestService {

    @Value("${common.platformType:HK}")
    private String platformType;
    @Autowired
    private ForeignPostTools foreignPostTools;
    @Autowired
    private IErpPlatformService erpPlatformService;
    @Autowired
    private IErpSyncDataService iErpSyncDataService;
    @Autowired
    private IShopPromoterService promoterService;
    @Autowired
    private IShopMemberService memberService;

    private static final String urlSuffix = "/shop-foreign/promoter/changeStatus";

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

        ForeignEditPromoterRequestBody body = new ForeignEditPromoterRequestBody();
        body.setUuid(shopPromoter.getId());
        body.setStatus(shopPromoter.getStatus());

        ErpPlatform currentPlatform = erpPlatformService.getByTips(platformType);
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
