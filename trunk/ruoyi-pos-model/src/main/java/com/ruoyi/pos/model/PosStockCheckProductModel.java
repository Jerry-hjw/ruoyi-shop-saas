package com.ruoyi.pos.model;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author haojun.wu
 */
@Data
public class PosStockCheckProductModel {

    @ApiModelProperty(value = "商品ID")
    private Long productId;

    @ApiModelProperty(value = "logo")
    private String logo;

    @ApiModelProperty(value = "名称")
    private String name;

    @ApiModelProperty(value = "规格ID")
    private Long skuStockId;

    @ApiModelProperty(value = "规格")
    private String spec;

    @ApiModelProperty(value = "盘点数量")
    private Integer actualQuantity;

    @ApiModelProperty(value = "库存数量")
    private Integer theoryQuantity;

}
