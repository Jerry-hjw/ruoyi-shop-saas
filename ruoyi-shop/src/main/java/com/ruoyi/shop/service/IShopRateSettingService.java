package com.ruoyi.shop.service;

import java.util.Map;

public interface IShopRateSettingService {

    Map<String,Object> getRateSetting();

    boolean updateRateSetting(Map<String,Object> rateSetting);
}
