package com.ruoyi.pos.model;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @author haojun.wu
 */
@Data
public class PosStockAdjustProductModel {

    @ApiModelProperty(value = "商品ID")
    private Long productId;

    @ApiModelProperty(value = "logo")
    private String logo;

    @ApiModelProperty(value = "规格ID")
    private Long skuStockId;

    @ApiModelProperty(value = "商品规格")
    private String spec;

    @ApiModelProperty(value = "商品名称")
    private String name;

    @ApiModelProperty(value = "调节数量")
    private Integer quantity;

    @ApiModelProperty(value = "RFID列表")
    private List<PosStockAdjustRfidModel> rfidModelList;

    @ApiModelProperty(value = "盘点时缺失的RFID")
    private List<PosStockAdjustRfidModel> lackRfidModelList;

}
