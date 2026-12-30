package com.ruoyi.pos.model;

import java.util.List;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/**
 * 出仓单详情 body
 * @author iven.zheng
 *
 */
@Data
@ToString
@EqualsAndHashCode
public class StockOutDetailPosModel {
	/**
	 * 出仓单号
	 */
	@ApiModelProperty(value = "出仓单编号", example = "1")
	private Long stockOutId;
	/**
	 *出仓时间（年-月-日 时:分:秒）
	 */
	@ApiModelProperty(value = "出仓时间（年-月-日 时:分:秒）", example = "YYYY-MM-DD HH:mm:ss")
	private String approveDatetime;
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
	 * 订单编号（类型为销售）
	 */
	@ApiModelProperty(value = "订单编号（类型为销售）", example = "")
	private String orderSn;

	/**
	 * 出仓单状态
	 */
	@ApiModelProperty(value = "出仓单状态（0-已创建，1-已审批，2-拒绝，3-已完成）", example = "")
	private String status;

	/**
	 * 商品列表
	 */
	@ApiModelProperty(value = "出仓单商品列表", example = "")
	private List<PosStockOutProductModel> productList;
}
