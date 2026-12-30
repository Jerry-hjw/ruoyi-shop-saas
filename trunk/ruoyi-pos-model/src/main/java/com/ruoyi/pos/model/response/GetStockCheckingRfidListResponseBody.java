package com.ruoyi.pos.model.response;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import com.ruoyi.pos.model.PosStockCheckingRfidModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * GetStockCheckingRfidListResponseBody
 *
 * @author haojun.wu
 */
@Data
public class GetStockCheckingRfidListResponseBody extends ResponseBody {

    @ApiModelProperty(value = "RFID列表")
    private List<PosStockCheckingRfidModel> checkingRfidModelList;

    @ApiModelProperty(value = "总条数")
    private Long total;

}
