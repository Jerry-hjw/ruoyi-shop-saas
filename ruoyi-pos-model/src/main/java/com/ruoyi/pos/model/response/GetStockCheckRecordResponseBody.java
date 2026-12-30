package com.ruoyi.pos.model.response;

import com.ruoyi.model.api.v1.request.body.RequestBody;
import com.ruoyi.model.api.v1.response.body.ResponseBody;
import com.ruoyi.pos.model.PosStockAdjustModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * GetStockCheckRecordResponseBody
 *
 * @author haojun.wu
 */
@Data
public class GetStockCheckRecordResponseBody extends ResponseBody {

    @ApiModelProperty(value = "盘点单号")
    private Long checkId;

    @ApiModelProperty(value = "开始时间")
    private String checkBeginTime;

}
