package com.ruoyi.foreign.api.utils;

import com.ruoyi.shop.common.enums.OrderStatusEnum;
import com.ruoyi.shop.model.api.response.body.common.GetEnumModel;

import java.util.ArrayList;
import java.util.List;

public class EnumUtil {

    private final static String ORDER_STATUS_ENUM = "orderStatusEnum";

    public static List<GetEnumModel> getEnumModelList(String enumName){
        List<GetEnumModel> getEnumModelList = new ArrayList<>();
        GetEnumModel model = null;
        if(ORDER_STATUS_ENUM.equals(enumName)){
            for(OrderStatusEnum orderStatusEnum:OrderStatusEnum.values()){
                model = new GetEnumModel();
                model.setCode(orderStatusEnum.getCode());
                model.setName(orderStatusEnum.getName());
                getEnumModelList.add(model);
            }
        }
        return getEnumModelList;
    }

}
