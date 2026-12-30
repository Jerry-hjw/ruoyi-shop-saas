package com.ruoyi.shop.model.api.response.body;

import lombok.Data;

@Data
public class GetBankAccountListModel {

    private Long id;

    private Long distributorId;

    private String accountName;

    private String identityCard;

    private String bankName;

    private String accountNo;

    private String phone;

    private Integer isDefault;

    private Integer distributorType;
}
