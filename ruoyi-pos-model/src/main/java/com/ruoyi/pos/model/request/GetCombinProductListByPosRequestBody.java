package com.ruoyi.pos.model.request;

import com.ruoyi.model.api.v1.request.body.RequestBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * GetWarehouseRequestBody
 *
 * @author ruoyi
 */
@Data
public class GetCombinProductListByPosRequestBody extends RequestBody {

    @ApiModelProperty(value = "当前页")
    private Integer currentPage;

    @ApiModelProperty(value = "每页条数")
    private Integer pageSize;

    @ApiModelProperty(value = "更新时间")
    private String assemblyOrDisassemblyTime;

}
