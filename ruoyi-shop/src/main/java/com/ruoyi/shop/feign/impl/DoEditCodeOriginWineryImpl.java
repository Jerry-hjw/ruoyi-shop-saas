package com.ruoyi.shop.feign.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.ruoyi.common.utils.bean.BeanUtils;
import com.ruoyi.erp.common.enums.ErpSyncDataStatusEnums;
import com.ruoyi.erp.service.IErpPlatformService;
import com.ruoyi.erp.service.IErpSyncDataService;
import com.ruoyi.erp.tools.ForeignPostTools;
import com.ruoyi.model.ErpSyncDataModel;
import com.ruoyi.model.api.v1.request.body.foreign.ForeignCodeOriginWineryRequestBody;
import com.ruoyi.model.api.v1.response.ApiResponse;
import com.ruoyi.model.api.v1.response.body.foreign.ForeignResponseBody;
import com.ruoyi.model.domain.ErpPlatform;
import com.ruoyi.model.exception.ApiErrorCode;
import com.ruoyi.shop.domain.ShopCodeOriginWinery;
import com.ruoyi.shop.feign.DoSendRequestService;
import com.ruoyi.shop.service.IShopCodeOriginWineryService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * @description: 修改酒庄编码
 * @author: genlin.Li
 * @create: 2023-05-04 14:44
 **/
@Service("6")
@Slf4j
public class DoEditCodeOriginWineryImpl implements DoSendRequestService {


    @Autowired
    private IErpSyncDataService iErpSyncDataService;

    @Autowired
    private IErpPlatformService erpPlatformService;

    @Autowired
    private IShopCodeOriginWineryService iShopCodeOriginWineryService;

    @Value("${common.platformType}")
    private String platformType;

    @Autowired
    private ForeignPostTools foreignPostTools;

    private static final String urlSuffix = "/shop-foreign/codeOriginWinery/edit";


    @Override
    @Transactional(rollbackFor = Exception.class)
    public void doSendRequest(ErpSyncDataModel data) {
        //更新同步记录
        iErpSyncDataService.updateErpSyncData(data.getId(), ErpSyncDataStatusEnums.SYNC_ING.getCode());

        ShopCodeOriginWinery shopCodeOriginWinery = iShopCodeOriginWineryService.getById(data.getSyncDataId());

        ForeignCodeOriginWineryRequestBody body = new ForeignCodeOriginWineryRequestBody();
        BeanUtils.copyProperties(shopCodeOriginWinery, body);
        if (shopCodeOriginWinery.getLevel() == 2) {
            ShopCodeOriginWinery shopCodeOriginWineryOne = iShopCodeOriginWineryService.getById(shopCodeOriginWinery.getParentId());
            body.setParentUuid(shopCodeOriginWineryOne.getCodeUuid());
        }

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
