package com.ruoyi.pos.model.request;

import com.ruoyi.model.api.v1.request.body.RequestBody;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/**
 * 进仓请求
 *
 * @author zhengyu
 */
@Data
@ToString
@EqualsAndHashCode
public class StockInDoStockInRequestBody extends RequestBody {

	/**
	 * 进仓单编号
	 */
	@ApiModelProperty(value = "进仓单编号", example = "364")
	private Long stockInId;
	
	@ApiModelProperty(value = "RFID 列表", example = "数组")
	private String[] rfidList;
}
