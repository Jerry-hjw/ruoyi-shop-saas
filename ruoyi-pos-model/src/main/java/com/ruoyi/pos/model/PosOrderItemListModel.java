package com.ruoyi.pos.model;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class PosOrderItemListModel {

    @ApiModelProperty(value = "id")
    private Long id;

    @ApiModelProperty(value = "仓库商品id")
    private Long warehouseProductId;

    @ApiModelProperty(value = "logo")
    private String logo;

    @ApiModelProperty(value = "商品名称")
    private String name;

    @ApiModelProperty(value = "商品规格")
    private String sku;

    @ApiModelProperty(value = "商品规格ID")
    private Long specId;

    @ApiModelProperty(value = "组合数量")
    private Integer combinStock;

    @ApiModelProperty(value = "商品价格")
    private BigDecimal price;

    @ApiModelProperty(value = "币种")
    private String currency;

    @ApiModelProperty(value = "RFID列表")
    private List<PosOrderRfidModel> posOrderRfidModelList;

    @ApiModelProperty(value = "商品类型",example = "0=单品，1=套装")
    private Integer productType;

    @ApiModelProperty(value = "套装商品列表")
    private List<PosCombinRfidModel> posCombinRfidModelList;

    @ApiModelProperty(value = "商品购买数量")
    private Long productQuantity;
}
