package com.ruoyi.shop.model.api.request.body.KYCinfo;

import com.ruoyi.model.api.v1.request.body.RequestBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * KYC 请求体
 */
@Data
public class GetKYCInfoRequestBody extends RequestBody {

    /** id */
    @ApiModelProperty(value = "真实姓名",example = "1")
    private Long id;

}
