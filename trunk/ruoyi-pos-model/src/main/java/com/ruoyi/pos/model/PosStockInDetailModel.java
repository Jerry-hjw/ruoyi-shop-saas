package com.ruoyi.pos.model;

import java.util.List;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author zhengyu
 */
@Data
public class PosStockInDetailModel {


    @ApiModelProperty(value = "进仓单明细记录ID")
    private Long stockInDetailId;

    @ApiModelProperty(value = "logo")
    private String logo;

    @ApiModelProperty(value = "规格ID")
    private Long skuStockId;

    @ApiModelProperty(value = "规格")
    private String skuDesc;

    @ApiModelProperty(value = "商品编号")
    private Long productId;

    @ApiModelProperty(value = "商品名称")
    private String productName;

    @ApiModelProperty(value = "商品数量")
    private Integer productQty;

    @ApiModelProperty(value = "RFID 列表")
    private List<PosRfidModel> rfidList;

    @ApiModelProperty(value = "未退货RFID 列表")
    private String[] unReturnRfidList;

    @ApiModelProperty(value = "商品类型")
    private Integer productType;

    @ApiModelProperty(value = "套装商品列表")
    private List<PosCombinRfidModel> posCombinRfidModelList;
}


