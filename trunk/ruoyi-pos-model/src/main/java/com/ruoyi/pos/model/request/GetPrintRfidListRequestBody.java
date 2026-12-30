package com.ruoyi.pos.model.request;

import com.ruoyi.model.api.v1.request.body.RequestBody;
import com.ruoyi.pos.model.PosPrintRfidModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * GetWarehouseRequestBody
 *
 * @author ruoyi
 */
@Data
public class GetPrintRfidListRequestBody extends RequestBody {

    @ApiModelProperty(value = "验签串")
    private String signature;

}
