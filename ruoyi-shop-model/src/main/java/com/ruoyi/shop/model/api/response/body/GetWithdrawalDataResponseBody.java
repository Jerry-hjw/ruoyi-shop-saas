package com.ruoyi.shop.model.api.response.body;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class GetWithdrawalDataResponseBody extends ResponseBody {

    private Long id;

    private String bankName;

    private String account_no;

    private BigDecimal withdrawalAmount;

    private BigDecimal withdrawalTotalAmount;
}
