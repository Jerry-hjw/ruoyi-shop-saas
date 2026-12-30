package com.ruoyi.shop.model.api.response.body;

import com.ruoyi.model.api.v1.response.body.ResponseBody;
import lombok.Data;

@Data
public class GetConfigResponseBody extends ResponseBody {

    private String orderCompany;

    private String orderDeposit;

    private String orderBankAccount;
}
