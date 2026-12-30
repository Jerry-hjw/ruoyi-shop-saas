package com.ruoyi.shop.model.api.request.body;

import com.ruoyi.model.api.v1.request.body.RequestBody;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class SaveWithdrawalDataRequestBody extends RequestBody {

    private Long id;

    private String bankName;

    private String account_no;

    private BigDecimal withdrawalAmount;

    private BigDecimal withdrawalTotalAmount;
}
