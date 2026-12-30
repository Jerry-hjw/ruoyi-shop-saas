package com.ruoyi.pos.model.request;

import com.ruoyi.model.api.v1.request.body.RequestBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * GetStockCheckingRfidListRequestBody
 *
 * @author haojun.wu
 */
@Data
public class GetStockCheckingRfidListRequestBody extends RequestBody {

    @ApiModelProperty(value = "盘点单号", example = "1")
    private Long checkId;

    @ApiModelProperty(value = "更新时间", example = "2021-08-12 13:50:55")
    private Date updateTIme;

    @ApiModelProperty(value = "每页数量", example = "6")
    private Integer pageSize;

    @ApiModelProperty(value = "当前页码", example = "1")
    private Integer currentPage;

}
