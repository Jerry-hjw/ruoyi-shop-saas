package com.ruoyi.pos.model;

import java.util.Date;

import com.fasterxml.jackson.annotation.JsonFormat;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author zhengyu
 */
@Data
public class PosStockInRecordModel {


    @ApiModelProperty(value = "进仓单编号")
    private Long stockInId;

    @ApiModelProperty(value = "审批时间 YYYY-MM-DD HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private String approveTime;
    
    @ApiModelProperty(value = "标题")
    private String title;

    @ApiModelProperty(value = "取货/发货单号（类型为退货）")
    private String billNumber;

    @ApiModelProperty(value = "商品数量")
    private Integer productQty;

    @ApiModelProperty(value = "进仓单类型")
    private Integer type;

    /**
     *  进仓单完成时间 complete time
     */
    @ApiModelProperty(value = "进仓时间 YYYY-MM-DD HH:mm:ss")
    private String inTime;

    @ApiModelProperty(value = "子仓库名称")
    private String warehouseSubName;
    
    @ApiModelProperty(value = "备注")
    private String remark;

}
