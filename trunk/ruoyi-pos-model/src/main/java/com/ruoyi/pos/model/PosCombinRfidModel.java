package com.ruoyi.pos.model;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * RFID
 * @author ruoyi
 */
@Data
public class PosCombinRfidModel {

    @ApiModelProperty(value = "仓库商品ID")
    private Long warehouseProductId;

    @ApiModelProperty(value = "单品列表")
    private List<PosOrderItemListModel> singleItemList;

}
