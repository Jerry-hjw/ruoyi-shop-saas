package com.ruoyi.pos.model.request;

import com.ruoyi.model.api.v1.request.body.RequestBody;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/**
 * GetTestRequestBody.java
 *
 * @author zhengyu
 */
@Data
@ToString
@EqualsAndHashCode
public class StockInGetListRequestBody extends RequestBody {

    @ApiModelProperty(value = "每页数量", example = "6")
    private Integer pageSize;

    @ApiModelProperty(value = "当前页码", example = "1")
    private Integer currentPage;
	
    @ApiModelProperty(value = "进仓单类型:0->采购，1-退货，2-其他，3-自提退仓, 4-内部销售进仓,5-复合商品拆装", example = "0,1,2")
	private String type;
	
	@ApiModelProperty(value = "进仓单编号", example = "6")
	private Long stockInId;
	
	@ApiModelProperty(value = "进仓单状态:0-已创建,1-已审批,2-拒绝,3-已完成", example = "0")
	private Integer status;
	
    @ApiModelProperty(value = "某一天入仓日期（YYYY-MM-DD）", example = "2021-09-20")
	private String stockInDay;
}
