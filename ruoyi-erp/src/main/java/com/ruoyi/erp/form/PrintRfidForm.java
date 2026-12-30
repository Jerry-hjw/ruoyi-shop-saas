package com.ruoyi.erp.form;

import lombok.Data;
import lombok.ToString;

@Data
@ToString
public class PrintRfidForm {
    /**
     * 商品编码
     */
    private String productCode;

    /**
     * 进仓单号
     */
    private Long stockInId;

    /**
     * 标签类型
     */
    private Integer labelType;

    /**
     * 商品id
     */
    private Long productId;

    /**
     * 规格id
     */
    private Long skuStockId;
}
