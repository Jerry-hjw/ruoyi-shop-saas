package com.ruoyi.pos.model.request;

import com.ruoyi.model.api.v1.request.body.RequestBody;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/**
 * 获取出仓单详情请求
 *
 * @author zhengyu
 */
@Data
@ToString
@EqualsAndHashCode
public class StockOutGetDetailRequestBody extends RequestBody {

    @ApiModelProperty(value = "出仓单编号", example = "1")
	private Long stockOutId;

	
	
}
