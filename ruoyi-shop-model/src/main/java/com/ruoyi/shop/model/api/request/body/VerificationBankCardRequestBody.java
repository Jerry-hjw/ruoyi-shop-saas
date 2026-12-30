package com.ruoyi.shop.model.api.request.body;

import com.ruoyi.model.api.v1.request.body.RequestBody;
import lombok.Data;

@Data
public class VerificationBankCardRequestBody extends RequestBody {

    private String userName;

    private String bankCard;

    private String idCard;

    private Integer cardType;
}
