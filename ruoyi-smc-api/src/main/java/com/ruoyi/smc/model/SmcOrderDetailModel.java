package com.ruoyi.smc.model;

import com.ruoyi.shop.domain.ShopOrder;
import lombok.Data;

import java.util.List;

@Data
public class SmcOrderDetailModel extends ShopOrder {

    private String memberName;

    private String phone;

    private List<SmcGetOrderDetailProductModel> orderItemList;
}
