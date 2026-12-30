package com.ruoyi.shop.handler;

import lombok.Data;

import java.math.BigDecimal;
@Data
public class InventoryCostAndQty {
    private Long qty;
    private BigDecimal unitCost;
    public InventoryCostAndQty(){
        qty=0L;
        unitCost=BigDecimal.ZERO;
    }
}
