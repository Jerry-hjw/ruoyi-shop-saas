package com.ruoyi.pos.model.response;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * GetStockEndCheckResponseBody
 *
 * @author haojun.wu
 */
@Data
public class GetStockEndCheckResponseBody extends ResponseBody {

    @ApiModelProperty(value = "结束盘点结果")
    private Boolean result;

    @ApiModelProperty(value = "结束盘点结果描述")
    private String resultMessage;

}
