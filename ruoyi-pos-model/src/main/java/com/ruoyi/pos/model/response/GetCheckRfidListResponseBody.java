package com.ruoyi.pos.model.response;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import com.ruoyi.pos.model.PosStockCheckRfidModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * GetCheckRfidListResponseBody
 *
 * @author haojun.wu
 */
@Data
public class GetCheckRfidListResponseBody extends ResponseBody {

    @ApiModelProperty(value = "RFID Model列表")
    private List<PosStockCheckRfidModel> rfidModelList;

    @ApiModelProperty(value = "总数")
    private Long total;

}
