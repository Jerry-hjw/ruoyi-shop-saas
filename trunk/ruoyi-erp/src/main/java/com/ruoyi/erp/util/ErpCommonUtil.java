package com.ruoyi.erp.util;

import com.alibaba.fastjson.JSON;
import com.ruoyi.model.KeyValueModel;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateUtils;

import java.util.*;

/**
 * @author haojun.wu
 */
public class ErpCommonUtil {
    public static final String HKD = "HKD";
//    public static final String CNY = "CNY";
    public static final String MOP = "MOP";

    public static String formatMonth(String yearAndMonth) {
        String year = yearAndMonth.substring(0, 4);
        String month = yearAndMonth.substring(yearAndMonth.length() - 2);
        return year + "-" + month;
    }

    public static Date getYesterday(Date toDay) {
        Calendar c = Calendar.getInstance();
        c.setTime(toDay);
        c.add(Calendar.DATE, -1);
        Date yesterday = c.getTime();
        c.clear();
        return yesterday;
    }

    public static Map<String, Date> getMonthBeginEndDateMap(String yearAndMonth) {
        String year = yearAndMonth.split("-")[0];
        String month = yearAndMonth.split("-")[1]; // yearAndMonth.split("-")[1]

        Date d = new Date();
        try {
            d = DateUtils.parseDate(year + "-" + month, "yyyy-MM");
        } catch (Exception ignored) {
        }
        Date beginTime = DateUtils.truncate(d, Calendar.MONTH);
        Date endTime = DateUtils.ceiling(d, Calendar.MONTH);

        Map<String, Date> dateMap = new HashMap<>(2);
        dateMap.put("beginTime", beginTime);
        dateMap.put("endTime", endTime);

        return dateMap;
    }

    /**
     * 获取规格String
     */
    public static String getSpecStringBySpData(String spData) {
        if (StringUtils.isBlank(spData)) {
            return "";
        }
        List<KeyValueModel> keyValueModelList = JSON.parseArray(spData, KeyValueModel.class);
        StringBuilder spec = new StringBuilder();
        for (int x = 0; x < keyValueModelList.size(); x++) {
            if (x == keyValueModelList.size() - 1) {
                spec.append(keyValueModelList.get(x).getKey()).append("：").append(keyValueModelList.get(x).getValue());
            } else {
                spec.append(keyValueModelList.get(x).getKey()).append("：").append(keyValueModelList.get(x).getValue()).append("，");
            }
        }
        return spec.toString();
    }

}
