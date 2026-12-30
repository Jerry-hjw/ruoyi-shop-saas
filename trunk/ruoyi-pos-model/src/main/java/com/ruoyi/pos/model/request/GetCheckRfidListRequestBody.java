package com.ruoyi.pos.model.request;

import com.ruoyi.model.api.v1.request.body.RequestBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * GetCheckRfidListRequestBody
 *
 * @author haojun.wu
 */
@Data
public class GetCheckRfidListRequestBody extends RequestBody {

    @ApiModelProperty(value = "盘点单号")
    private Long checkId;

    @ApiModelProperty(value = "商品ID")
    private Long productId;

    @ApiModelProperty(value = "规格ID")
    private Long specId;

    @ApiModelProperty(value = "是否已盘点（可选）")
    private Boolean isCheck;

    @ApiModelProperty(value = "每页记录数")
    private Integer pageSize;

    @ApiModelProperty(value = "当前页")
    private Integer currentPage;

}
