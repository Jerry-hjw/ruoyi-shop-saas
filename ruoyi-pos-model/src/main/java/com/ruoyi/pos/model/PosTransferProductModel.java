package com.ruoyi.pos.model;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class PosTransferProductModel {
    @ApiModelProperty(value = "数量", example = "5")
    private Integer amount;

    @ApiModelProperty(value = "Logo")
    private String logo;

    @ApiModelProperty(value = "商品id", example = "14813")
    private Long productId;

    @ApiModelProperty(value = "名称", example = "人头马")
    private String name;

    @ApiModelProperty(value = "规格", example = "500ml")
    private String sku;

    @ApiModelProperty(value = "规格id", example = "11")
    private Long specId;

    @ApiModelProperty(value = "调拨RFID列表")
    private List<PosTransferRfidModel> transferRfidModelList;
}
