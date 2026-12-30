package com.ruoyi.pos.model;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Data
@ToString
@EqualsAndHashCode
public class StockOutPosModel {
	/**
	 * 出仓单号
	 */
	@ApiModelProperty(value = "出仓单编号", example = "1")
	private Long stockOutId;
	
	/**
	 * 订单编号
	 */
	@ApiModelProperty(value = "订单编号", example = "1")
	private String orderSn;
	/**
	 * 审批时间（年-月-日 时:分:秒）
	 */
	@ApiModelProperty(value = "审批时间", example = "YYYY-MM-DD HH:mm:ss")
	private String approveDatetime;
	
	/**
	 * 完成时间（年-月-日 时:分:秒）
	 */
	@ApiModelProperty(value = "完成时间(出仓时间)", example = "YYYY-MM-DD HH:mm:ss")
	private String completeTime;
	
	/**
	 * 类型
	 */
	@ApiModelProperty(value = "出仓单类型(0-销售，1-其他，2-自提)", example = "YYYY-MM-DD HH:mm:ss")
	private Integer type;
	/**
	 * 取货/发货单号（类型为取货/发货）
	 */
	@ApiModelProperty(value = "取货/发货单号（类型为取货/发货）)", example = "")
	private String billNumber;
	/**
	 * 商品数量
	 */
	@ApiModelProperty(value = "出仓单商品总数量", example = "")
	private Integer productCount;

	@ApiModelProperty(value = "子仓库", example = "")
	private String warehouseSubName;

	
}
