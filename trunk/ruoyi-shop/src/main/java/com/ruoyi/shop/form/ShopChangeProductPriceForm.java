package com.ruoyi.shop.form;

import com.ruoyi.shop.domain.ShopChangeProductPrice;
import com.ruoyi.shop.model.ShopProductChangePriceModel;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * 改价单对象 shop_change_product_price
 *
 * @author ruoyi
 * @date 2022-02-14
 */
@Data
public class ShopChangeProductPriceForm extends ShopChangeProductPrice implements Serializable {

    private Integer warehouseType;

    private Long productId;

    private Long skuStockId;

//    private Integer type;

    private Long changePriceDetailId;


    private List<ShopProductChangePriceModel> productChangePriceModelList;

    private Date createTimeBegin;
    private Date createTimeEnd;

    private Date approveTimeBegin;
    private Date approveTimeEnd;

}
