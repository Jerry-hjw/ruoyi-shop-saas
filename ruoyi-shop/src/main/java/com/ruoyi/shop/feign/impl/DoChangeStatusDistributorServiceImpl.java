package com.ruoyi.shop.feign.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.ruoyi.common.utils.bean.BeanUtils;
import com.ruoyi.erp.common.enums.ErpSyncDataStatusEnums;
import com.ruoyi.erp.service.IErpPlatformService;
import com.ruoyi.erp.service.IErpSyncDataService;
import com.ruoyi.erp.tools.ForeignPostTools;
import com.ruoyi.model.ErpSyncDataModel;
import com.ruoyi.model.api.v1.request.body.foreign.ForeignEditDistributorRequestBody;
import com.ruoyi.model.api.v1.response.ApiResponse;
import com.ruoyi.model.api.v1.response.body.foreign.ForeignResponseBody;
import com.ruoyi.model.domain.ErpPlatform;
import com.ruoyi.model.exception.ApiErrorCode;
import com.ruoyi.shop.domain.ShopDistributor;
import com.ruoyi.shop.domain.ShopMember;
import com.ruoyi.shop.feign.DoSendRequestService;
import com.ruoyi.shop.service.IShopDistributorService;
import com.ruoyi.shop.service.IShopMemberService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * @description: 改变分销商状态
 * @author: genlin.Li
 * @create: 2023-05-04 11:50
 **/
@Service("8")
@Slf4j
public class DoChangeStatusDistributorServiceImpl implements DoSendRequestService {

    @Value("${common.platformType:HK}")
    private String platformType;
    @Autowired
    private IErpSyncDataService iErpSyncDataService;
    @Autowired
    private IShopDistributorService iShopDistributorService;
    @Autowired
    private IShopMemberService memberService;
    @Autowired
    private ForeignPostTools foreignPostTools;
    @Autowired
    private IErpPlatformService erpPlatformService;

    private static final String urlSuffix = "/shop-foreign/distributor/changeStatus";


    @Override
    @Transactional(rollbackFor = Exception.class)
    public void doSendRequest(ErpSyncDataModel data) {
        //更新同步记录
        iErpSyncDataService.updateErpSyncData(data.getId(), ErpSyncDataStatusEnums.SYNC_ING.getCode());
        ErpPlatform currentPlatform = erpPlatformService.getByTips(platformType);
        String url = data.getApiUrl() + urlSuffix;
        log.info("远程url:{}",url);
        ShopDistributor shopDistributor = iShopDistributorService.getById(data.getSyncDataId());
        ShopMember member = memberService.lambdaQuery()
                .eq(ShopMember::getDistributorId,data.getSyncDataId() )
                .one();
        ForeignEditDistributorRequestBody body = new ForeignEditDistributorRequestBody();
        BeanUtils.copyProperties(shopDistributor, body);
        body.setMemberPhone(member.getPhone());
        body.setMemberAreaCode(member.getAreaCode());

        //远程调用api
        String responseBody = foreignPostTools.postToCenter(url, currentPlatform.getId(), data.getApiKey(), body);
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
