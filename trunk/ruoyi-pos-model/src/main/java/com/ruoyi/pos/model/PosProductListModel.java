package com.ruoyi.pos.model;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Data
public class PosProductListModel {

    @ApiModelProperty(value = "商品ID")
    private Long productId;

    @ApiModelProperty(value = "规格ID")
    private Long specId;

    @ApiModelProperty(value = "logo")
    private String logo;

    @ApiModelProperty(value = "商品名称")
    private String name;

    @ApiModelProperty(value = "商品规格")
    private String sku;

    @ApiModelProperty(value = "商品价格")
    private BigDecimal price;

    @ApiModelProperty(value = "初级加盟价格")
    private BigDecimal agentPrice;

    @ApiModelProperty(value = "高级加盟价格")
    private BigDecimal secAgentPrice;

    @ApiModelProperty(value = "区域加盟价格")
    private BigDecimal regionalAgentPrice;

    @ApiModelProperty(value = "省级加盟价格")
    private BigDecimal provincialAgentPrice;

    @ApiModelProperty(value = "币种")
    private String currency;

    /**
     * 获取商品详情时用
     */
    @ApiModelProperty(value = "商品编号")
    private String productSn;

    @ApiModelProperty(value = "商品类型",example = "0:单品，1:套装")
    private Integer productType;

    @ApiModelProperty(value = "RFID 列表")
    private List<PosRfidModel> rfidList;

    @ApiModelProperty(value = "仓库商品表ID")
    private Long warehouseProductId;

    @ApiModelProperty(value = "套装商品列表")
    private List<PosCombinRfidModel> posCombinRfidModelList;
}
