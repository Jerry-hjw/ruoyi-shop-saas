package com.ruoyi.shop.feign.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.PropertyNamingStrategy;
import com.alibaba.fastjson.TypeReference;
import com.alibaba.fastjson.serializer.SerializeConfig;
import com.ruoyi.common.utils.SignatureUtil;
import com.ruoyi.common.utils.bean.BeanUtils;
import com.ruoyi.common.utils.uuid.IdUtils;
import com.ruoyi.erp.common.enums.ErpSyncDataStatusEnums;
import com.ruoyi.erp.service.IErpPlatformService;
import com.ruoyi.erp.tools.ForeignPostTools;
import com.ruoyi.model.ErpSyncDataModel;
import com.ruoyi.erp.service.IErpSyncDataService;
import com.ruoyi.model.api.v1.AuthForeignHead;
import com.ruoyi.model.api.v1.request.ApiAuthForeignRequest;
import com.ruoyi.model.api.v1.request.body.foreign.ForeignModifyMemberRequestBody;
import com.ruoyi.model.api.v1.response.ApiResponse;
import com.ruoyi.model.api.v1.response.body.foreign.ForeignResponseBody;
import com.ruoyi.model.domain.ErpPlatform;
import com.ruoyi.model.exception.ApiErrorCode;
import com.ruoyi.shop.domain.ShopMember;
import com.ruoyi.shop.feign.DoSendRequestService;
import com.ruoyi.shop.service.IShopMemberService;
import com.ruoyi.shop.tools.HttpRequestTools;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

/**
 * @description: 调用远程会员修改接口
 * @author: genlin.Li
 * @create: 2023-04-27 15:27
 **/
@Service("2")
@Slf4j
public class DoEditMemberServiceImpl implements DoSendRequestService {

    @Value("${common.platformType:HK}")
    private String platformType;
    @Autowired
    private ForeignPostTools foreignPostTools;
    @Autowired
    private IErpPlatformService erpPlatformService;
    @Autowired
    private IShopMemberService memberService;
    @Autowired
    private IErpSyncDataService iErpSyncDataService;

    private static final String urlSuffix = "/shop-foreign/member/modify";

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void doSendRequest(ErpSyncDataModel data) {

        //更新同步记录
        iErpSyncDataService.updateErpSyncData(data.getId(), ErpSyncDataStatusEnums.SYNC_ING.getCode());

        //构建请求对象
        ShopMember member = memberService.getById(data.getSyncDataId());
        ForeignModifyMemberRequestBody body = new ForeignModifyMemberRequestBody();
        BeanUtils.copyProperties(member, body);
        body.setTakePassword(member.getTakeDeliveryPassword());
        if(member.getBirthday() != null) {
            body.setBirthday(DateFormatUtils.format(member.getBirthday(), "yyyy-MM-dd"));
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
