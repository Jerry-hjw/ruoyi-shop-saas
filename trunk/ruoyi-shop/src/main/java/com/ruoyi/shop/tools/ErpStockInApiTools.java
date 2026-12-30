package com.ruoyi.shop.tools;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.ruoyi.erp.tools.ForeignPostTools;
import com.ruoyi.model.domain.ErpPlatform;
import com.ruoyi.erp.service.IErpPlatformService;
import com.ruoyi.model.api.v1.request.body.foreign.ForeignUpdateStockInStatusRequestBody;
import com.ruoyi.model.api.v1.response.ApiResponse;
import com.ruoyi.model.api.v1.response.body.foreign.ForeignResponseBody;
import com.ruoyi.model.exception.ApiErrorCode;
import com.ruoyi.model.exception.ApiException;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class ErpStockInApiTools extends BaseTools{

    @Value("${common.platformType:HK}")
    private String platformType;

    private final IErpPlatformService erpPlatformService;
    private final ForeignPostTools foreignPostTools;

    public void handleUpdateB2bStockInStatus(Long platformId, Long id, Integer stockInStatus){
        //根据warehouse_id拿到平台
        try{
            ErpPlatform platform = erpPlatformService.getById(platformId);
            ErpPlatform currentPlatform = erpPlatformService.getByTips(platformType);
            ForeignUpdateStockInStatusRequestBody body = new ForeignUpdateStockInStatusRequestBody();
            body.setId(id);
            body.setStockInStatus(stockInStatus);
            String resp = foreignPostTools.postToCenter(platform.getApiUrl()+"/shop-foreign/innerSale/updateStockInStatus", currentPlatform.getId(), platform.getApiKey(), body);
            ApiResponse<ForeignResponseBody> apiResponse = JSON.parseObject(resp, new TypeReference<ApiResponse<ForeignResponseBody>>(){});
            if(!apiResponse.getHead().getCode().equals(ApiErrorCode.CODE_00.getCode())){
                throw new ApiException(ApiErrorCode.CODE_01.getCode(), "更新内部销售单状态失败");
            }
        }catch (Exception e){
            throw new ApiException(ApiErrorCode.CODE_01.getCode(), "更新内部销售单状态失败");
        }
    }

}
