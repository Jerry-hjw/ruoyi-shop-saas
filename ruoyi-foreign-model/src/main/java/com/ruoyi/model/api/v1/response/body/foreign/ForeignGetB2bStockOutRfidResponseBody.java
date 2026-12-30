package com.ruoyi.model.api.v1.response.body.foreign;

import com.ruoyi.model.B2bOrderDetailRfidModel;
import com.ruoyi.model.api.v1.response.body.ResponseBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;


@Data
public class ForeignGetB2bStockOutRfidResponseBody extends ResponseBody {


    @ApiModelProperty(value = "")
    private List<B2bOrderDetailRfidModel> detailList;

}
