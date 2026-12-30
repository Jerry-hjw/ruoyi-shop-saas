package com.ruoyi.shop.model.api.request.body.address;

import com.ruoyi.model.api.v1.request.body.RequestBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class ModifyReceiveAddressDefaultSettingRequestBody extends RequestBody {

    /** ID */
    @ApiModelProperty(value = "ID", required = true, example = "1")
    private Long id;

    /** ID */
    @ApiModelProperty(value = "是否为默认", required = true, example = "1")
    private Integer defaultStatus;

}
