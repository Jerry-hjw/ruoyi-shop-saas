package com.ruoyi.pos.model.response;


import java.util.List;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.model.api.v1.response.body.ResponseBody;
import com.ruoyi.pos.model.PosStockInDetailModel;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/**
 * 获取进仓单详情 response
 *
 * @author zhengyu
 */
@Data
@ToString
@EqualsAndHashCode
public class StockInGetDetailResponseBody extends ResponseBody {
	@ApiModelProperty(value = "进仓单编号")
    private Long stockInId;
	
	@ApiModelProperty(value = "标题")
    private String title;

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

    @ApiModelProperty(value = "是否已全部打印：0-未全部打印，1-已全部打印")
    private Integer isAllPrinted;

    @ApiModelProperty(value = "进仓商品列表")
    private List<PosStockInDetailModel> productList;

    @ApiModelProperty(value = "是否全部退货：0-部分退货进仓，1-全部退货进仓")
    private Integer isAllReturn;

    @ApiModelProperty(value = "子仓库名称")
    private String warehouseSubName;
    
    @ApiModelProperty(value = "备注")
    private String remark;
}
