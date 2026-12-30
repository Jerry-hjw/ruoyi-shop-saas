package com.ruoyi.shop.model;

import com.ruoyi.model.domain.ErpWarehouseProducts;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @author haojun.wu
 */
@Data
public class ShopReturnOrderItemRfidModel implements Serializable {

    private static final long serialVersionUID = 1L;

//    private Long returnOrderItemId;

    private Integer returnProductQuantity;

    private List<ErpWarehouseProducts> warehouseProductsList;

}
