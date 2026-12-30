package com.ruoyi.shop.model;

import com.ruoyi.shop.domain.ShopPromoter;
import lombok.Data;

@Data
public class ShopPromoterModel extends ShopPromoter {

    //促销员手机号
    private String phone;

    //促销员所属分销商
    private String distributorName;

}
