package com.ruoyi.pos.model.response;


import java.util.List;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import com.ruoyi.pos.model.InvalidRfidModel;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/**
 * 出仓响应
 *
 * @author zhengyu
 */
@Data
@ToString
@EqualsAndHashCode
public class StockOutDoStockOutResponseBody extends ResponseBody {
	/**
	 * 出仓单编号
	 */
	@ApiModelProperty(value = "出仓单编号", example = "1")
	private Long stockOutId;

	@ApiModelProperty(value = "匹配异常RFID列表", example = "")
	private List<InvalidRfidModel> invalidRfidModelList;
}
