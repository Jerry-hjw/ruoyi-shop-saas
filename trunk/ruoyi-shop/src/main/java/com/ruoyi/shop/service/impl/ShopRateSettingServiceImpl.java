package com.ruoyi.shop.service.impl;

import com.ruoyi.common.constant.SystemConfigConstant;
import com.ruoyi.common.constant.SystemConfigTypeConstant;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.shop.service.IShopRateSettingService;
import com.ruoyi.system.domain.SysConfig;
import com.ruoyi.system.mapper.SysConfigMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Service
public class ShopRateSettingServiceImpl implements IShopRateSettingService {

    private final SysConfigMapper sysConfigMapper;

    @Override
    public Map<String, Object> getRateSetting() {
        Map<String, Object> rateSetting = new HashMap<>();
        SysConfig config = new SysConfig();
        config.setConfigType(SystemConfigTypeConstant.TAX_RATE_SETTING);
        List<SysConfig> sysConfigList = sysConfigMapper.selectSysConfig(config);
        for (SysConfig sysConfig : sysConfigList) {
            String key = sysConfig.getConfigKey();
            String value = sysConfig.getConfigValue();
            switch (key) {
                case SystemConfigConstant.BONDED_TARIFF_RATE:
                    rateSetting.put(toCamelWord(SystemConfigConstant.BONDED_TARIFF_RATE), value);
                    continue;
                case SystemConfigConstant.BONDED_TARIFF_RATE_DISCOUNT:
                    rateSetting.put(toCamelWord(SystemConfigConstant.BONDED_TARIFF_RATE_DISCOUNT), value);
                    continue;
                case SystemConfigConstant.BONDED_VAT_RATE:
                    rateSetting.put(toCamelWord(SystemConfigConstant.BONDED_VAT_RATE), value);
                    continue;
                case SystemConfigConstant.BONDED_VAT_RATE_DISCOUNT:
                    rateSetting.put(toCamelWord(SystemConfigConstant.BONDED_VAT_RATE_DISCOUNT), value);
                    continue;
                case SystemConfigConstant.BONDED_CONSUMPTION_RATE:
                    rateSetting.put(toCamelWord(SystemConfigConstant.BONDED_CONSUMPTION_RATE), value);
                    continue;
                case SystemConfigConstant.BONDED_CONSUMPTION_RATE_DISCOUNT:
                    rateSetting.put(toCamelWord(SystemConfigConstant.BONDED_CONSUMPTION_RATE_DISCOUNT), value);
                    continue;
                case SystemConfigConstant.DOMESTIC_TARIFF_RATE:
                    rateSetting.put(toCamelWord(SystemConfigConstant.DOMESTIC_TARIFF_RATE), value);
                    continue;
                case SystemConfigConstant.DOMESTIC_TARIFF_RATE_DISCOUNT:
                    rateSetting.put(toCamelWord(SystemConfigConstant.DOMESTIC_TARIFF_RATE_DISCOUNT), value);
                    continue;
                case SystemConfigConstant.DOMESTIC_VAT_RATE:
                    rateSetting.put(toCamelWord(SystemConfigConstant.DOMESTIC_VAT_RATE), value);
                    continue;
                case SystemConfigConstant.DOMESTIC_VAT_RATE_DISCOUNT:
                    rateSetting.put(toCamelWord(SystemConfigConstant.DOMESTIC_VAT_RATE_DISCOUNT), value);
                    continue;
                case SystemConfigConstant.DOMESTIC_CONSUMPTION_RATE:
                    rateSetting.put(toCamelWord(SystemConfigConstant.DOMESTIC_CONSUMPTION_RATE), value);
                    continue;
                case SystemConfigConstant.DOMESTIC_CONSUMPTION_RATE_DISCOUNT:
                    rateSetting.put(toCamelWord(SystemConfigConstant.DOMESTIC_CONSUMPTION_RATE_DISCOUNT), value);
                    continue;
                case SystemConfigConstant.OVERSEAS_TARIFF_RATE:
                    rateSetting.put(toCamelWord(SystemConfigConstant.OVERSEAS_TARIFF_RATE), value);
                    continue;
                case SystemConfigConstant.OVERSEAS_TARIFF_RATE_DISCOUNT:
                    rateSetting.put(toCamelWord(SystemConfigConstant.OVERSEAS_TARIFF_RATE_DISCOUNT), value);
                    continue;
                case SystemConfigConstant.OVERSEAS_VAT_RATE:
                    rateSetting.put(toCamelWord(SystemConfigConstant.OVERSEAS_VAT_RATE), value);
                    continue;
                case SystemConfigConstant.OVERSEAS_VAT_RATE_DISCOUNT:
                    rateSetting.put(toCamelWord(SystemConfigConstant.OVERSEAS_VAT_RATE_DISCOUNT), value);
                    continue;
                case SystemConfigConstant.OVERSEAS_CONSUMPTION_RATE:
                    rateSetting.put(toCamelWord(SystemConfigConstant.OVERSEAS_CONSUMPTION_RATE), value);
                    continue;
                case SystemConfigConstant.OVERSEAS_CONSUMPTION_RATE_DISCOUNT:
                    rateSetting.put(toCamelWord(SystemConfigConstant.OVERSEAS_CONSUMPTION_RATE_DISCOUNT), value);
            }

        }
        return rateSetting;
    }

    @Override
    public boolean updateRateSetting(Map<String, Object> rateSetting) {
        for (Map.Entry<String, Object> entry : rateSetting.entrySet()) {
            SysConfig sysConfig = new SysConfig();
            sysConfig.setConfigKey(toPoint(entry.getKey()));
            sysConfig.setConfigValue(String.valueOf(entry.getValue()));
            sysConfigMapper.updateBatchSysConfig(sysConfig, SystemConfigTypeConstant.TAX_RATE_SETTING);
        }
        return true;
    }

    //bonded.vat.rate 转 bondedVatRate
    private String toCamelWord(String str) {
        if (StringUtils.isNull(str)) {
            return null;
        }
        String[] arr = str.split("\\.");
        if (arr.length == 0) {
            return null;
        }
        String camelWord = arr[0];
        for (int i = 1; i < arr.length; i++) {
            String word = arr[i];
            String c = String.valueOf(word.charAt(0)).toUpperCase();
            camelWord += word.replaceFirst(String.valueOf(word.charAt(0)), c);
        }
        return camelWord;
    }

    //bondedVatRate 转 bonded.vat.rate
    private String toPoint(String str) {
        if (StringUtils.isNull(str)) {
            return null;
        }
        StringBuffer buffer = new StringBuffer(str);
        int j = 0;
        for (int i = 0; i < str.length(); i++) {
            if (Character.isUpperCase(str.charAt(i))) {
                String lower = String.valueOf(str.charAt(i)).toLowerCase();
                buffer.replace(i + j, i + 1 + j, "." + lower);
                j++;
            }
        }
        return buffer.toString();
    }

}
