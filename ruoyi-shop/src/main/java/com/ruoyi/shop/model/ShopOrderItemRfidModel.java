package com.ruoyi.shop.model;

import com.ruoyi.model.domain.ErpWarehouseProducts;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @author haojun.wu
 */
@Data
public class ShopOrderItemRfidModel implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long orderId;

    private Long orderItemId;

    private Long productId;

    private Long productSkuId;

    private Integer productQuantity;

    private List<ErpWarehouseProducts> warehouseProductsList;

}
