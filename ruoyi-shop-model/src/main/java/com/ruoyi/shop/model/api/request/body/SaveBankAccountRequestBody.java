package com.ruoyi.shop.model.api.request.body;

import com.ruoyi.model.api.v1.request.body.RequestBody;
import lombok.Data;

@Data
public class SaveBankAccountRequestBody extends RequestBody {

    private Long id;

    private Long distributorId;

    private String accountName;

    private String identityCard;

    private String bankName;

    private String accountNo;

    private String phone;

    private Integer isDefault;
}
