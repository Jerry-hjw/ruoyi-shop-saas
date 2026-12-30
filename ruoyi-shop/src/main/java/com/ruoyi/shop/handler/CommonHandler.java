package com.ruoyi.shop.handler;

import com.alibaba.fastjson.JSON;
import com.ruoyi.common.enums.OrderSettingEnums;
import com.ruoyi.shop.domain.ShopExpressCompany;
import com.ruoyi.shop.model.DeliverySnIdModel;
import com.ruoyi.shop.service.IShopExpressCompanyService;
import com.ruoyi.system.service.ISysConfigService;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Component
public class CommonHandler extends Handler {

    private final Logger LOGGER = LoggerFactory.getLogger(CommonHandler.class);

    private final ISysConfigService sysConfigService;
    private final IShopExpressCompanyService expressCompanyService;

    /**
     * 获取【可退款天数】
     *
     * @param isOverseas true海外仓，false国内仓
     */
    public int getApprovalRefundDay(boolean isOverseas) {
        String approvalRefundDayString;
        if (isOverseas) {
            approvalRefundDayString = this.sysConfigService.getConfigValueByConfigKey(OrderSettingEnums.OVERSEAS_COMPLETE.getCode());
        } else {
            approvalRefundDayString = this.sysConfigService.getConfigValueByConfigKey(OrderSettingEnums.COMPLETE.getCode());
        }
        int approvalRefundDay;
        if (StringUtils.isNotBlank(approvalRefundDayString)) {
            approvalRefundDay = Integer.parseInt(approvalRefundDayString.trim());
        } else {
            LOGGER.error("----------------------------------- 找不到已設置的可退款時間，已自动设为 3 天");
            approvalRefundDay = 3;
        }
        return approvalRefundDay;
    }

    public Map<String, List<String>> getDeliverySnCompanyMap(String jsonString) {
        Map<String, List<String>> resultMap = new LinkedHashMap<>();
        if (StringUtils.isNotBlank(jsonString)) {
            List<DeliverySnIdModel> snIdModelList = JSON.parseArray(jsonString, DeliverySnIdModel.class);
            if (snIdModelList != null && snIdModelList.size() > 0) {
                ShopExpressCompany expressCompany;
                List<String> snList;
                for (DeliverySnIdModel o : snIdModelList) {
                    expressCompany = this.expressCompanyService.getById(Long.parseLong(o.getId()));
                    if (resultMap.get(expressCompany.getCompanyName()) == null) {
                        snList = new ArrayList<>();
                    } else {
                        snList = resultMap.get(expressCompany.getCompanyName());
                    }
                    snList.add(o.getDeliverySn());
                    resultMap.put(expressCompany.getCompanyName(), snList);
                }
            }
        }
        return resultMap;
    }

}
