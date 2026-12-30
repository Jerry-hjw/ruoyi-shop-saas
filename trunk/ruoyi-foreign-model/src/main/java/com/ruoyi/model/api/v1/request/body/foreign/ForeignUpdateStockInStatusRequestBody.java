package com.ruoyi.model.api.v1.request.body.foreign;


import com.ruoyi.common.annotation.Signature;
import com.ruoyi.model.api.v1.request.body.RequestBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class ForeignUpdateStockInStatusRequestBody extends RequestBody {

    @Signature
    @ApiModelProperty(value = "id")
    private Long id;

    @Signature
    @ApiModelProperty(value = "进仓状态(0:未创建，1:已创建，2:已完成)")
    private Integer stockInStatus;

}
