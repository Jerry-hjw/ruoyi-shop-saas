package com.ruoyi.pos.model.request;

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
public class StockInGetDetailRequestBody extends RequestBody {


	/**
	 * 进仓单编号
	 */
	@ApiModelProperty(value = "进仓单编号", example = "364")
	private Long stockInId;

	
}
