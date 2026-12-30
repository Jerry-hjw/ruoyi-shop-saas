package com.ruoyi.pos.model.response;


import com.ruoyi.model.api.v1.response.body.ResponseBody;

import com.ruoyi.pos.model.InvalidRfidModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.util.List;

/**
 * 出仓响应
 *
 * @author zhengyu
 */
@Data
@ToString
@EqualsAndHashCode
public class StockInDoStockInResponseBody extends ResponseBody {
	/**
	 * 出仓单编号
	 */
	@ApiModelProperty(value = "进仓单编号")
	private Long stockInId;

	@ApiModelProperty(value = "匹配异常RFID列表", example = "")
	private List<InvalidRfidModel> invalidRfidModelList;


}
