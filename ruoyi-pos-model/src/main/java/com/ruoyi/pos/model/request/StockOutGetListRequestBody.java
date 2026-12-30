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
public class StockOutGetListRequestBody extends RequestBody {

    @ApiModelProperty(value = "每页数量", example = "6")
    private Integer pageSize;

    @ApiModelProperty(value = "当前页码", example = "1")
    private Integer currentPage;
	
    @ApiModelProperty(value = "出仓类型(0-销售，1-其他，2-自提)", example = "1,2")
	private String type;
    
    @ApiModelProperty(value = "出仓单状态(0-已创建，1-已审批，2-已拒绝,3-已完成)", example = "1,2")
	private String status;
	
    @ApiModelProperty(value = "出仓单编号", example = "1")
	private Long stockOutId;
	
    @ApiModelProperty(value = "出仓日期（YYYY-MM-DD）", example = "2021-09-20")
	private String stockOutDate;

    
}
