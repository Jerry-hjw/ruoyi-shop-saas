package com.ruoyi.pos.model;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonFormat;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author zhengyu
 */
@Data
public class PosStockInModel {


    @ApiModelProperty(value = "进仓单编号")
    private Long stockInId;

    @ApiModelProperty(value = "进仓时间 YYYY-MM-DD HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private String inTime;

    @ApiModelProperty(value = "采购单号或提货单号")
    private String deliveryInBillNumber;
    
    @ApiModelProperty(value = "取货/发货单号（类型为退货）")
    private String billNumber;
    
    @ApiModelProperty(value = "商品数量")
    private Integer productQty;
    
    @ApiModelProperty(value = "进仓单类型:0->采购，1-退货，2-退货，3-自提退仓")
    private Integer type;
    
    @ApiModelProperty(value = "进仓单状态:0->已创建，1-已审批，2-拒绝，3-已完成")
    private Integer status;
    
    @ApiModelProperty(value = "终端编号")
    private String terminnalNo;
    
    @ApiModelProperty(value = "操作员")
    private String operator;
   
    @ApiModelProperty(value = "进仓商品列表")
    private List<PosStockInDetailModel> productList;
}
