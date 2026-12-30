package com.ruoyi.shop.model;

import com.ruoyi.shop.domain.ShopCodeOriginWinery;
import lombok.Data;

import java.util.List;

@Data
public class ShopCodeOriginWineryModel extends ShopCodeOriginWinery {

    private List<ShopCodeOriginWineryModel> shopCodeOriginWineryModelList;

}
