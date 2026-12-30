package com.ruoyi.smc.model;

import com.ruoyi.shop.domain.ShopOrder;
import lombok.Data;

@Data
public class SmcGetOrderListModel extends ShopOrder {

    private String memberName;

    private String phone;

}
