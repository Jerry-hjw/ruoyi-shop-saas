package com.ruoyi.pos.model.request;

import com.ruoyi.model.api.v1.request.body.RequestBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * GetStockCheckListRequestBody
 *
 * @author haojun.wu
 */
@Data
public class GetStockCheckDetailRequestBody extends RequestBody {

    @ApiModelProperty(value = "盘点编号", example = "91")
    private Long checkId;

    @ApiModelProperty(value = "第N页")
    private Integer currentPage;

    @ApiModelProperty(value = "每页条数")
    private Integer pageSize;

}
