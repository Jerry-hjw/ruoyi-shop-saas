package com.ruoyi.pos.utils;

import com.alibaba.fastjson.JSON;
import com.ruoyi.pos.model.KeyValueModel;
import org.apache.commons.lang3.StringUtils;

import java.util.List;

/**
 * @author haojun.wu
 */
public class PosCommonUtil {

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

    //传入仓库类型获取币种
//    public static String getCurrency(Integer warehouseType){
//        if(WarehouseTypeEnum.OVERSEAS.getCode().equals(warehouseType)){
//            return ErpCommonUtil.HKD;
//        }else{
//            return ErpCommonUtil.CNY;
//        }
//    }

}
