package com.ruoyi.shop.model;

import com.ruoyi.shop.domain.ShopChangeProductPrice;
import lombok.Data;

import java.io.Serializable;

@Data
public class ShopChangeProductPriceIndexModel extends ShopChangeProductPrice implements Serializable {

    private String checkerName;

    private String creatorName;

}
