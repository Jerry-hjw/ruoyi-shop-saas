package com.ruoyi.pos.model.response;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import com.ruoyi.pos.model.PosStockCheckModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * GetStockCheckListResponseBody
 *
 * @author haojun.wu
 */
@Data
public class GetStockCheckListResponseBody extends ResponseBody {

    @ApiModelProperty(value = "盘点单列表")
    private List<PosStockCheckModel> stockCheckModelList;

    @ApiModelProperty(value = "盘点单列表总条数")
    private Long total;

}
