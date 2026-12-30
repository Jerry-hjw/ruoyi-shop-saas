package com.ruoyi.pos.model.response;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import com.ruoyi.pos.model.PosTransferModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class GetTransferListResponseBody extends ResponseBody {

    @ApiModelProperty(value = "总条数")
    private Long total;

    @ApiModelProperty(value = "调拨单列表")
    private List<PosTransferModel> transferModelList;
}
