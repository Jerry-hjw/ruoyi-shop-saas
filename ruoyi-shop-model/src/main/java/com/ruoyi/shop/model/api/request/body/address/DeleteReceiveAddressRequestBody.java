package com.ruoyi.shop.model.api.request.body.address;

import com.ruoyi.model.api.v1.request.body.RequestBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class DeleteReceiveAddressRequestBody extends RequestBody {

    /** id */
    @ApiModelProperty(value = "id", required = true, example = "1")
    private Long id;

}
