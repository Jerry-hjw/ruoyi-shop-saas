package com.ruoyi.pos.model.request;

import java.util.List;

import com.ruoyi.model.api.v1.request.body.RequestBody;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/**
 * 出仓请求
 *
 * @author zhengyu
 */
@Data
@ToString
@EqualsAndHashCode
public class StockOutDoStockOutRequestBody extends RequestBody {
	
	@ApiModelProperty(value = "出仓单编号", example = "666")
	private Long stockOutId;
	
	@ApiModelProperty(value = "RFID 列表", example = "数组")
	private String[] rfidList;
	
}
