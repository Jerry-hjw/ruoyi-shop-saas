package com.ruoyi.pos.model.response;

import java.util.List;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import com.ruoyi.pos.model.StockOutPosModel;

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
public class StockOutGetListResponseBody extends ResponseBody {
	/**
	 * 总条数
	 */
    @ApiModelProperty(value = "出仓单记录总条数")
    private Long total;
	/**
	 * 商品列表
	 */
	private List<StockOutPosModel> stockOutList;
	
	
}
