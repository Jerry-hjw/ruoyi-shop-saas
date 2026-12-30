package com.ruoyi.pos.model.response;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import com.ruoyi.pos.model.PosTransferSuccessModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class GetTransferSuccessListResponseBody extends ResponseBody {

    @ApiModelProperty(value = "总条数")
    private Long total;

    @ApiModelProperty(value = "数据列表")
    private List<PosTransferSuccessModel> transferModelList;
}
