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
public class GetStockBeginCheckResponseBody extends ResponseBody {

    @ApiModelProperty(value = "盘点单号")
    private Long checkId;

}
