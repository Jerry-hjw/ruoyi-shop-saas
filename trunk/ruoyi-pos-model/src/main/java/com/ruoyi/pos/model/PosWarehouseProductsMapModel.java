package com.ruoyi.pos.model;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @author haojun.wu
 */
@Data
public class PosWarehouseProductsMapModel {

    private Integer adjustQuantity;

    List<String> rfidList;

}
