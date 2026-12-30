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
public class PrintRfidCallbackRequestBody extends RequestBody {

    @ApiModelProperty(value = "打印内容")
    private String content;

    @ApiModelProperty(value = "商品编码")
    private String productCode;

    @ApiModelProperty(value = "rfid")
    private String rfid;

    @ApiModelProperty(value = "打印状态", example = "0")
    private Integer printStatus;

    @ApiModelProperty(value = "响应信息")
    private String responseMessage;

}
