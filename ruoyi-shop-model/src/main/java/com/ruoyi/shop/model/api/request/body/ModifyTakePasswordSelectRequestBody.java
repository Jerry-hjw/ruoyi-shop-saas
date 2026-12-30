package com.ruoyi.shop.model.api.request.body;

import com.ruoyi.model.api.v1.request.body.RequestBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class ModifyTakePasswordSelectRequestBody extends RequestBody {


    /**
     * 查看提货密码时是否需要输入提货密码：0.否 1.是
     */
    @ApiModelProperty(value = "查看提货密码时是否需要输入提货密码",example = "0.否 1.是")
    private Integer isTakePasswordByQrcode;

    /**
     * 申请提货时是否需要输入提货密码：0.否 1.是
     */
    @ApiModelProperty(value = "申请提货时是否需要输入提货密码",example = "0.否 1.是")
    private Integer isTakePasswordByDelivery;

}
