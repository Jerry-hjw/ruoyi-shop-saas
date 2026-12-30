package com.ruoyi.pos.model;

import java.util.Date;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author zhengyu
 */
@Data
public class PosRfidRecordModel {

    @ApiModelProperty(value = "RFID记录ID", example = "1")
    private Long id;

    @ApiModelProperty(value = "仓库编号", example = "1")
    private Long warehouseId;

    @ApiModelProperty(value = "子仓库编号", example = "1")
    private Long warehouseSubId;

    @ApiModelProperty(value = "仓库编号", example = "2021-09-08 11:22:31")
    private Date sotckInTime;

    @ApiModelProperty(value = "商品编号", example = "1")
    private Long productId;

    @ApiModelProperty(value = "规格ID", example = "1")
    private Long skuStockId;

    @ApiModelProperty(value = "单位ID", example = "1")
    private Long unitId;

    @ApiModelProperty(value = "RFID", example = "1")
    private String rfid;

    @ApiModelProperty(value = "操作员", example = "1")
    private String memberId;

    @ApiModelProperty(value = "创建时间", example = "2021-09-08 11:22:31")
    private Date createTime;

    @ApiModelProperty(value = "更新时间", example = "2021-09-08 11:22:31")
    private Date update;

    @ApiModelProperty(value = "规格", example = "容量：800ml")
    private String skuDesc;

    @ApiModelProperty(value = "货位号", example = "")
    private String itemNo;

    @ApiModelProperty(value = "商品类型 0：单品 1：套装", example = "0")
    private Integer productType;

    @ApiModelProperty(value = "是否可替换 0：可替换 1：不可替换", example = "0")
    private Integer isReplace;

}
