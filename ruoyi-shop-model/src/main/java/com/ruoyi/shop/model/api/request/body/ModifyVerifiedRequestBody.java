package com.ruoyi.shop.model.api.request.body;

import com.ruoyi.model.api.v1.request.body.RequestBody;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class ModifyVerifiedRequestBody extends RequestBody {

    private String realName;

    private Integer cardType;

    private String cardNumber;

}
