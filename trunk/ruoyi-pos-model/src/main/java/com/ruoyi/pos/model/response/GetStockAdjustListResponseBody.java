package com.ruoyi.pos.model.response;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import com.ruoyi.pos.model.PosStockAdjustModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * GetStockAdjustListResponseBody
 *
 * @author haojun.wu
 */
@Data
public class GetStockAdjustListResponseBody extends ResponseBody {

    @ApiModelProperty(value = "调节单列表")
    private List<PosStockAdjustModel> stockAdjustModelList;

    @ApiModelProperty(value = "调节单列表总条数")
    private Long total;

}
